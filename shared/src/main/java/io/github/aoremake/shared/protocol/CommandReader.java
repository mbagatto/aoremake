package io.github.aoremake.shared.protocol;

import java.io.DataInputStream;
import java.io.IOException;

public class CommandReader implements MessageReader<ClientCommand> {
    private final DataInputStream in;

    public CommandReader(DataInputStream in) {
        this.in = in;
    }

    public ClientCommand read() throws IOException {
        int opcode = in.readUnsignedByte();
        return switch (opcode) {
            case Opcodes.MOVE -> MoveCommand.readFrom(in);
            default -> throw new ProtocolException("Opcode de comando desconocido " + opcode);
        };
    }
}
