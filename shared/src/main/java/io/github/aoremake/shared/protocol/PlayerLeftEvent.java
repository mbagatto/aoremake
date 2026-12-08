package io.github.aoremake.shared.protocol;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record PlayerLeftEvent(int playerId) implements ServerEvent {
    @Override
    public int opcode() {
        return Opcodes.PLAYER_LEFT;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeInt(playerId);
    }

    public static PlayerLeftEvent readFrom(DataInputStream in) throws IOException {
        return new PlayerLeftEvent(in.readInt());
    }
}
