package io.github.aoremake.shared.model;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record Position(int x, int y) {

    public Position adjacent(Direction direction) {
        return switch (direction) {
            case UP -> new Position(x, y - 1);
            case DOWN -> new Position(x, y + 1);
            case RIGHT -> new Position(x + 1, y);
            case LEFT -> new Position(x - 1, y);
        };
    }

    public void writeTo(DataOutputStream out) throws IOException {
        out.writeShort(x);
        out.writeShort(y);
    }

    public static Position readFrom(DataInputStream in) throws IOException {
        return new Position(in.readShort(), in.readShort());
    }
}
