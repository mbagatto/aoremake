package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;

import java.time.Duration;

public record WalkingWithNext(Duration remaining, Direction next) implements MovementState {

    @Override
    public MovementState tryStep(Player player, Direction direction, World world) {
        return new WalkingWithNext(remaining, direction);
    }

    @Override
    public MovementState tick(Player player, World world, Duration elapsed) {
        Duration left = remaining.minus(elapsed);
        return left.isPositive()
            ? new WalkingWithNext(left, next)
            : Standing.INSTANCE.tryStep(player, next, world);
    }
}
