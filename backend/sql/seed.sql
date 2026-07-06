USE multiplayer_quiz;

INSERT INTO players (name, email, password_hash) VALUES
('Demo Joueur 1', 'demo1@test.com', '$2y$12$kjj6Ex6qApxqrRvLi9WTjuX73o5zhc7z4kr6/xDyOqr.Z7GO/bN9y'),
('Demo Joueur 2', 'demo2@test.com', '$2y$12$kjj6Ex6qApxqrRvLi9WTjuX73o5zhc7z4kr6/xDyOqr.Z7GO/bN9y');

INSERT INTO categories (name, description) VALUES
('Culture générale', 'Questions simples pour tester les connaissances générales.'),
('Informatique', 'Questions autour du développement, des bases de données et du web.'),
('Sport', 'Questions sur le football et le sport en général.');

INSERT INTO questions (category_id, question_text, difficulty) VALUES
(1, 'Quelle est la capitale de la France ?', 'easy'),
(1, 'Combien y a-t-il de continents dans le monde ?', 'easy'),
(1, 'Quelle planète est surnommée la planète rouge ?', 'easy'),
(1, 'Quel est le plus grand océan du monde ?', 'medium'),
(1, 'Qui a peint La Joconde ?', 'medium'),
(2, 'Que signifie SQL ?', 'easy'),
(2, 'Quel langage est principalement utilisé avec JavaFX ?', 'easy'),
(2, 'Quel protocole est utilisé pour une API REST classique ?', 'easy'),
(2, 'Quel mot-clé SQL permet de récupérer des données ?', 'easy'),
(2, 'Que signifie JWT ?', 'medium'),
(3, 'Combien de joueurs composent une équipe de football sur le terrain ?', 'easy'),
(3, 'Quelle compétition européenne oppose les meilleurs clubs ?', 'easy'),
(3, 'Dans quel sport utilise-t-on une raquette ?', 'easy'),
(3, 'Quel pays a remporté la Coupe du Monde 2022 ?', 'medium'),
(3, 'Combien de sets faut-il gagner dans un match de tennis en Grand Chelem masculin ?', 'hard');

INSERT INTO answers (question_id, answer_text, is_correct) VALUES
(1, 'Paris', 1), (1, 'Madrid', 0), (1, 'Rome', 0), (1, 'Berlin', 0),
(2, '5', 0), (2, '6', 0), (2, '7', 1), (2, '8', 0),
(3, 'Mars', 1), (3, 'Jupiter', 0), (3, 'Vénus', 0), (3, 'Saturne', 0),
(4, 'Océan Atlantique', 0), (4, 'Océan Indien', 0), (4, 'Océan Pacifique', 1), (4, 'Océan Arctique', 0),
(5, 'Pablo Picasso', 0), (5, 'Léonard de Vinci', 1), (5, 'Claude Monet', 0), (5, 'Vincent Van Gogh', 0),
(6, 'Structured Query Language', 1), (6, 'Simple Query Logic', 0), (6, 'System Quality Level', 0), (6, 'Secure Query Layer', 0),
(7, 'Java', 1), (7, 'Python', 0), (7, 'PHP', 0), (7, 'C', 0),
(8, 'HTTP', 1), (8, 'FTP', 0), (8, 'SMTP', 0), (8, 'SSH', 0),
(9, 'SELECT', 1), (9, 'INSERT', 0), (9, 'UPDATE', 0), (9, 'DELETE', 0),
(10, 'JSON Web Token', 1), (10, 'Java Web Tool', 0), (10, 'Joint Web Table', 0), (10, 'JavaScript Window Token', 0),
(11, '11', 1), (11, '10', 0), (11, '9', 0), (11, '12', 0),
(12, 'Ligue des Champions', 1), (12, 'Coupe Davis', 0), (12, 'NBA', 0), (12, 'Wimbledon', 0),
(13, 'Tennis', 1), (13, 'Natation', 0), (13, 'Boxe', 0), (13, 'Cyclisme', 0),
(14, 'Argentine', 1), (14, 'France', 0), (14, 'Brésil', 0), (14, 'Allemagne', 0),
(15, '3 sets', 1), (15, '1 set', 0), (15, '2 sets', 0), (15, '5 sets', 0);

INSERT INTO game_sessions (name, category_id, creator_id, max_players, status) VALUES
('Partie Démo Informatique', 2, 1, 4, 'waiting');

INSERT INTO session_players (session_id, player_id, score) VALUES
(1, 1, 0);
