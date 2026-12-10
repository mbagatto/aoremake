package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;

public record Walking(int ticksLeft) implements MovementState {
    public static final int STEP_TICKS = 4; // 4 ticks * 50ms = 200ms

    @Override
    public MovementState tryStep(Player player, Direction direction, World world) {
        return this; // a mitad de un paso, se ignora
    }

    @Override
    public MovementState tick() {
        return ticksLeft > 1 ? new Walking(ticksLeft - 1) : Standing.INSTANCE;
    }
}
