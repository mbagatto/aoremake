package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Position;

public final class Step implements Motion {
    private final Position from;
    private final Position to;
    private final float duration;
    private float elapsed = 0;

    public Step(Position from, Position to, float duration) {
        this.from = from;
        this.to = to;
        this.duration = duration;
    }

    @Override
    public Motion update(float delta) {
        elapsed += delta;
        return isFinished() ? new Idle(to) : this;
    }

    @Override
    public Point position() {
        float progress = walkProgress();
        return new Point(
            from.x() + (to.x() - from.x()) * progress,
            from.y() + (to.y() - from.y()) * progress);
    }

    @Override
    public float walkProgress() {
        return Math.min(elapsed / duration, 1f);
    }

    private boolean isFinished() {
        return elapsed >= duration;
    }
}
