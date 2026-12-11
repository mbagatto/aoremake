package io.github.aoremake.server.world;

public class PlayerAlreadyInWorldException extends GameException {
    public PlayerAlreadyInWorldException(String message) {
        super(message);
    }
}
