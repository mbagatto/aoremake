package io.github.aoremake.client.input;

import io.github.aoremake.client.world.ClientMovement;
import io.github.aoremake.shared.model.Direction;

public final class StepPacer {
    private float cooldown = 0;
    private Direction lastDirection; // null hasta el primer paso

    public void update(float delta) {
        cooldown = Math.max(0, cooldown - delta);
    }

    public boolean tryStart(Direction direction) {
        if (cooldown > 0 && direction.equals(lastDirection)) {
            return false;
        }
        cooldown = ClientMovement.STEP_SECONDS;
        lastDirection = direction;
        return true;
    }
}
