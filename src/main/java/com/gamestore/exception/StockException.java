package com.gamestore.exception;

public class StockException extends GameStoreException {

    public StockException(String message) {
        super(message);
    }

    public StockException(String message, Throwable cause) {
        super(message, cause);
    }
}
