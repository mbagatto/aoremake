package io.github.aoremake.render;

import io.github.aoremake.shared.model.Pose;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

final class DepthOrder {

    private DepthOrder() {}

    static List<Pose> backToFront(Collection<Pose> poses) {
        return poses.stream()
            .sorted(Comparator.comparingInt(pose -> pose.position().y()))
            .toList();
    }
}
