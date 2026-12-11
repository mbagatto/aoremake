package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;

public final class Avatar implements AvatarView {
    private Pose pose;
    private Motion motion;
    private float nextStartPhase = 0;

    public Avatar(Pose pose) {
        this.pose = pose;
        this.motion = new Idle(pose.position());
    }

    @Override
    public Point position() {
        return motion.position();
    }

    @Override
    public Stance stance() {
        return new Stance(pose.facing(), motion.walkPhase());
    }

    public void moveTo(Pose destination) {
        if (!destination.position().equals(pose.position())) {
            startStepTo(destination.position());
        }
        pose = destination;
    }

    public void update(float delta) {
        motion = motion.update(delta);
    }

    private void startStepTo(Position destination) {
        motion = new Step(pose.position(), destination, ClientMovement.STEP_SECONDS, nextStartPhase);
        nextStartPhase = (nextStartPhase + 1f / ClientMovement.STEPS_PER_WALK_CYCLE) % 1f;
    }
}
