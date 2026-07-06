# Projet Jeu Multijoueur — Quiz JavaFX + PHP/MySQL

Projet complet de soutenance : application de **quiz multijoueur** avec un client **JavaFX** et un backend **PHP + MySQL** exposé en **API REST**.

## Fonctionnalités principales

- Authentification joueur : inscription, connexion, mot de passe sécurisé avec `password_hash`.
- Token JWT pour sécuriser les routes privées.
- Lobby : liste des parties, création de partie, rejoindre une partie.
- Jeu : affichage des questions, réponses, chronomètre, validation, score.
- Classement en temps réel.
- Historique des scores par joueur.
- Base de données MySQL normalisée.
- Documentation de soutenance et diagrammes PlantUML inclus.

## Comptes de test

Après l'import de `backend/sql/schema.sql` puis `backend/sql/seed.sql` :

| Email | Mot de passe |
|---|---|
| `demo1@test.com` | `123456` |
| `demo2@test.com` | `123456` |

## Lancement rapide

### 1. Base de données

Ouvrir phpMyAdmin :

```text
http://localhost/phpmyadmin
```

Importer dans l'ordre :

```text
backend/sql/schema.sql
backend/sql/seed.sql
```

### 2. Backend

```powershell
cd backend\public
php -S localhost:8000
```

Tester :

```text
http://localhost:8000/api/categories
```

### 3. Frontend JavaFX

```powershell
cd frontend-javafx
mvn clean javafx:run
```

## Prérequis

- XAMPP ou équivalent avec MySQL/MariaDB.
- PHP 8+ avec extension PDO MySQL.
- Java JDK 17 ou supérieur.
- Apache Maven.

## Structure

```text
backend/              API REST PHP + MySQL
frontend-javafx/      client desktop JavaFX
docs/                 architecture, soutenance, PlantUML
postman/              collection API
client-web-demo/      mini client web optionnel pour tester l'API
```
