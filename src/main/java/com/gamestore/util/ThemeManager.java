package com.gamestore.util;

import javafx.scene.Scene;

import java.util.ArrayList;
import java.util.List;

public class ThemeManager {

    public enum Theme { DARK, LIGHT }

    private static final String DARK_CSS  = "/com/gamestore/css/dark-theme.css";
    private static final String LIGHT_CSS = "/com/gamestore/css/light-theme.css";

    private static ThemeManager instance;
    private Theme currentTheme = Theme.DARK;
    private final List<Scene> managedScenes = new ArrayList<>();

    private ThemeManager() {}

    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    public void applyTheme(Scene scene) {
        if (!managedScenes.contains(scene)) {
            managedScenes.add(scene);
        }
        scene.getStylesheets().clear();
        String css = getClass().getResource(currentTheme == Theme.DARK ? DARK_CSS : LIGHT_CSS).toExternalForm();
        scene.getStylesheets().add(css);
    }

    public void toggleTheme() {
        currentTheme = (currentTheme == Theme.DARK) ? Theme.LIGHT : Theme.DARK;
        managedScenes.forEach(this::applyTheme);
    }

    public void setTheme(Theme theme) {
        this.currentTheme = theme;
        managedScenes.forEach(this::applyTheme);
    }

    public void setDarkMode(boolean isDark) {
        setTheme(isDark ? Theme.DARK : Theme.LIGHT);
    }

    public Theme getCurrentTheme() {
        return currentTheme;
    }

    public boolean isDark() {
        return currentTheme == Theme.DARK;
    }
}
