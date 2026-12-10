package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/*
 * ServerEvent: un jugador quedó en esta posición mirando hacia esta dirección.
 */
public record PlayerMovedEvent(PlayerId id, Pose pose) implements ServerEvent {

    @Override
    public int opcode() {
        return Opcodes.PLAYER_MOVED;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        id.writeTo(out);
        PoseCodec.writeTo(out, pose);
    }

    @Override
    public void dispatchTo(EventHandler handler) {
        handler.onPlayerMoved(this);
    }

    public static PlayerMovedEvent readFrom(DataInputStream in) throws IOException {
        PlayerId id = PlayerId.readFrom(in);
        Position position = Position.readFrom(in);
        Direction facing = DirectionCodec.readFrom(in);
        return new PlayerMovedEvent(id, new Pose(position, facing));
    }
}
