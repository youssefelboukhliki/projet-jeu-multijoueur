# Installation rapide — Windows / XAMPP

## 1. Démarrer XAMPP

Dans XAMPP Control Panel :

- Start Apache
- Start MySQL

## 2. Importer la base

Aller dans :

```text
http://localhost/phpmyadmin
```

Puis importer :

1. `backend/sql/schema.sql`
2. `backend/sql/seed.sql`

Ne créez pas les tables manuellement : les scripts SQL le font automatiquement.

## 3. Lancer le backend

```powershell
cd "C:\chemin\vers\projet\backend\public"
php -S localhost:8000
```

Tester :

```text
http://localhost:8000/api/categories
```

## 4. Lancer le client JavaFX

```powershell
cd "C:\chemin\vers\projet\frontend-javafx"
mvn clean javafx:run
```

## 5. Connexion démo

```text
Email : demo1@test.com
Mot de passe : 123456
```

## Problèmes fréquents

### `mvn is not recognized`

Maven n'est pas dans le PATH. Ajouter :

```text
C:\apache-maven-3.9.16\bin
```

### `java version 1.8`

Le projet demande Java 17+. Mettre JDK 17/21/23 dans le PATH avant Java 8.

### Backend affiche erreur MySQL

Vérifier que MySQL est démarré dans XAMPP et que `backend/config/config.php` contient le bon port, souvent `3306`.
