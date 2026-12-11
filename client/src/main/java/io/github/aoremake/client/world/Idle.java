package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Position;

public class Idle implements Motion {
    private final Point position;

    public Idle(Position position) {
        this.position = new Point(position.x(), position.y());
    }

    @Override
    public void update(float delta) {
        // no se mueve
    }

    @Override
    public Point position() {
        return position;
    }

    @Override
    public boolean isFinished() {
        return true;
    }
}
