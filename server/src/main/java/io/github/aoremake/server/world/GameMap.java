package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Position;

public class GameMap {
    private final boolean[][] blocked;
    private final Position spawn;

    public GameMap(int width, int height, Position spawn) {
        if (width <= 0 || height <= 0) {
            throw new InvalidMapException("Mapa inválido");
        }
        blocked = new boolean[height][width];
        this.spawn = spawn;
    }

    public Position spawn() { return spawn; }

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

    boolean contains(Position position) {
        return 0 <= position.y()
            && position.y() < height()
            && 0 <= position.x()
            && position.x() < width();
    }

    private int width() {
        return blocked[0].length;
    }

    private int height() {
        return blocked.length;
    }
}
