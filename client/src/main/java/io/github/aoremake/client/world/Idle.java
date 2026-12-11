package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Position;

public final class Idle implements Motion {
    private final Point position;

    public Idle(Position position) {
        this.position = new Point(position.x(), position.y());
    }

    @Override
    public Motion update(float delta) {
        // no se mueve
        return this;
    }

    @Override
    public Point position() {
        return position;
    }

    @Override
    public float walkProgress() {
        return 0;
    }
}
