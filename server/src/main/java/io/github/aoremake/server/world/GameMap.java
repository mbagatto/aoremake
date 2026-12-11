package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Position;

/*
 * Mapa del servidor: su tamaño, qué tiles están bloqueados y dónde
 * aparecen los jugadores. Se arma desde el archivo de Tiled.
 */
public class GameMap {
    private final MapSize size;
    private final Position spawn;
    private final boolean[][] blocked;

    public GameMap(MapSize size, Position spawn) {
        this.size = size;
        this.spawn = spawn;
        blocked = new boolean[size.height()][size.width()];
    }

    public Position spawn() { return spawn; }

    public void block(Position position) {
        if (contains(position)) {
            blocked[position.y()][position.x()] = true;
        }
    }

    public boolean isWalkable(Position position) {
        return contains(position) && !blocked[position.y()][position.x()];
    }

    boolean contains(Position position) {
        return size.contains(position);
    }
}
