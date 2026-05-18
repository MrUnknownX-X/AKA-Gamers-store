package com.gamestore.controller;

import com.gamestore.dao.ReviewDao;
import com.gamestore.dao.UserDao;
import com.gamestore.exception.StockException;
import com.gamestore.model.Game;
import com.gamestore.model.Review;
import com.gamestore.model.SystemUser;
import com.gamestore.service.CartService;
import com.gamestore.util.AlertHelper;
import com.gamestore.util.SceneManager;
import com.gamestore.util.SessionManager;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.awt.Desktop;
import java.net.URI;
import java.util.List;

public class GameDetailsController {

    @FXML private Label titleLabel;
    @FXML private ImageView gameImageView;
    @FXML private Label genreLabel;
    @FXML private Label priceLabel;
    @FXML private Label stockLabel;
    @FXML private Label descriptionLabel;
    @FXML private Label ratingLabel;
    @FXML private Button trailerButton;

    // Review UI
    @FXML private VBox reviewFormContainer;
    @FXML private Label formTitleLabel;
    @FXML private ComboBox<Integer> ratingComboBox;
    @FXML private TextArea reviewCommentArea;
    @FXML private Button submitReviewButton;
    @FXML private Button cancelEditButton;
    @FXML private VBox reviewsContainer;

    private final CartService cartService = new CartService();
    private final ReviewDao reviewDao = new ReviewDao();
    private final UserDao userDao = new UserDao();
    
    private Game currentGame;
    private Review existingReview;

    @FXML
    public void initialize() {
        ratingComboBox.setItems(FXCollections.observableArrayList(5, 4, 3, 2, 1));
        ratingComboBox.getSelectionModel().selectFirst();
    }

    public void setGame(Game game) {
        this.currentGame = game;
        titleLabel.setText(game.getTitle());
        genreLabel.setText(game.getGenre());
        priceLabel.setText(game.getDiscount() > 0
                ? String.format("$%.2f (%.0f%% off)", game.getDiscountedPrice(), game.getDiscount())
                : String.format("$%.2f", game.getPrice()));
        stockLabel.setText(game.getStock() > 0 ? game.getStock() + " in stock" : "Out of stock");
        descriptionLabel.setText(game.getDescription() != null ? game.getDescription() : "No description available.");

        // Image loading
        if (game.getImageUrl() != null && !game.getImageUrl().isBlank()) {
            new Thread(() -> {
                String path = game.getImageUrl();
                String finalUrl = null;

                if (path.startsWith("http") || path.startsWith("file:")) {
                    finalUrl = path;
                } else if (getClass().getResource(path) != null) {
                    finalUrl = getClass().getResource(path).toExternalForm();
                } else {
                    // Check if it's a local file path relative to project root
                    java.io.File file = new java.io.File(path);
                    if (file.exists()) {
                        try {
                            finalUrl = file.toURI().toURL().toExternalForm();
                        } catch (Exception ignored) {}
                    }
                }

                if (finalUrl != null) {
                    Image img = new Image(finalUrl, true);
                    Platform.runLater(() -> gameImageView.setImage(img));
                }
            }).start();
        }

        // Trailer Button
        if (game.getTrailerUrl() != null && !game.getTrailerUrl().isBlank()) {
            trailerButton.setVisible(true);
            trailerButton.setManaged(true);
        }

        loadReviews();
    }

    private void loadReviews() {
        reviewsContainer.getChildren().clear();
        
        double avgRating = reviewDao.getAverageRating(currentGame.getId());
        ratingLabel.setText(avgRating > 0 ? String.format("★ %.1f / 5.0", avgRating) : "No ratings yet");

        List<Review> reviews = reviewDao.findByGameId(currentGame.getId());
        int currentUserId = SessionManager.getInstance().getCurrentUser().getId();
        existingReview = null;

        if (reviews.isEmpty()) {
            reviewsContainer.getChildren().add(new Label("No reviews yet. Be the first to review!"));
        } else {
            for (Review r : reviews) {
                if (r.getCustomerId() == currentUserId) {
                    existingReview = r;
                }
                
                SystemUser user = userDao.findById(r.getCustomerId());
                String userName = user != null ? user.getName() : "Unknown User";
                
                VBox reviewBox = new VBox(5);
                reviewBox.setStyle("-fx-background-color: #333344; -fx-padding: 10; -fx-background-radius: 5;");
                
                HBox header = new HBox(10);
                Label nameLbl = new Label(userName);
                nameLbl.setStyle("-fx-font-weight: bold;");
                Label starsLbl = new Label("★".repeat(r.getRating()) + "☆".repeat(5 - r.getRating()));
                starsLbl.setStyle("-fx-text-fill: #ffcc00;");
                
                header.getChildren().addAll(nameLbl, starsLbl);
                
                if (r.getCustomerId() == currentUserId) {
                    Label youLbl = new Label("(You)");
                    youLbl.setStyle("-fx-text-fill: #888;");
                    header.getChildren().add(youLbl);
                }
                
                Label commentLbl = new Label(r.getComment());
                commentLbl.setWrapText(true);
                
                reviewBox.getChildren().addAll(header, commentLbl);
                reviewsContainer.getChildren().add(reviewBox);
            }
        }

        updateReviewFormState();
    }

    private void updateReviewFormState() {
        if (existingReview != null) {
            formTitleLabel.setText("Edit Your Review");
            submitReviewButton.setText("Update Review");
            ratingComboBox.getSelectionModel().select(Integer.valueOf(existingReview.getRating()));
            reviewCommentArea.setText(existingReview.getComment());
            cancelEditButton.setVisible(true);
            cancelEditButton.setManaged(true);
        } else {
            formTitleLabel.setText("Write a Review");
            submitReviewButton.setText("Submit Review");
            ratingComboBox.getSelectionModel().selectFirst();
            reviewCommentArea.clear();
            cancelEditButton.setVisible(false);
            cancelEditButton.setManaged(false);
        }
    }

    @FXML
    private void handleSubmitReview() {
        if (reviewCommentArea.getText().trim().isEmpty()) {
            AlertHelper.showWarning("Review", "Please enter a comment.");
            return;
        }

        try {
            int currentUserId = SessionManager.getInstance().getCurrentUser().getId();
            int rating = ratingComboBox.getValue();
            String comment = reviewCommentArea.getText().trim();

            if (existingReview != null) {
                existingReview.setRating(rating);
                existingReview.setComment(comment);
                reviewDao.update(existingReview);
                AlertHelper.showInfo("Review Updated", "Your review has been updated.");
            } else {
                Review review = new Review();
                review.setGameId(currentGame.getId());
                review.setCustomerId(currentUserId);
                review.setRating(rating);
                review.setComment(comment);
                reviewDao.save(review);
                AlertHelper.showInfo("Review Submitted", "Thank you for your review!");
            }
            loadReviews();
        } catch (Exception e) {
            AlertHelper.showError("Review Error", "Failed to save review: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancelEditReview() {
        existingReview = null;
        updateReviewFormState();
    }

    @FXML
    private void handleWatchTrailer() {
        String url = currentGame.getTrailerUrl();
        if (url != null && !url.isBlank()) {
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(url));
                } else {
                    AlertHelper.showError("Browser Not Supported", "Cannot open browser on this system.");
                }
            } catch (Exception e) {
                AlertHelper.showError("Error", "Could not open trailer: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleAddToCart() {
        if (currentGame == null) return;
        try {
            int customerId = SessionManager.getInstance().getCurrentUser().getId();
            cartService.addToCart(customerId, currentGame.getId(), 1);
            AlertHelper.showInfo("Added to Cart", currentGame.getTitle() + " was added to your cart.");
        } catch (StockException e) {
            AlertHelper.showWarning("Stock Issue", e.getMessage());
        } catch (Exception e) {
            AlertHelper.showError("Error", e.getMessage());
        }
    }

    @FXML
    private void handleBack() {
        SceneManager.getInstance().switchTo(SceneManager.Screen.CATALOG);
    }
}
