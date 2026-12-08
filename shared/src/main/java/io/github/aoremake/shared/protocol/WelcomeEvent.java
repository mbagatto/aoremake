package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record WelcomeEvent(int playerId, Position position) implements ServerEvent {

    @Override
    public int opcode() {
        return Opcodes.WELCOME;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeInt(playerId);
        position.writeTo(out);
    }

    public static WelcomeEvent readFrom(DataInputStream in) throws IOException {
        return new WelcomeEvent(in.readInt(), Position.readFrom(in));
    }
}
