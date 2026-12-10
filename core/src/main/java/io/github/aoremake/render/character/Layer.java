package io.github.aoremake.render.character;

public enum Layer {
    BODY(0),
    HEAD(4),
    HELMET(4),
    WEAPON(0);

    private final float offsetY;

    Layer(float offsetY) {
        this.offsetY = offsetY;
    }

    public float offsetY() {
        return offsetY;
    }
}
