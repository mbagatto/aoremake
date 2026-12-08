package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record PlayerSpawnedEvent(PlayerId id, Position position) implements ServerEvent {

    @Override
    public int opcode() {
        return Opcodes.PLAYER_SPAWNED;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        id.writeTo(out);
        position.writeTo(out);
    }

    @Override
    public void dispatchTo(EventHandler handler) {
        handler.onPlayerSpawned(this);
    }

    public static PlayerSpawnedEvent readFrom(DataInputStream in) throws IOException {
        return new PlayerSpawnedEvent(PlayerId.readFrom(in), Position.readFrom(in));
    }
}
