package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Movement;

import java.time.Duration;

public final class Standing implements MovementState {
    public static final Standing INSTANCE = new Standing();

    private Standing() {}

    @Override
    public MovementState tryStep(Player player, Direction direction, World world) {
        player.face(direction);
        return world.move(player, direction) ? new Walking(Movement.STEP_DURATION) : this;
    }

    @Override
    public MovementState tick(Duration elapsed) {
        return this;
    }
}
