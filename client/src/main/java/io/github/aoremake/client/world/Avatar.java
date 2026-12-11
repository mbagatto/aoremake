package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Pose;

public final class Avatar implements AvatarView {
    private Pose pose;
    private Motion motion;
    private float nextStartPhase = 0;

    public Avatar(Pose pose) {
        this.pose = pose;
        this.motion = new Idle(pose.position());
    }

    public void moveTo(Pose destination) {
        if (!destination.position().equals(pose.position())) {
            motion = new Step(pose.position(), destination.position(), ClientMovement.STEP_SECONDS, nextStartPhase);
            nextStartPhase = (nextStartPhase + 1f / ClientMovement.STEPS_PER_WALK_CYCLE) % 1f;
        }
        pose = destination;
    }

    public void update(float delta) {
        motion = motion.update(delta);
    }

    @Override
    public Point position() {
        return motion.position();
    }

    @Override
    public Direction facing() {
        return pose.facing();
    }

    @Override
    public float walkPhase() {
        return motion.walkPhase();
    }
}
