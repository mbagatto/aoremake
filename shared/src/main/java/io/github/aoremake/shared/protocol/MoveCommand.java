package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/*
 * ClientCommand: pide mover a su jugador un tile en una dirección.
 */
public record MoveCommand(Direction direction) implements ClientCommand {

    @Override
    public int opcode() {
        return Opcodes.MOVE;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        DirectionCodec.writeTo(out, direction);
    }

    @Override
    public void dispatchTo(CommandHandler handler, PlayerId id) {
        handler.onMove(id, this);
    }

    public static MoveCommand readFrom(DataInputStream in) throws IOException {
        return new MoveCommand(DirectionCodec.readFrom(in));
    }
}
