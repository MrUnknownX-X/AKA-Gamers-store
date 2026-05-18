package com.gamestore.model;

public class UserSettings {
    private int userId;
    private String theme;
    private boolean notificationsEnabled;
    private boolean compactView;

    public UserSettings() {}

    public UserSettings(int userId, String theme, boolean notificationsEnabled, boolean compactView) {
        this.userId = userId;
        this.theme = theme;
        this.notificationsEnabled = notificationsEnabled;
        this.compactView = compactView;
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTheme() { return theme; }
    public void setTheme(String theme) { this.theme = theme; }

    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

    public boolean isCompactView() { return compactView; }
    public void setCompactView(boolean compactView) { this.compactView = compactView; }
}
