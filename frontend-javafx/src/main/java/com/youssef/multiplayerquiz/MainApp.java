package com.youssef.multiplayerquiz;

import com.youssef.multiplayerquiz.api.ApiClient;
import com.youssef.multiplayerquiz.api.SessionManager;
import com.youssef.multiplayerquiz.view.LoginView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {
    private Stage stage;
    private ApiClient apiClient;
    private SessionManager sessionManager;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        this.apiClient = new ApiClient("http://127.0.0.1:8000/api");
        this.sessionManager = new SessionManager();

        stage.setTitle("Quiz Multijoueur - JavaFX");
        showLogin();
        stage.show();
    }

    public void setScene(Scene scene) {
        stage.setScene(scene);
        stage.setMinWidth(980);
        stage.setMinHeight(680);
        stage.centerOnScreen();
    }

    public void showLogin() {
        setScene(new LoginView(this, apiClient, sessionManager).scene());
    }

    public ApiClient api() {
        return apiClient;
    }

    public SessionManager session() {
        return sessionManager;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
