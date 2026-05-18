package com.gamestore.service;

import com.gamestore.dao.GameDao;
import com.gamestore.exception.GameStoreException;
import com.gamestore.model.Game;

import java.util.List;

public class GameService {

    private final GameDao gameDao;

    public GameService() {
        this.gameDao = new GameDao();
    }

    public List<Game> getAllGames() {
        return gameDao.findAll();
    }

    public List<Game> getPublishedGames() {
        return gameDao.findPublished();
    }

    public List<String> getAllGenres() {
        return gameDao.findAllGenres();
    }

    public List<Game> searchGames(String keyword) {
        if (keyword == null || keyword.isBlank()) return getPublishedGames();
        return gameDao.searchByTitle(keyword.trim());
    }

    public void addGame(Game game) {
        validate(game);
        gameDao.save(game);
    }

    public void updateGame(Game game) {
        validate(game);
        gameDao.update(game);
    }

    public void deleteGame(int id) {
        gameDao.delete(id);
    }

    private void validate(Game game) {
        if (game.getTitle() == null || game.getTitle().isBlank())
            throw new GameStoreException("Game title is required.");
        if (game.getPrice() < 0)
            throw new GameStoreException("Price cannot be negative.");
        if (game.getDiscount() < 0 || game.getDiscount() > 100)
            throw new GameStoreException("Discount must be between 0 and 100.");
        if (game.getStock() < 0)
            throw new GameStoreException("Stock cannot be negative.");
    }
}
