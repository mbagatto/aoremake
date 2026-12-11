package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Movement;

public final class ClientMovement {
    public static final float STEP_SECONDS = Movement.STEP_DURATION.toMillis() / 1000f;

    private ClientMovement() {}
}
