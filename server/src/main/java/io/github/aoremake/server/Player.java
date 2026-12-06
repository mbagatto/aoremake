package io.github.aoremake.server;

import io.github.aoremake.shared.Direction;
import io.github.aoremake.shared.Position;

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
