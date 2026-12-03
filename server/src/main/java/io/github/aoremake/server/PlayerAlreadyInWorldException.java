package io.github.aoremake.server;

public class PlayerAlreadyInWorldException extends GameException {
    public PlayerAlreadyInWorldException(String message) {
        super(message);
    }
}
