# Correction frontend

Cette version utilise `http://127.0.0.1:8000/api` au lieu de `localhost` pour éviter les problèmes de connexion Java/Windows.

Backend à lancer :

```powershell
cd backend\public
php -S 127.0.0.1:8000 index.php
```

Frontend :

```powershell
cd frontend-javafx
.\run_frontend.bat
```
