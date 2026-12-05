package io.github.aoremake.server;

import io.github.aoremake.shared.Direction;

public record Position(int x, int y) {

    public Position adjacent(Direction direction) {
        return switch (direction) {
            case UP -> new Position(x, y - 1);
            case DOWN -> new Position(x, y + 1);
            case RIGHT -> new Position(x + 1, y);
            case LEFT -> new Position(x - 1, y);
        };
    }
}
