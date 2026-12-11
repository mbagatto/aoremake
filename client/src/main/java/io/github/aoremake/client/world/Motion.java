package io.github.aoremake.client.world;

public interface Motion {
    void update(float delta);
    Point position();
    boolean isFinished();
}
