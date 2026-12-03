package io.github.aoremake.server;

public class PlayerNotFoundException extends GameException {
    public PlayerNotFoundException(String message) {
        super(message);
    }
}
