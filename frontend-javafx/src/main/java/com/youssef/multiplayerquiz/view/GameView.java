package com.youssef.multiplayerquiz.view;

import com.fasterxml.jackson.databind.JsonNode;
import com.youssef.multiplayerquiz.MainApp;
import com.youssef.multiplayerquiz.api.ApiClient;
import com.youssef.multiplayerquiz.api.SessionManager;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GameView {
    private final MainApp app;
    private final ApiClient api;
    private final SessionManager session;
    private final int gameId;

    private final Label gameTitle = new Label();
    private final Label questionLabel = new Label();
    private final Label timerLabel = new Label("30");
    private final ProgressBar timerBar = new ProgressBar(1);
    private final ToggleGroup answersGroup = new ToggleGroup();
    private final VBox answersBox = new VBox(10);
    private final ListView<String> scoreList = new ListView<>();
    private final Label questionCounter = new Label();
    private final Button submit = new Button("Valider ma réponse");
    private final Button next = new Button("Question suivante");

    private final List<Question> questions = new ArrayList<>();
    private int currentQuestionIndex = 0;
    private int remainingSeconds = 30;
    private Timeline timeline;
    private boolean answeredCurrentQuestion = false;

    public GameView(MainApp app, ApiClient api, SessionManager session, int gameId) {
        this.app = app;
        this.api = api;
        this.session = session;
        this.gameId = gameId;
    }

    public Scene scene() {
        gameTitle.setStyle(Style.TITLE);
        questionCounter.setStyle(Style.SUBTITLE);
        questionLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        questionLabel.setWrapText(true);

        Button back = new Button("Retour lobby");
        back.setStyle(Style.SECONDARY_BUTTON);
        back.setOnAction(e -> {
            stopTimer();
            app.setScene(new LobbyView(app, api, session).scene());
        });

        Button refreshScores = new Button("Actualiser scores");
        refreshScores.setStyle(Style.SECONDARY_BUTTON);
        refreshScores.setOnAction(e -> loadScores());

        Button finish = new Button("Terminer");
        finish.setStyle(Style.DANGER_BUTTON);
        finish.setOnAction(e -> finishGame());

        HBox header = new HBox(12, gameTitle, new Region(), refreshScores, finish, back);
        HBox.setHgrow(header.getChildren().get(1), Priority.ALWAYS);
        header.setAlignment(Pos.CENTER_LEFT);

        timerBar.setMaxWidth(Double.MAX_VALUE);
        timerLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        HBox timerBox = new HBox(12, new Label("Chronomètre"), timerBar, timerLabel);
        timerBox.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(timerBar, Priority.ALWAYS);

        submit.setStyle(Style.BUTTON);
        submit.setMaxWidth(Double.MAX_VALUE);
        submit.setOnAction(e -> submitAnswer());

        next.setStyle(Style.SECONDARY_BUTTON);
        next.setMaxWidth(Double.MAX_VALUE);
        next.setOnAction(e -> nextQuestion());

        VBox gameCard = new VBox(16, questionCounter, timerBox, questionLabel, answersBox, submit, next);
        gameCard.setStyle(Style.CARD);

        Label scoreTitle = new Label("Classement en temps réel");
        scoreTitle.setStyle(Style.SECTION);
        VBox scoreCard = new VBox(12, scoreTitle, scoreList);
        scoreCard.setStyle(Style.CARD);
        scoreCard.setPrefWidth(330);
        VBox.setVgrow(scoreList, Priority.ALWAYS);

        HBox content = new HBox(18, gameCard, scoreCard);
        HBox.setHgrow(gameCard, Priority.ALWAYS);
        VBox.setVgrow(content, Priority.ALWAYS);

        VBox root = new VBox(18, header, content);
        root.setPadding(new Insets(28));
        root.setStyle(Style.ROOT);

        loadGame();
        return new Scene(root, 980, 680);
    }

    private void loadGame() {
        try {
            JsonNode json = api.get("/games/" + gameId, session.getToken());
            JsonNode game = json.get("game");
            gameTitle.setText(game.get("name").asText() + " - " + game.get("category").asText());

            questions.clear();
            for (JsonNode node : json.get("questions")) {
                List<Answer> answers = new ArrayList<>();
                for (JsonNode answer : node.get("answers")) {
                    answers.add(new Answer(answer.get("id").asInt(), answer.get("answer_text").asText()));
                }
                questions.add(new Question(node.get("id").asInt(), node.get("question_text").asText(), answers));
            }
            currentQuestionIndex = 0;
            showCurrentQuestion();
            loadScores();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(e.toString());
        }
    }

    private void showCurrentQuestion() {
        answeredCurrentQuestion = false;
        submit.setDisable(false);
        next.setDisable(false);

        if (questions.isEmpty()) {
            questionCounter.setText("Aucune question");
            questionLabel.setText("Aucune question disponible pour cette catégorie.");
            answersBox.getChildren().clear();
            submit.setDisable(true);
            return;
        }

        Question q = questions.get(currentQuestionIndex);
        questionCounter.setText("Question " + (currentQuestionIndex + 1) + " / " + questions.size());
        questionLabel.setText(q.text());
        answersBox.getChildren().clear();
        answersGroup.getToggles().clear();

        for (Answer answer : q.answers()) {
            RadioButton radio = new RadioButton(answer.text());
            radio.setUserData(answer.id());
            radio.setToggleGroup(answersGroup);
            radio.setStyle("-fx-font-size: 15px; -fx-padding: 8;");
            answersBox.getChildren().add(radio);
        }
        startTimer();
    }

    private void submitAnswer() {
        if (questions.isEmpty()) return;
        if (answeredCurrentQuestion) {
            AlertUtil.info("Vous avez déjà répondu à cette question.");
            return;
        }

        Toggle selected = answersGroup.getSelectedToggle();
        if (selected == null) {
            AlertUtil.error("Choisissez une réponse avant de valider.");
            return;
        }

        try {
            Question q = questions.get(currentQuestionIndex);
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("question_id", q.id());
            body.put("answer_id", selected.getUserData());

            JsonNode response = api.post("/games/" + gameId + "/play", body, session.getToken());
            answeredCurrentQuestion = true;
            submit.setDisable(true);
            AlertUtil.info(response.get("message").asText() + " | Points : " + response.get("points").asInt());
            loadScores();
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(e.toString());
        }
    }

    private void nextQuestion() {
        if (currentQuestionIndex < questions.size() - 1) {
            currentQuestionIndex++;
            showCurrentQuestion();
        } else {
            stopTimer();
            questionCounter.setText("Fin de partie");
            questionLabel.setText("Partie terminée. Consultez le classement final à droite.");
            answersBox.getChildren().clear();
            submit.setDisable(true);
            next.setDisable(true);
            loadScores();
        }
    }

    private void loadScores() {
        try {
            JsonNode json = api.get("/games/" + gameId + "/scores", session.getToken());
            var items = FXCollections.<String>observableArrayList();
            int rank = 1;
            for (JsonNode node : json.get("scores")) {
                items.add(rank + ". " + node.get("name").asText() + " - " + node.get("score").asInt() + " points");
                rank++;
            }
            scoreList.setItems(items);
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(e.toString());
        }
    }

    private void finishGame() {
        try {
            stopTimer();
            api.post("/games/" + gameId + "/finish", Map.of(), session.getToken());
            loadScores();
            AlertUtil.success("Partie terminée.");
        } catch (Exception e) {
            e.printStackTrace();
            AlertUtil.error(e.toString());
        }
    }

    private void startTimer() {
        stopTimer();
        remainingSeconds = 30;
        timerLabel.setText(String.valueOf(remainingSeconds));
        timerBar.setProgress(1);

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            remainingSeconds--;
            timerLabel.setText(String.valueOf(remainingSeconds));
            timerBar.setProgress(remainingSeconds / 30.0);
            if (remainingSeconds <= 0) {
                stopTimer();
                AlertUtil.info("Temps écoulé. Question suivante.");
                nextQuestion();
            }
        }));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    private void stopTimer() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    private record Question(int id, String text, List<Answer> answers) {}
    private record Answer(int id, String text) {}
}
