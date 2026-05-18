package com.gamestore.model;

import java.time.LocalDate;

public class Game implements Purchasable {

    private int id;
    private String title;
    private String genre;
    private double price;
    private double discount;
    private int stock;
    private LocalDate releaseDate;
    private String imageUrl;
    private String description;
    private boolean published;
    private double averageRating;

    private String trailerUrl;

    public Game() {}

    public Game(int id, String title, String genre, double price, double discount,
                int stock, LocalDate releaseDate, String imageUrl, String trailerUrl, String description, boolean published) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.price = price;
        this.discount = discount;
        this.stock = stock;
        this.releaseDate = releaseDate;
        this.imageUrl = imageUrl;
        this.trailerUrl = trailerUrl;
        this.description = description;
        this.published = published;
    }

    public double getDiscountedPrice() {
        return price - (price * discount / 100);
    }

    @Override public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    @Override public String getName() { return title; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    @Override public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    @Override public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getTrailerUrl() { return trailerUrl; }
    public void setTrailerUrl(String trailerUrl) { this.trailerUrl = trailerUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }

    public double getAverageRating() { return averageRating; }
    public void setAverageRating(double averageRating) { this.averageRating = averageRating; }

    @Override
    public String toString() {
        return "Game{id=" + id + ", title='" + title + "', price=" + price + ", stock=" + stock + "}";
    }
}
