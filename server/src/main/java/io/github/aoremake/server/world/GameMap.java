package io.github.aoremake.server.world;

import io.github.aoremake.server.map.InvalidMapException;
import io.github.aoremake.shared.model.Position;

public class GameMap {
    private final boolean[][] blocked;

    public GameMap(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new InvalidMapException("Mapa inválido");
        }
        blocked = new boolean[height][width];
    }

    public void block(Position position) {
        if (contains(position)) {
            blocked[position.y()][position.x()] = true;
        }
    }

    public boolean isWalkable(Position position) {
        if (contains(position)) {
            return !blocked[position.y()][position.x()];
        }
        return false;
    }

    // private methods
    private int width() {
        return blocked[0].length;
    }

    private int height() {
        return blocked.length;
    }

    private boolean contains(Position position) {
        return 0 <= position.y()
                && position.y() < height()
                && 0 <= position.x()
                && position.x() < width();
    }
}
