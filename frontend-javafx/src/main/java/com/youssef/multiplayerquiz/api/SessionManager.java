package com.youssef.multiplayerquiz.api;

public class SessionManager {
    private String token;
    private int playerId;
    private String playerName;
    private String email;

    public boolean isLoggedIn() {
        return token != null && !token.isBlank();
    }

    public void login(String token, int playerId, String playerName, String email) {
        this.token = token;
        this.playerId = playerId;
        this.playerName = playerName;
        this.email = email;
    }

    public void logout() {
        this.token = null;
        this.playerId = 0;
        this.playerName = null;
        this.email = null;
    }

    public String getToken() { return token; }
    public int getPlayerId() { return playerId; }
    public String getPlayerName() { return playerName; }
    public String getEmail() { return email; }
}
