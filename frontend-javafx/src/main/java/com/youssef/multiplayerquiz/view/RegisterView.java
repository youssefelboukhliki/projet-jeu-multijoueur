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

import java.util.LinkedHashMap;
import java.util.Map;

public class RegisterView {
    private final MainApp app;
    private final ApiClient api;
    private final SessionManager session;

    public RegisterView(MainApp app, ApiClient api, SessionManager session) {
        this.app = app;
        this.api = api;
        this.session = session;
    }

    public Scene scene() {
        Label title = new Label("Créer un compte");
        title.setStyle(Style.TITLE);
        Label subtitle = new Label("Inscription d'un nouveau joueur avec mot de passe sécurisé côté backend.");
        subtitle.setStyle(Style.SUBTITLE);

        TextField name = new TextField();
        name.setPromptText("Nom joueur");
        TextField email = new TextField();
        email.setPromptText("Email");
        PasswordField password = new PasswordField();
        password.setPromptText("Mot de passe - minimum 6 caractères");

        Button register = new Button("S'inscrire");
        register.setStyle(Style.SUCCESS_BUTTON);
        register.setMaxWidth(Double.MAX_VALUE);

        Button back = new Button("Retour connexion");
        back.setStyle(Style.SECONDARY_BUTTON);
        back.setMaxWidth(Double.MAX_VALUE);

        register.setOnAction(e -> {
            try {
                if (name.getText().isBlank() || email.getText().isBlank() || password.getText().isBlank()) {
                    AlertUtil.error("Nom, email et mot de passe sont obligatoires.");
                    return;
                }
                Map<String, Object> body = new LinkedHashMap<>();
                body.put("name", name.getText().trim());
                body.put("email", email.getText().trim());
                body.put("password", password.getText());
                JsonNode json = api.post("/register", body, null);
                JsonNode player = json.has("player") ? json.get("player") : json.get("user");
                session.login(json.get("token").asText(), player.get("id").asInt(), player.get("name").asText(), player.get("email").asText());
                app.setScene(new LobbyView(app, api, session).scene());
            } catch (Exception ex) {
                ex.printStackTrace();
                AlertUtil.error(ex.toString());
            }
        });

        back.setOnAction(e -> app.showLogin());

        VBox card = new VBox(14, title, subtitle, new Separator(), name, email, password, register, back);
        card.setStyle(Style.CARD);
        card.setMaxWidth(460);
        card.setAlignment(Pos.CENTER_LEFT);

        StackPane root = new StackPane(card);
        root.setPadding(new Insets(40));
        root.setStyle(Style.ROOT);
        return new Scene(root, 980, 680);
    }
}
