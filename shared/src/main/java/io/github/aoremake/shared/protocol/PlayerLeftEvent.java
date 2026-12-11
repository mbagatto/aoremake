package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.PlayerId;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/*
 * ServerEvent: un jugador se desconectó y hay que dejar de dibujarlo.
 */
public record PlayerLeftEvent(PlayerId id) implements ServerEvent {
    @Override
    public int opcode() {
        return Opcodes.PLAYER_LEFT;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        id.writeTo(out);
    }

    @Override
    public void dispatchTo(EventHandler handler) {
        handler.onPlayerLeft(this);
    }

    public static PlayerLeftEvent readFrom(DataInputStream in) throws IOException {
        return new PlayerLeftEvent(PlayerId.readFrom(in));
    }
}
