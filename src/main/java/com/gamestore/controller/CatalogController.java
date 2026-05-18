package com.gamestore.controller;

import com.gamestore.model.Game;
import com.gamestore.service.GameService;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.List;

public class CatalogController {

    @FXML private TextField searchField;
    @FXML private ComboBox<String> genreComboBox;
    @FXML private ComboBox<String> sortComboBox;
    @FXML private FlowPane  gamesPane;
    @FXML private HBox      featuredGamesContainer;

    private final GameService gameService = new GameService();

    @FXML
    public void initialize() {
        // Populate genre combo box
        List<String> genres = gameService.getAllGenres();
        genreComboBox.getItems().add("All Genres");
        genreComboBox.getItems().addAll(genres);
        genreComboBox.getSelectionModel().selectFirst();

        // Set default sort
        sortComboBox.getSelectionModel().select("Title A-Z");

        List<Game> allGames = gameService.getPublishedGames();
        loadGames(allGames);
        loadFeaturedGames(allGames);
    }

    private void loadFeaturedGames(List<Game> allGames) {
        if (featuredGamesContainer == null) return;
        featuredGamesContainer.getChildren().clear();

        // Let's feature games with the highest discount or newest
        List<Game> featured = allGames.stream()
                .sorted((a, b) -> Double.compare(b.getDiscount(), a.getDiscount()))
                .limit(5)
                .collect(java.util.stream.Collectors.toList());

        for (Game game : featured) {
            VBox card = createFeaturedGameCard(game);
            featuredGamesContainer.getChildren().add(card);
        }
    }

    private VBox createFeaturedGameCard(Game game) {
        VBox card = createGameCard(game);
        // Make featured cards slightly more prominent if needed, or just reuse
        card.setPrefWidth(220); // slightly wider
        card.setStyle("-fx-background-color: #31314a; -fx-background-radius: 12; -fx-padding: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 10, 0, 0, 5);");
        return card;
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText();
        List<Game> games = gameService.searchGames(keyword);
        applyFiltersAndSort(games);
    }

    @FXML
    private void handleGenreFilter() {
        loadGames(gameService.getPublishedGames());
    }

    @FXML
    private void handleSort() {
        loadGames(gameService.getPublishedGames());
    }

    @FXML
    private void handleViewCart() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.CART);
    }

    @FXML
    private void handleViewProfile() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.PROFILE);
    }

    @FXML
    private void handleViewSettings() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.SETTINGS);
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        SceneManager.getInstance().switchTo(SceneManager.Screen.LOGIN);
    }

    private void loadGames(List<Game> games) {
        applyFiltersAndSort(games);
    }

    private void applyFiltersAndSort(List<Game> games) {
        // Apply genre filter
        String selectedGenre = genreComboBox.getSelectionModel().getSelectedItem();
        if (selectedGenre != null && !"All Genres".equals(selectedGenre)) {
            games = games.stream()
                    .filter(game -> selectedGenre.equals(game.getGenre()))
                    .collect(java.util.stream.Collectors.toList());
        }

        // Apply search filter
        String keyword = searchField.getText();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String lowerKeyword = keyword.toLowerCase();
            games = games.stream()
                    .filter(game -> game.getTitle().toLowerCase().contains(lowerKeyword) ||
                                   (game.getDescription() != null && game.getDescription().toLowerCase().contains(lowerKeyword)))
                    .collect(java.util.stream.Collectors.toList());
        }

        // Apply sorting
        String sortOption = sortComboBox.getSelectionModel().getSelectedItem();
        if (sortOption != null) {
            switch (sortOption) {
                case "Title A-Z" -> games.sort((a, b) -> a.getTitle().compareToIgnoreCase(b.getTitle()));
                case "Title Z-A" -> games.sort((a, b) -> b.getTitle().compareToIgnoreCase(a.getTitle()));
                case "Price Low-High" -> games.sort((a, b) -> Double.compare(a.getPrice(), b.getPrice()));
                case "Price High-Low" -> games.sort((a, b) -> Double.compare(b.getPrice(), a.getPrice()));
                case "Newest First" -> games.sort((a, b) -> {
                    if (a.getReleaseDate() == null && b.getReleaseDate() == null) return 0;
                    if (a.getReleaseDate() == null) return 1;
                    if (b.getReleaseDate() == null) return -1;
                    return b.getReleaseDate().compareTo(a.getReleaseDate());
                });
            }
        }

        // Clear and repopulate the pane
        gamesPane.getChildren().clear();
        for (Game game : games) {
            VBox gameCard = createGameCard(game);
            gamesPane.getChildren().add(gameCard);
        }
    }

    private VBox createGameCard(Game game) {
        com.gamestore.model.UserSettings settings = SessionManager.getInstance().getUserSettings();
        boolean isCompact = settings != null && settings.isCompactView();
        
        double imgWidth = isCompact ? 120 : 180;
        double imgHeight = isCompact ? 80 : 120;
        double cardWidth = isCompact ? 140 : 195;

        ImageView imageView = new ImageView();
        imageView.setFitWidth(imgWidth);
        imageView.setFitHeight(imgHeight);
        imageView.setPreserveRatio(false);

        if (game.getImageUrl() != null && !game.getImageUrl().isBlank()) {
            javafx.concurrent.Task<Image> imageTask = new javafx.concurrent.Task<>() {
                @Override
                protected Image call() throws Exception {
                    String path = game.getImageUrl();
                    if (path == null || path.isBlank()) return null;

                    String finalUrl = null;
                    if (path.startsWith("http") || path.startsWith("file:")) {
                        finalUrl = path;
                    } else if (getClass().getResource(path) != null) {
                        finalUrl = getClass().getResource(path).toExternalForm();
                    } else {
                        // Check if it's a local file path relative to project root
                        java.io.File file = new java.io.File(path);
                        if (file.exists()) {
                            finalUrl = file.toURI().toURL().toExternalForm();
                        }
                    }

                    if (finalUrl != null) {
                        return new Image(finalUrl, imgWidth, imgHeight, true, true);
                    }
                    return null;
                }
                @Override
                protected void succeeded() {
                    Image img = getValue();
                    if (img != null) imageView.setImage(img);
                }
            };
            new Thread(imageTask).start();
        }

        Label titleLabel = new Label(game.getTitle());
        titleLabel.setStyle("-fx-font-weight: bold; -fx-wrap-text: true; -fx-font-size: " + (isCompact ? "11px" : "13px") + ";");
        titleLabel.setMaxWidth(imgWidth);

        Label priceLabel = new Label(game.getDiscount() > 0
                ? String.format("$%.2f", game.getDiscountedPrice())
                : String.format("$%.2f", game.getPrice()));
        if (isCompact) priceLabel.setStyle("-fx-font-size: 10px;");

        javafx.scene.control.Button detailsBtn = new javafx.scene.control.Button(isCompact ? "View" : "View Details");
        detailsBtn.setMaxWidth(Double.MAX_VALUE);
        if (isCompact) detailsBtn.setStyle("-fx-font-size: 10px; -fx-padding: 2 5 2 5;");
        detailsBtn.setOnAction(e -> openDetails(game));

        VBox card = new VBox(isCompact ? 4 : 8, imageView, titleLabel, priceLabel, detailsBtn);
        card.setPrefWidth(cardWidth);
        card.setStyle("-fx-background-color: #1e1e2e; -fx-background-radius: 8; -fx-padding: " + (isCompact ? "5" : "10") + ";");
        return card;
    }

    private void openDetails(Game game) {
        GameDetailsController controller =
                SceneManager.getInstance().switchToWithController(SceneManager.Screen.GAME_DETAILS);
        if (controller != null) controller.setGame(game);
    }
}
