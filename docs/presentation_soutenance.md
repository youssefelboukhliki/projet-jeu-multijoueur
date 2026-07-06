# Plan de présentation soutenance

## 1. Introduction

Le projet consiste à développer un jeu de quiz multijoueur basé sur une architecture client-serveur. L'objectif est de permettre à plusieurs joueurs de créer ou rejoindre des parties, répondre à des questions et suivre un classement en temps réel.

## 2. Objectifs

- Mettre en place une application JavaFX.
- Développer une API REST en PHP.
- Stocker les données dans MySQL.
- Gérer l'authentification avec JWT.
- Calculer les scores et afficher un classement.

## 3. Choix techniques

- JavaFX pour une interface desktop claire et structurée.
- PHP pour le backend, car il s'intègre facilement avec XAMPP et MySQL.
- MySQL pour la persistance des joueurs, questions, parties et scores.
- JSON pour les échanges frontend/backend.
- JWT pour sécuriser les routes privées.

## 4. Démonstration proposée

1. Lancer XAMPP et MySQL.
2. Lancer le backend PHP sur `localhost:8000`.
3. Tester `GET /api/categories`.
4. Lancer JavaFX.
5. Se connecter avec `demo1@test.com / 123456`.
6. Créer une partie.
7. Répondre aux questions.
8. Montrer le classement et l'historique.

## 5. Points forts

- Séparation claire entre frontend, backend et base de données.
- Routes REST simples à tester avec Postman.
- Sécurité basique mais correcte : hash + JWT + requêtes préparées.
- Documentation technique et diagrammes.

## 6. Améliorations possibles

- Ajouter WebSocket pour un vrai temps réel instantané.
- Ajouter une salle d'attente avec invitation.
- Ajouter un système d'administrateur pour gérer les questions.
- Ajouter des statistiques détaillées par joueur.
- Déployer l'API sur un serveur distant.

## 7. Questions possibles du jury

### Pourquoi avoir choisi une API REST ?

Parce que REST sépare clairement le client et le serveur. Le frontend JavaFX peut consommer les données sans accéder directement à la base.

### Comment les mots de passe sont-ils sécurisés ?

Ils ne sont jamais stockés en clair. Le backend utilise `password_hash` pour stocker un hash, puis `password_verify` pour vérifier la connexion.

### Pourquoi utiliser JWT ?

JWT permet de maintenir une session sans stocker l'état côté serveur. Le client envoie le token dans l'en-tête `Authorization` pour les routes privées.

### Comment le score est-il calculé ?

Chaque bonne réponse vaut 10 points. Les réponses sont enregistrées dans `player_answers`, puis le score total est mis à jour dans `session_players`.

### Quelle est la limite du temps réel ?

Le classement est actualisé via appels API. Pour du vrai temps réel immédiat, une amélioration serait d'ajouter WebSocket.
