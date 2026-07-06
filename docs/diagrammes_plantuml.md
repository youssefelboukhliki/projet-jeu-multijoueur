# Diagrammes PlantUML

## 1. Architecture globale

```plantuml
@startuml
actor Joueur
node "Client JavaFX" as Client
node "API REST PHP" as API
database "MySQL" as DB

Joueur --> Client : utilise l'application
Client --> API : HTTP JSON
API --> DB : PDO / SQL
DB --> API : données
API --> Client : JSON
@enduml
```

## 2. Use case

```plantuml
@startuml
left to right direction
actor Joueur
rectangle "Quiz Multijoueur" {
  usecase "Créer un compte" as UC1
  usecase "Se connecter" as UC2
  usecase "Créer une partie" as UC3
  usecase "Rejoindre une partie" as UC4
  usecase "Répondre aux questions" as UC5
  usecase "Consulter classement" as UC6
  usecase "Voir historique" as UC7
}
Joueur --> UC1
Joueur --> UC2
Joueur --> UC3
Joueur --> UC4
Joueur --> UC5
Joueur --> UC6
Joueur --> UC7
@enduml
```

## 3. Séquence connexion

```plantuml
@startuml
actor Joueur
participant "LoginView" as UI
participant "ApiClient" as Client
participant "API PHP" as API
database "MySQL" as DB

Joueur -> UI : email + mot de passe
UI -> Client : POST /api/login
Client -> API : JSON credentials
API -> DB : SELECT player by email
DB --> API : player + hash
API -> API : password_verify + JWT
API --> Client : token + player
Client --> UI : réponse JSON
UI -> UI : ouverture lobby
@enduml
```

## 4. Modèle de données simplifié

```plantuml
@startuml
class players {
  id
  name
  email
  password_hash
}
class categories {
  id
  name
}
class questions {
  id
  category_id
  question_text
}
class answers {
  id
  question_id
  answer_text
  is_correct
}
class game_sessions {
  id
  category_id
  creator_id
  status
}
class session_players {
  session_id
  player_id
  score
}
class player_answers {
  session_id
  player_id
  question_id
  answer_id
  points
}

categories "1" -- "*" questions
questions "1" -- "*" answers
players "1" -- "*" game_sessions
categories "1" -- "*" game_sessions
game_sessions "1" -- "*" session_players
players "1" -- "*" session_players
session_players "1" -- "*" player_answers
@enduml
```
