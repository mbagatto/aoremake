package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;

public final class Standing implements MovementState {
    public static final Standing INSTANCE = new Standing();

    private Standing() {}

    @Override
    public MovementState tryStep(Player player, Direction direction, World world) {
        player.face(direction);
        return world.move(player, direction) ? new Walking(Walking.STEP_TICKS) : this;
    }

    @Override
    public MovementState tick() {
        return this;
    }
}
