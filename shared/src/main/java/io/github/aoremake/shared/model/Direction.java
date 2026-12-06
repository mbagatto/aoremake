package io.github.aoremake.shared.model;

public enum Direction {
    UP(1), DOWN(2), LEFT(3), RIGHT(4);

    private final int code;

    Direction(int code) {
        this.code = code;
    }

    public int code() {
        return code;
    }

    public static Direction fromCode(int code) {
        for (Direction direction : values()) {
            if (direction.code == code) {
                return direction;
            }
        }
        throw new IllegalArgumentException("Código de dirección desconocido: " + code);
    }
}
