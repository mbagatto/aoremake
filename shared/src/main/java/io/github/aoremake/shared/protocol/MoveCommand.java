package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record MoveCommand(Direction direction) implements Message {

    @Override
    public int opcode() {
        return Opcodes.MOVE;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeByte(direction.code());
    }

    public static MoveCommand readFrom(DataInputStream in) throws IOException {
        int code = in.readUnsignedByte();
        Direction direction;
        try {
            direction = Direction.fromCode(code);
        } catch (IllegalArgumentException e) {
            throw new ProtocolException("Código de dirección desconocido: " + code, e);
        }
        return new MoveCommand(direction);
    }
}
