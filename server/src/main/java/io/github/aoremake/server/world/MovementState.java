package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;

import java.time.Duration;

public interface MovementState {
    MovementState tryStep(Player player, Direction direction, World world);
    MovementState tick(Player player, World world, Duration elapsed);
}
