package io.github.aoremake.render;

import io.github.aoremake.client.world.AvatarView;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

final class DepthOrder {

    private DepthOrder() {}

    static List<AvatarView> backToFront(Collection<AvatarView> avatars) {
        return avatars.stream()
            .sorted(Comparator.comparingDouble(avatar -> avatar.position().y()))
            .toList();
    }
}
