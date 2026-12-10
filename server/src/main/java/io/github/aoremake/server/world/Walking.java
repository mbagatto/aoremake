package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Movement;

import java.time.Duration;

public record Walking(Duration remaining) implements MovementState {

    public Walking() {
        this(Movement.STEP_DURATION);
    }

    @Override
    public MovementState tryStep(Player player, Direction direction, World world) {
        return this; // a mitad de un paso, se ignora
    }

    @Override
    public MovementState tick(Duration elapsed) {
        Duration left = remaining.minus(elapsed);
        return left.isPositive() ? new Walking(left) : Standing.INSTANCE;
    }
}
