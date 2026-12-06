package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;

public class Player {
    private Position position;
    private Direction facing = Direction.DOWN;

    public Position position() {
        return position;
    }

    public Direction facingDirection() { return facing; }

    void placeAt(Position position) {
        this.position = position;
    }

    void face(Direction direction) {
        facing = direction;
    }
}
