# Architecture du projet

## Vue globale

Le projet suit une architecture client-serveur :

```text
Utilisateur
   ↓
Client JavaFX
   ↓ HTTP/JSON
API REST PHP
   ↓ PDO
Base MySQL
```

## Frontend JavaFX

Le client JavaFX est responsable de l'expérience utilisateur :

- Authentification.
- Affichage du lobby.
- Création ou participation à une partie.
- Affichage des questions/réponses.
- Envoi des réponses à l'API.
- Affichage des scores.

Classes principales :

- `MainApp` : point d'entrée JavaFX.
- `ApiClient` : appels HTTP GET/POST.
- `SessionManager` : token JWT et profil joueur.
- `LoginView`, `RegisterView`, `LobbyView`, `GameView` : écrans.

## Backend PHP

Le backend centralise la logique métier :

- Validation des données.
- Gestion des joueurs.
- Authentification JWT.
- Gestion des parties.
- Calcul des scores.
- Historique.

Fichiers principaux :

- `public/index.php` : routeur API.
- `src/Database.php` : connexion PDO.
- `src/JwtService.php` : génération/vérification des tokens.
- `src/Response.php` : réponses JSON.
- `src/helpers.php` : lecture JSON, champs obligatoires, auth.

## Base de données

Tables :

- `players`
- `categories`
- `questions`
- `answers`
- `game_sessions`
- `session_players`
- `player_answers`

## Sécurité

- Mots de passe hashés avec `password_hash`.
- Requêtes préparées PDO contre les injections SQL.
- Token JWT pour les routes privées.
- Validation des champs côté backend.
