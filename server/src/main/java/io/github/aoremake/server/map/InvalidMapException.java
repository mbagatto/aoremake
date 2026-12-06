package io.github.aoremake.server.map;

public class InvalidMapException extends RuntimeException {
    public InvalidMapException(String message) {
        super(message);
    }

    public InvalidMapException(String message, Exception cause) {
        super(message, cause);
    }
}
