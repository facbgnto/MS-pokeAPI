package com.pokemon_advanced_service.domain.exception;

public class PokeApiException extends RuntimeException {
    public PokeApiException(String message, Throwable cause) {
        super(message, cause);
    }

    public PokeApiException(String message) {
        super(message);
    }
}
