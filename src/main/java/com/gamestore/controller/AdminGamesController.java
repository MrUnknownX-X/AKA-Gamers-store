package com.gamestore.controller;

import com.gamestore.model.Game;
import com.gamestore.service.GameService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

public class AdminGamesController {

    @FXML private TableView<Game>              gamesTable;
    @FXML private TableColumn<Game, Integer>   idCol;
    @FXML private TableColumn<Game, String>    titleCol;
    @FXML private TableColumn<Game, String>    genreCol;
    @FXML private TableColumn<Game, Double>    priceCol;
    @FXML private TableColumn<Game, Integer>   stockCol;
    @FXML private TableColumn<Game, String>    statusCol;

    private final GameService gameService = new GameService();

    @FXML
    public void initialize() {
        try {
            idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
            titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
            genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));
            priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
            stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
            statusCol.setCellValueFactory(data ->
                    new SimpleStringProperty(data.getValue().isPublished() ? "Yes" : "No"));
            
            loadGames();
        } catch (Exception e) {
            System.err.println("FATAL: Error during AdminGamesController initialization");
            e.printStackTrace();
            // We don't rethrow because it would crash the FXML loader with a generic message
        }
    }

    private void loadGames() {
        gamesTable.getItems().setAll(gameService.getAllGames());
    }

    @FXML
    private void handleAddGame() {
        GameFormController ctrl =
                SceneManager.getInstance().switchToWithController(SceneManager.Screen.GAME_FORM);
        if (ctrl != null) ctrl.setEditMode(null);
    }

    @FXML
    private void handleEditGame() {
        Game selected = gamesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a game to edit.");
            return;
        }
        GameFormController ctrl =
                SceneManager.getInstance().switchToWithController(SceneManager.Screen.GAME_FORM);
        if (ctrl != null) ctrl.setEditMode(selected);
    }

    @FXML
    private void handleDeleteGame() {
        Game selected = gamesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection", "Please select a game to delete.");
            return;
        }
        if (!AlertHelper.showConfirmation("Delete Game",
                "Permanently delete \"" + selected.getTitle() + "\"?")) return;
        gameService.deleteGame(selected.getId());
        loadGames();
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_DASHBOARD);
    }
}
