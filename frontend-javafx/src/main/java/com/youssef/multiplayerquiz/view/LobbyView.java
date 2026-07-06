package com.youssef.multiplayerquiz.view;

import com.fasterxml.jackson.databind.JsonNode;
import com.youssef.multiplayerquiz.MainApp;
import com.youssef.multiplayerquiz.api.ApiClient;
import com.youssef.multiplayerquiz.api.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.LinkedHashMap;
import java.util.Map;

public class LobbyView {
    private final MainApp app;
    private final ApiClient api;
    private final SessionManager session;
    private final ListView<GameItem> gamesList = new ListView<>();
    private final ComboBox<CategoryItem> categoryBox = new ComboBox<>();
    private final TextField gameName = new TextField("Partie de " + System.currentTimeMillis());
    private final Label profile = new Label();
    private final ListView<String> historyList = new ListView<>();

    public LobbyView(MainApp app, ApiClient api, SessionManager session) {
        this.app = app;
        this.api = api;
        this.session = session;
    }

    public Scene scene() {
        Label title = new Label("Lobby des parties");
        title.setStyle(Style.TITLE);
        profile.setStyle(Style.SUBTITLE);
        profile.setText("Connecté : " + session.getPlayerName() + " | " + session.getEmail());

        Button refresh = new Button("Actualiser");
        refresh.setStyle(Style.SECONDARY_BUTTON);
        refresh.setOnAction(e -> loadData());

        Button logout = new Button("Déconnexion");
        logout.setStyle(Style.DANGER_BUTTON);
        logout.setOnAction(e -> {
            session.logout();
            app.showLogin();
        });

        HBox header = new HBox(12, title, new Region(), refresh, logout);
        HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);

        gamesList.setPlaceholder(new Label("Aucune partie disponible"));
        gamesList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(GameItem item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.toString());
            }
        });

        Button join = new Button("Rejoindre la partie sélectionnée");
        join.setStyle(Style.BUTTON);
        join.setMaxWidth(Double.MAX_VALUE);
        join.setOnAction(e -> joinSelectedGame());

        VBox gamesCard = new VBox(12, section("Parties disponibles"), gamesList, join);
        gamesCard.setStyle(Style.CARD);
        VBox.setVgrow(gamesList, Priority.ALWAYS);

        gameName.setPromptText("Nom de la partie");
        categoryBox.setPromptText("Catégorie");
        Button create = new Button("Créer une partie");
        create.setStyle(Style.SUCCESS_BUTTON);
        create.setMaxWidth(Double.MAX_VALUE);
        create.setOnAction(e -> createGame());

        historyList.setPlaceholder(new Label("Historique vide"));
        VBox sideCard = new VBox(12,
                section("Profil joueur"), profile,
                new Separator(),
                section("Créer une partie"), gameName, categoryBox, create,
                new Separator(),
                section("Historique des scores"), historyList
        );
        sideCard.setStyle(Style.CARD);
        sideCard.setPrefWidth(360);
        VBox.setVgrow(historyList, Priority.ALWAYS);

        HBox content = new HBox(18, gamesCard, sideCard);
        HBox.setHgrow(gamesCard, Priority.ALWAYS);

        VBox root = new VBox(18, header, content);
        root.setPadding(new Insets(28));
        root.setStyle(Style.ROOT);
        VBox.setVgrow(content, Priority.ALWAYS);

        loadData();
        return new Scene(root, 980, 680);
    }

    private Label section(String text) {
        Label label = new Label(text);
        label.setStyle(Style.SECTION);
        return label;
    }

    private void loadData() {
        loadCategories();
        loadGames();
        loadHistory();
    }

    private void loadCategories() {
        try {
            JsonNode json = api.get("/categories", session.getToken());
            ObservableList<CategoryItem> items = FXCollections.observableArrayList();
            for (JsonNode node : json.get("categories")) {
                items.add(new CategoryItem(node.get("id").asInt(), node.get("name").asText()));
            }
            categoryBox.setItems(items);
            if (!items.isEmpty() && categoryBox.getValue() == null) {
                categoryBox.setValue(items.get(0));
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(e.toString());
        }
    }

    private void loadGames() {
        try {
            JsonNode json = api.get("/games", session.getToken());
            ObservableList<GameItem> items = FXCollections.observableArrayList();
            for (JsonNode node : json.get("games")) {
                items.add(new GameItem(
                        node.get("id").asInt(),
                        node.get("name").asText(),
                        node.get("category").asText(),
                        node.get("status").asText(),
                        node.get("players_count").asInt(),
                        node.get("max_players").asInt()
                ));
            }
            gamesList.setItems(items);
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(e.toString());
        }
    }

    private void loadHistory() {
        try {
            JsonNode json = api.get("/player/" + session.getPlayerId() + "/history", session.getToken());
            ObservableList<String> items = FXCollections.observableArrayList();
            for (JsonNode node : json.get("history")) {
                items.add(node.get("game_name").asText() + " | " + node.get("category").asText() + " | " + node.get("status").asText() + " | Score : " + node.get("score").asInt());
            }
            historyList.setItems(items);
        } catch (Exception ignored) {
            // Historique vide au premier lancement.
        }
    }

    private void createGame() {
        CategoryItem category = categoryBox.getValue();
        if (category == null) {
            AlertUtil.error("Choisissez une catégorie.");
            return;
        }
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("name", gameName.getText().isBlank() ? "Nouvelle partie" : gameName.getText().trim());
            body.put("category_id", category.id());
            body.put("max_players", 4);
            JsonNode json = api.post("/games", body, session.getToken());
            int gameId = json.has("game_id") ? json.get("game_id").asInt() : json.get("id").asInt();
            app.setScene(new GameView(app, api, session, gameId).scene());
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(e.toString());
        }
    }

    private void joinSelectedGame() {
        GameItem item = gamesList.getSelectionModel().getSelectedItem();
        if (item == null) {
            AlertUtil.error("Sélectionnez une partie.");
            return;
        }
        try {
            api.post("/games/" + item.id() + "/join", Map.of(), session.getToken());
            app.setScene(new GameView(app, api, session, item.id()).scene());
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(e.toString());
        }
    }

    private record CategoryItem(int id, String name) {
        @Override public String toString() { return name; }
    }

    private record GameItem(int id, String name, String category, String status, int players, int maxPlayers) {
        @Override
        public String toString() {
            return "#" + id + "  " + name + " | " + category + " | " + status + " | " + players + "/" + maxPlayers + " joueurs";
        }
    }
}
