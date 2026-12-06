package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record PlayerMovedEvent(int playerId, Position position) implements Message {

    @Override
    public int opcode() {
        return Opcodes.PLAYER_MOVED;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeInt(playerId);
        position.writeTo(out);
    }

    public static PlayerMovedEvent readFrom(DataInputStream in) throws IOException {
        return new PlayerMovedEvent(in.readInt(), Position.readFrom(in));
    }
}
