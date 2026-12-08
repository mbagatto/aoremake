package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/*
 * ServerEvent: un jugador quedó en esta posición mirando hacia esta dirección.
 */
public record PlayerMovedEvent(int playerId, Position position, Direction direction) implements ServerEvent {

    @Override
    public int opcode() {
        return Opcodes.PLAYER_MOVED;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeInt(playerId);
        position.writeTo(out);
        DirectionCodec.writeTo(out, direction);
    }

    public static PlayerMovedEvent readFrom(DataInputStream in) throws IOException {
        int playerId = in.readInt();
        Position position = Position.readFrom(in);
        Direction direction = DirectionCodec.readFrom(in);
        return new PlayerMovedEvent(playerId, position, direction);
    }
}
