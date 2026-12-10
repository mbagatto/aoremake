package io.github.aoremake.client.input;

import io.github.aoremake.client.world.ClientMovement;

public final class StepPacer {
    private float cooldown = 0;

    public void update(float delta) {
        cooldown = Math.max(0, cooldown - delta);
    }

    public boolean tryStart() {
        if (cooldown > 0) {
            return false;
        }
        cooldown = ClientMovement.STEP_SECONDS;
        return true;
    }
}
