package io.github.aoremake.shared.protocol;

import java.io.DataInputStream;
import java.io.IOException;

public class ProtocolReader {
    private final DataInputStream in;

    public ProtocolReader(DataInputStream in) {
        this.in = in;
    }

    public Message read() throws IOException {
        int opcode = in.readUnsignedByte();
        return switch (opcode) {
            case Opcodes.MOVE -> MoveCommand.readFrom(in);
            case Opcodes.PLAYER_MOVED -> PlayerMovedEvent.readFrom(in);
            case Opcodes.WELCOME -> WelcomeEvent.readFrom(in);
            case Opcodes.PLAYER_SPAWNED -> PlayerSpawnedEvent.readFrom(in);
            case Opcodes.PLAYER_LEFT -> PlayerLeftEvent.readFrom(in);
            default -> throw new ProtocolException("Código de operación desconocido: " + opcode);
        };
    }
}
