package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Position;

public record MapSize(int width, int height) {

    public MapSize {
        if (width <= 0 || height <= 0) {
            throw new InvalidMapException("Tamaño de mapa inválido: " + width + "x" + height);
        }
    }

    public boolean contains(Position position) {
        return 0 <= position.y()
            && position.y() < height()
            && 0 <= position.x()
            && position.x() < width();
    }
}
