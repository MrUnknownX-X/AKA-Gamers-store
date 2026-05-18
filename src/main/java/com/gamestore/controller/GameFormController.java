package com.gamestore.controller;

import com.gamestore.model.Game;
import com.gamestore.service.GameService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class GameFormController {

    @FXML private Label      titleLabel;
    @FXML private TextField  titleField;
    @FXML private TextField  genreField;
    @FXML private TextField  priceField;
    @FXML private TextField  discountField;
    @FXML private TextField  stockField;
    @FXML private DatePicker releaseDatePicker;
    @FXML private TextField  imageUrlField;
    @FXML private TextArea   descArea;
    @FXML private CheckBox   publishedCheck;

    private final GameService gameService = new GameService();
    private Game gameToEdit;

    public void setEditMode(Game game) {
        this.gameToEdit = game;
        if (game == null) {
            titleLabel.setText("Add New Game");
        } else {
            titleLabel.setText("Edit Game");
            titleField.setText(game.getTitle());
            genreField.setText(game.getGenre());
            priceField.setText(String.valueOf(game.getPrice()));
            discountField.setText(String.valueOf(game.getDiscount()));
            stockField.setText(String.valueOf(game.getStock()));
            releaseDatePicker.setValue(game.getReleaseDate());
            imageUrlField.setText(game.getImageUrl() != null ? game.getImageUrl() : "");
            descArea.setText(game.getDescription() != null ? game.getDescription() : "");
            publishedCheck.setSelected(game.isPublished());
        }
    }

    @FXML
    private void handleBrowseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Game Image");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        File selectedFile = fileChooser.showOpenDialog(imageUrlField.getScene().getWindow());
        if (selectedFile != null) {
            try {
                // Ensure the local data directory exists
                File destDir = new File("data/images/games");
                if (!destDir.exists()) destDir.mkdirs();

                // Generate a unique name to avoid collisions
                String ext = "";
                int lastDot = selectedFile.getName().lastIndexOf('.');
                if (lastDot > 0) ext = selectedFile.getName().substring(lastDot);
                
                String newName = UUID.randomUUID().toString() + ext;
                File destFile = new File(destDir, newName);

                // Copy the file
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                // Update the text field with the relative path
                imageUrlField.setText("data/images/games/" + newName);

            } catch (IOException e) {
                AlertHelper.showError("Import Error", "Failed to copy image: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleSave() {
        try {
            double price    = Double.parseDouble(priceField.getText().trim());
            double discount = Double.parseDouble(discountField.getText().trim());
            int    stock    = Integer.parseInt(stockField.getText().trim());

            Game game = gameToEdit != null ? gameToEdit : new Game();
            game.setTitle(titleField.getText().trim());
            game.setGenre(genreField.getText().trim());
            game.setPrice(price);
            game.setDiscount(discount);
            game.setStock(stock);
            game.setReleaseDate(releaseDatePicker.getValue());
            game.setImageUrl(imageUrlField.getText().trim());
            game.setDescription(descArea.getText().trim());
            game.setPublished(publishedCheck.isSelected());

            if (gameToEdit == null) {
                gameService.addGame(game);
                AlertHelper.showInfo("Success", "Game added successfully.");
            } else {
                gameService.updateGame(game);
                AlertHelper.showInfo("Success", "Game updated successfully.");
            }
            SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_GAMES);

        } catch (NumberFormatException e) {
            AlertHelper.showError("Invalid Input", "Price, Discount, and Stock must be valid numbers.");
        } catch (Exception e) {
            AlertHelper.showError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.ADMIN_GAMES);
    }
}
