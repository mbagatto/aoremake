package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public record WelcomeEvent(PlayerId id, Position position) implements ServerEvent {

    @Override
    public int opcode() {
        return Opcodes.WELCOME;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        id.writeTo(out);
        position.writeTo(out);
    }

    @Override
    public void dispatchTo(EventHandler handler) {
        handler.onWelcome(this);
    }

    public static WelcomeEvent readFrom(DataInputStream in) throws IOException {
        return new WelcomeEvent(PlayerId.readFrom(in), Position.readFrom(in));
    }
}
