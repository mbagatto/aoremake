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

    public void update(float delta) {
        elapsed += delta;
    }

    public Point position() {
        float progress = Math.min(elapsed / duration, 1f);
        return new Point(
            from.x() + (to.x() - from.x()) * progress,
            from.y() + (to.y() - from.y()) * progress);
    }

    public boolean isFinished() {
        return elapsed >= duration;
    }
}
