package io.github.aoremake.client.input;

import io.github.aoremake.shared.model.Direction;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

public final class HeldDirections {
    private final Deque<Direction> held = new ArrayDeque<>();

    public void press(Direction direction) {
        held.remove(direction);
        held.addFirst(direction);
    }

    public void release(Direction direction) {
        held.remove(direction);
    }

    public Optional<Direction> current() {
        return Optional.ofNullable(held.peekFirst());
    }
}
