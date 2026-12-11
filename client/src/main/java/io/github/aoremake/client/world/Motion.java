package io.github.aoremake.client.world;

public interface Motion {
    Motion update(float delta);
    Point position();
    float walkProgress();
}
