package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;

public class Player {
    private Pose pose;
    private MovementState movement = Standing.INSTANCE;

    public Player() {
        this.pose = new Pose(null, Direction.DOWN);
    }

    public Pose pose() {
        return pose;
    }

    public Position position() {
        return pose.position();
    }

    public Direction facingDirection() {
        return pose.facing();
    }

    public void tryStep(Direction direction, World world) {
        movement = movement.tryStep(this, direction, world);
    }

    public void tick() { movement = movement.tick(); }

    void placeAt(Position destination) {
        pose = new Pose(destination, pose.facing());
    }

    void face(Direction direction) {
        pose = new Pose(pose.position(), direction);
    }
}
