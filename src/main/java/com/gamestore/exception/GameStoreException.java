package com.gamestore.exception;

public class GameStoreException extends RuntimeException {

    public GameStoreException(String message) {
        super(message);
    }

    public GameStoreException(String message, Throwable cause) {
        super(message, cause);
    }
}
