package io.github.aoremake.render.character;

import io.github.aoremake.shared.model.Direction;

public enum SheetLayout {
    BODY(27, 47, 6, 6, 5, 5),
    HEAD(27, 64, 1, 1, 1, 1);

    private final int frameWidth;
    private final int frameHeight;
    private final int down, up, left, right;

    SheetLayout(int frameWidth, int frameHeight, int down, int up, int left, int right) {
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
        this.down = down;
        this.up = up;
        this.left = left;
        this.right = right;
    }

    int framesFacing(Direction direction) {
        return switch (direction) {
            case DOWN -> down;
            case UP -> up;
            case LEFT -> left;
            case RIGHT -> right;
        };
    }

    int frameWidth() {
        return frameWidth;
    }

    int frameHeight() {
        return frameHeight;
    }
}
