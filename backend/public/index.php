<?php
ini_set('display_errors', '1');
error_reporting(E_ALL);

header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Headers: Content-Type, Authorization');
header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

require_once __DIR__ . '/../src/Response.php';
require_once __DIR__ . '/../src/Database.php';
require_once __DIR__ . '/../src/JwtService.php';
require_once __DIR__ . '/../src/helpers.php';

$config = require __DIR__ . '/../config/config.php';
$db = null;

try {
    $db = (new Database($config['db']))->pdo();
    $jwt = new JwtService($config['jwt_secret'], (int)$config['jwt_expiration_seconds']);

    $method = $_SERVER['REQUEST_METHOD'];
    $path = parse_url($_SERVER['REQUEST_URI'], PHP_URL_PATH) ?? '/';
    $apiPos = strpos($path, '/api');
    $apiPath = $apiPos !== false ? substr($path, $apiPos) : $path;
    $segments = array_values(array_filter(explode('/', trim($apiPath, '/'))));

    if (($segments[0] ?? '') !== 'api') {
        Response::json([
            'success' => true,
            'message' => 'API Jeu Multijoueur en ligne',
            'routes' => [
                'POST /api/register',
                'POST /api/login',
                'GET /api/categories',
                'GET /api/games',
                'POST /api/games',
                'GET /api/games/{id}',
                'POST /api/games/{id}/join',
                'POST /api/games/{id}/play',
                'GET /api/games/{id}/scores',
                'GET /api/player/{id}/history',
            ],
        ]);
    }

    // POST /api/register
    if ($method === 'POST' && ($segments[1] ?? '') === 'register' && count($segments) === 2) {
        $data = input_json();
        if (!isset($data['name']) && isset($data['username'])) {
            $data['name'] = $data['username'];
        }
        required_fields($data, ['name', 'email', 'password']);

        $name = trim((string)$data['name']);
        $email = strtolower(trim((string)$data['email']));
        $password = (string)$data['password'];

        if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
            Response::error('Email invalide', 422);
        }
        if (strlen($password) < 6) {
            Response::error('Le mot de passe doit contenir au moins 6 caractères', 422);
        }

        $stmt = $db->prepare('SELECT id FROM players WHERE email = ?');
        $stmt->execute([$email]);
        if ($stmt->fetch()) {
            Response::error('Cet email existe déjà', 409);
        }

        $hash = password_hash($password, PASSWORD_BCRYPT);
        $stmt = $db->prepare('INSERT INTO players(name, email, password_hash) VALUES (?, ?, ?)');
        $stmt->execute([$name, $email, $hash]);
        $playerId = (int)$db->lastInsertId();

        $player = ['id' => $playerId, 'name' => $name, 'email' => $email];
        $token = $jwt->generate($player);

        Response::json([
            'success' => true,
            'message' => 'Compte créé avec succès',
            'token' => $token,
            'player' => $player,
            'user' => $player,
        ], 201);
    }

    // POST /api/login
    if ($method === 'POST' && ($segments[1] ?? '') === 'login' && count($segments) === 2) {
        $data = input_json();
        required_fields($data, ['email', 'password']);

        $email = strtolower(trim((string)$data['email']));
        $password = (string)$data['password'];

        $stmt = $db->prepare('SELECT id, name, email, password_hash FROM players WHERE email = ?');
        $stmt->execute([$email]);
        $row = $stmt->fetch();

        if (!$row || !password_verify($password, $row['password_hash'])) {
            Response::error('Email ou mot de passe incorrect', 401);
        }

        $player = [
            'id' => (int)$row['id'],
            'name' => $row['name'],
            'email' => $row['email'],
        ];
        $token = $jwt->generate($player);

        Response::json([
            'success' => true,
            'message' => 'Connexion réussie',
            'token' => $token,
            'player' => $player,
            'user' => $player,
        ]);
    }

    // GET /api/me
    if ($method === 'GET' && ($segments[1] ?? '') === 'me' && count($segments) === 2) {
        $user = auth_user($jwt);
        Response::json(['success' => true, 'player' => $user, 'user' => $user]);
    }

    // GET /api/categories
    if ($method === 'GET' && ($segments[1] ?? '') === 'categories' && count($segments) === 2) {
        $stmt = $db->query('SELECT id, name, description FROM categories ORDER BY id');
        Response::json(['success' => true, 'categories' => $stmt->fetchAll()]);
    }

    // GET /api/games
    if ($method === 'GET' && ($segments[1] ?? '') === 'games' && count($segments) === 2) {
        $stmt = $db->query(
            'SELECT gs.id, gs.name, gs.status, gs.max_players, gs.created_at,
                    c.id AS category_id, c.name AS category,
                    p.name AS creator,
                    COALESCE(pc.players_count, 0) AS players_count
             FROM game_sessions gs
             JOIN categories c ON c.id = gs.category_id
             JOIN players p ON p.id = gs.creator_id
             LEFT JOIN (
                SELECT session_id, COUNT(*) AS players_count
                FROM session_players
                GROUP BY session_id
             ) pc ON pc.session_id = gs.id
             ORDER BY gs.created_at DESC'
        );
        Response::json(['success' => true, 'games' => $stmt->fetchAll()]);
    }

    // POST /api/games
    if ($method === 'POST' && ($segments[1] ?? '') === 'games' && count($segments) === 2) {
        $user = auth_user($jwt);
        $data = input_json();
        required_fields($data, ['category_id']);

        $name = trim((string)($data['name'] ?? $data['title'] ?? 'Nouvelle partie'));
        if ($name === '') {
            $name = 'Nouvelle partie';
        }
        $categoryId = (int)$data['category_id'];
        $maxPlayers = max(2, min(8, (int)($data['max_players'] ?? 4)));

        $stmt = $db->prepare('SELECT id FROM categories WHERE id = ?');
        $stmt->execute([$categoryId]);
        if (!$stmt->fetch()) {
            Response::error('Catégorie introuvable', 404);
        }

        $db->beginTransaction();
        $stmt = $db->prepare('INSERT INTO game_sessions(name, category_id, creator_id, max_players, status) VALUES (?, ?, ?, ?, "waiting")');
        $stmt->execute([$name, $categoryId, (int)$user['id'], $maxPlayers]);
        $gameId = (int)$db->lastInsertId();

        $stmt = $db->prepare('INSERT INTO session_players(session_id, player_id, score) VALUES (?, ?, 0)');
        $stmt->execute([$gameId, (int)$user['id']]);
        $db->commit();

        Response::json(['success' => true, 'message' => 'Partie créée', 'game_id' => $gameId, 'id' => $gameId], 201);
    }

    // Routes /api/games/{id}/...
    if (($segments[1] ?? '') === 'games' && isset($segments[2]) && is_numeric($segments[2])) {
        $gameId = (int)$segments[2];
        $action = $segments[3] ?? null;

        // GET /api/games/{id}
        if ($method === 'GET' && $action === null) {
            $stmt = $db->prepare(
                'SELECT gs.id, gs.name, gs.status, gs.max_players, gs.created_at, gs.category_id,
                        c.name AS category, p.name AS creator
                 FROM game_sessions gs
                 JOIN categories c ON c.id = gs.category_id
                 JOIN players p ON p.id = gs.creator_id
                 WHERE gs.id = ?'
            );
            $stmt->execute([$gameId]);
            $game = $stmt->fetch();
            if (!$game) {
                Response::error('Partie introuvable', 404);
            }

            $stmt = $db->prepare(
                'SELECT p.id, p.name, sp.score, sp.joined_at
                 FROM session_players sp
                 JOIN players p ON p.id = sp.player_id
                 WHERE sp.session_id = ?
                 ORDER BY sp.score DESC, sp.joined_at ASC'
            );
            $stmt->execute([$gameId]);
            $players = $stmt->fetchAll();

            $questions = get_questions_for_category($db, (int)$game['category_id']);
            Response::json(['success' => true, 'game' => $game, 'players' => $players, 'questions' => $questions]);
        }

        // GET /api/games/{id}/questions
        if ($method === 'GET' && $action === 'questions') {
            $stmt = $db->prepare('SELECT category_id FROM game_sessions WHERE id = ?');
            $stmt->execute([$gameId]);
            $game = $stmt->fetch();
            if (!$game) {
                Response::error('Partie introuvable', 404);
            }
            Response::json(['success' => true, 'questions' => get_questions_for_category($db, (int)$game['category_id'])]);
        }

        // POST /api/games/{id}/join
        if ($method === 'POST' && $action === 'join') {
            $user = auth_user($jwt);

            $stmt = $db->prepare('SELECT max_players, status FROM game_sessions WHERE id = ?');
            $stmt->execute([$gameId]);
            $game = $stmt->fetch();
            if (!$game) {
                Response::error('Partie introuvable', 404);
            }
            if ($game['status'] === 'finished') {
                Response::error('Cette partie est déjà terminée', 409);
            }

            $stmt = $db->prepare('SELECT COUNT(*) AS total FROM session_players WHERE session_id = ?');
            $stmt->execute([$gameId]);
            $total = (int)$stmt->fetch()['total'];

            $stmt = $db->prepare('SELECT id FROM session_players WHERE session_id = ? AND player_id = ?');
            $stmt->execute([$gameId, (int)$user['id']]);
            $alreadyJoined = (bool)$stmt->fetch();

            if (!$alreadyJoined && $total >= (int)$game['max_players']) {
                Response::error('La partie est complète', 409);
            }

            $stmt = $db->prepare('INSERT IGNORE INTO session_players(session_id, player_id, score) VALUES (?, ?, 0)');
            $stmt->execute([$gameId, (int)$user['id']]);
            $db->prepare('UPDATE game_sessions SET status = "running" WHERE id = ? AND status = "waiting"')->execute([$gameId]);

            Response::json(['success' => true, 'message' => 'Vous avez rejoint la partie']);
        }

        // POST /api/games/{id}/play
        if ($method === 'POST' && $action === 'play') {
            $user = auth_user($jwt);
            $data = input_json();
            required_fields($data, ['question_id', 'answer_id']);

            $stmt = $db->prepare('SELECT id FROM session_players WHERE session_id = ? AND player_id = ?');
            $stmt->execute([$gameId, (int)$user['id']]);
            if (!$stmt->fetch()) {
                Response::error('Vous devez rejoindre la partie avant de jouer', 403);
            }

            $stmt = $db->prepare('SELECT id, is_correct FROM answers WHERE id = ? AND question_id = ?');
            $stmt->execute([(int)$data['answer_id'], (int)$data['question_id']]);
            $answer = $stmt->fetch();
            if (!$answer) {
                Response::error('Réponse invalide', 422);
            }
            $isCorrect = (int)$answer['is_correct'] === 1;
            $points = $isCorrect ? 10 : 0;

            $stmt = $db->prepare('SELECT id FROM answers WHERE question_id = ? AND is_correct = 1 LIMIT 1');
            $stmt->execute([(int)$data['question_id']]);
            $correctAnswer = $stmt->fetch();

            $db->beginTransaction();
            $stmt = $db->prepare('SELECT points FROM player_answers WHERE session_id = ? AND player_id = ? AND question_id = ? FOR UPDATE');
            $stmt->execute([$gameId, (int)$user['id'], (int)$data['question_id']]);
            $old = $stmt->fetch();

            if ($old) {
                $difference = $points - (int)$old['points'];
                $stmt = $db->prepare('UPDATE player_answers SET answer_id = ?, is_correct = ?, points = ?, answered_at = NOW() WHERE session_id = ? AND player_id = ? AND question_id = ?');
                $stmt->execute([(int)$data['answer_id'], $isCorrect ? 1 : 0, $points, $gameId, (int)$user['id'], (int)$data['question_id']]);
            } else {
                $difference = $points;
                $stmt = $db->prepare('INSERT INTO player_answers(session_id, player_id, question_id, answer_id, is_correct, points) VALUES (?, ?, ?, ?, ?, ?)');
                $stmt->execute([$gameId, (int)$user['id'], (int)$data['question_id'], (int)$data['answer_id'], $isCorrect ? 1 : 0, $points]);
            }

            if ($difference !== 0) {
                $stmt = $db->prepare('UPDATE session_players SET score = score + ? WHERE session_id = ? AND player_id = ?');
                $stmt->execute([$difference, $gameId, (int)$user['id']]);
            }
            $db->commit();

            Response::json([
                'success' => true,
                'correct' => $isCorrect,
                'points' => $points,
                'correct_answer_id' => $correctAnswer ? (int)$correctAnswer['id'] : null,
                'message' => $isCorrect ? 'Bonne réponse' : 'Mauvaise réponse',
            ]);
        }

        // GET /api/games/{id}/scores
        if ($method === 'GET' && $action === 'scores') {
            $stmt = $db->prepare(
                'SELECT p.id, p.name, sp.score
                 FROM session_players sp
                 JOIN players p ON p.id = sp.player_id
                 WHERE sp.session_id = ?
                 ORDER BY sp.score DESC, sp.joined_at ASC'
            );
            $stmt->execute([$gameId]);
            Response::json(['success' => true, 'scores' => $stmt->fetchAll()]);
        }

        // POST /api/games/{id}/finish
        if ($method === 'POST' && $action === 'finish') {
            auth_user($jwt);
            $stmt = $db->prepare('UPDATE game_sessions SET status = "finished", finished_at = NOW() WHERE id = ?');
            $stmt->execute([$gameId]);
            Response::json(['success' => true, 'message' => 'Partie terminée']);
        }
    }

    // GET /api/player/{id}/history
    if ($method === 'GET' && ($segments[1] ?? '') === 'player' && isset($segments[2]) && ($segments[3] ?? '') === 'history') {
        $user = auth_user($jwt);
        $playerId = (int)$segments[2];
        if ((int)$user['id'] !== $playerId) {
            Response::error('Accès interdit à cet historique', 403);
        }

        $stmt = $db->prepare(
            'SELECT gs.id AS game_id, gs.name AS game_name, c.name AS category,
                    gs.status, sp.score, sp.joined_at
             FROM session_players sp
             JOIN game_sessions gs ON gs.id = sp.session_id
             JOIN categories c ON c.id = gs.category_id
             WHERE sp.player_id = ?
             ORDER BY sp.joined_at DESC'
        );
        $stmt->execute([$playerId]);
        Response::json(['success' => true, 'history' => $stmt->fetchAll()]);
    }

    Response::error('Route introuvable', 404, ['path' => $apiPath]);
} catch (PDOException $e) {
    if ($db instanceof PDO && $db->inTransaction()) {
        $db->rollBack();
    }
    Response::error('Erreur base de données', 500, ['debug' => $e->getMessage()]);
} catch (Throwable $e) {
    if ($db instanceof PDO && $db->inTransaction()) {
        $db->rollBack();
    }
    Response::error('Erreur serveur', 500, ['debug' => $e->getMessage()]);
}

function get_questions_for_category(PDO $db, int $categoryId): array
{
    $stmt = $db->prepare(
        'SELECT q.id, q.question_text, q.difficulty
         FROM questions q
         WHERE q.category_id = ?
         ORDER BY q.id
         LIMIT 10'
    );
    $stmt->execute([$categoryId]);
    $questions = $stmt->fetchAll();

    foreach ($questions as &$question) {
        $stmt = $db->prepare('SELECT id, answer_text FROM answers WHERE question_id = ? ORDER BY id');
        $stmt->execute([(int)$question['id']]);
        $question['answers'] = $stmt->fetchAll();
    }
    unset($question);

    return $questions;
}
