package com.gamestore;

import com.gamestore.util.DBConnection;
import com.gamestore.util.SceneManager;
import com.gamestore.util.ThemeManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) {
        SceneManager sceneManager = SceneManager.getInstance();
        sceneManager.setPrimaryStage(stage);

        stage.setTitle("AKA Gamers Store");
        stage.setWidth(1100);
        stage.setHeight(720);
        stage.setMinWidth(800);
        stage.setMinHeight(600);
        stage.setResizable(true);

        stage.setOnCloseRequest(e -> DBConnection.closeConnection());

        sceneManager.switchTo(SceneManager.Screen.LOGIN);
        stage.show();
    }

    @Override
    public void stop() {
        DBConnection.closeConnection();
    }
}
