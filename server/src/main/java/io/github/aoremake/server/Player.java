package io.github.aoremake.server;

public class Player {
    private Position position;

    public Position position() {
        return this.position;
    }

    void placeAt(Position position) {
        this.position = position;
    }
}
