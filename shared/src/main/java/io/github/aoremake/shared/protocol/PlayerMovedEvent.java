package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record PlayerMovedEvent(int playerId, Position position, Direction direction) implements Message {

    @Override
    public int opcode() {
        return Opcodes.PLAYER_MOVED;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeInt(playerId);
        position.writeTo(out);
        out.writeByte(direction.code());
    }

    public static PlayerMovedEvent readFrom(DataInputStream in) throws IOException {
        int playerId = in.readInt();
        Position position = Position.readFrom(in);
        int code = in.readUnsignedByte();
        Direction direction;
        try {
            direction = Direction.fromCode(code);
        } catch (IllegalArgumentException e) {
            throw new ProtocolException("Código de dirección desconocido: " + code, e);
        }
        return new PlayerMovedEvent(playerId, position, direction);
    }
}
