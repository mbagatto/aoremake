package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Direction;

public interface AvatarView {
    Point position();
    Direction facing();
    float walkPhase();
}
