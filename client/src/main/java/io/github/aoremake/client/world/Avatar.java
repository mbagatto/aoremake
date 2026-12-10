package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Movement;
import io.github.aoremake.shared.model.Pose;

public final class Avatar implements AvatarView {
    static final float STEP_SECONDS = Movement.STEP_DURATION.toMillis() / 1000f;

    private Pose pose;
    private Motion motion;

    public Avatar(Pose pose) {
        this.pose = pose;
        this.motion = new Idle(pose.position());
    }

    @Override
    public Point position() {
        return motion.position();
    }

    @Override
    public Direction facing() {
        return pose.facing();
    }

    public void moveTo(Pose destination) {
        if (!destination.position().equals(pose.position())) {
            motion = new Step(pose.position(), destination.position(), STEP_SECONDS);
        }
        pose = destination;
    }

    public void update(float delta) {
        motion.update(delta);
    }
}
