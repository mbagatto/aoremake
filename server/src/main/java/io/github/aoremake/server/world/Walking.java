package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Movement;

import java.time.Duration;

public record Walking(Duration remaining) implements MovementState {

    static Walking start() {
        return new Walking(Movement.STEP_DURATION);
    }

    @Override
    public MovementState tryStep(Player player, Direction direction, World world) {
        return new WalkingWithNext(remaining, direction);
    }

    @Override
    public MovementState tick(Player player, World world, Duration elapsed) {
        Duration left = remaining.minus(elapsed);
        return left.isPositive() ? new Walking(left) : Standing.INSTANCE;
    }
}
