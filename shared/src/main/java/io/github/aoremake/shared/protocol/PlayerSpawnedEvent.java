package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record PlayerSpawnedEvent(int playerId, Position position) implements ServerEvent {

    @Override
    public int opcode() {
        return Opcodes.PLAYER_SPAWNED;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeInt(playerId);
        position.writeTo(out);
    }

    public static PlayerSpawnedEvent readFrom(DataInputStream in) throws IOException {
        return new PlayerSpawnedEvent(in.readInt(), Position.readFrom(in));
    }
}
