package com.youssef.multiplayerquiz.view;

import com.fasterxml.jackson.databind.JsonNode;
import com.youssef.multiplayerquiz.MainApp;
import com.youssef.multiplayerquiz.api.ApiClient;
import com.youssef.multiplayerquiz.api.SessionManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Map;

public class LoginView {
    private final MainApp app;
    private final ApiClient api;
    private final SessionManager session;

    public LoginView(MainApp app, ApiClient api, SessionManager session) {
        this.app = app;
        this.api = api;
        this.session = session;
    }

    public Scene scene() {
        Label title = new Label("Quiz Multijoueur");
        title.setStyle(Style.TITLE);
        Label subtitle = new Label("Connexion joueur pour accéder au lobby, créer une partie et jouer en temps réel.");
        subtitle.setStyle(Style.SUBTITLE);
        subtitle.setWrapText(true);

        TextField email = new TextField("demo1@test.com");
        email.setPromptText("Email");

        PasswordField password = new PasswordField();
        password.setPromptText("Mot de passe");
        password.setText("123456");

        Label demo = new Label("Compte de test : demo1@test.com / 123456");
        demo.setStyle(Style.SUBTITLE);

        Button login = new Button("Se connecter");
        login.setStyle(Style.BUTTON);
        login.setMaxWidth(Double.MAX_VALUE);

        Button register = new Button("Créer un compte");
        register.setStyle(Style.SECONDARY_BUTTON);
        register.setMaxWidth(Double.MAX_VALUE);

        login.setOnAction(e -> {
            try {
                if (email.getText().isBlank() || password.getText().isBlank()) {
                    AlertUtil.error("Email et mot de passe sont obligatoires.");
                    return;
                }
                JsonNode json = api.post("/login", Map.of(
                        "email", email.getText().trim(),
                        "password", password.getText()
                ), null);
                openSession(json);
            } catch (Exception ex) {
                ex.printStackTrace();
                AlertUtil.error(ex.toString());
            }
        });

        register.setOnAction(e -> app.setScene(new RegisterView(app, api, session).scene()));

        VBox card = new VBox(14, title, subtitle, new Separator(), email, password, login, register, demo);
        card.setStyle(Style.CARD);
        card.setMaxWidth(460);
        card.setAlignment(Pos.CENTER_LEFT);

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(40));
        root.setStyle(Style.ROOT);
        return new Scene(root, 980, 680);
    }

    private void openSession(JsonNode json) {
        JsonNode player = json.has("player") ? json.get("player") : json.get("user");
        if (player == null || player.isNull()) {
            throw new RuntimeException("La réponse du backend ne contient pas l'objet player.");
        }
        session.login(
                json.get("token").asText(),
                player.get("id").asInt(),
                player.get("name").asText(),
                player.get("email").asText()
        );
        app.setScene(new LobbyView(app, api, session).scene());
    }
}
