package io.github.aoremake.shared.protocol;

import java.io.DataInputStream;
import java.io.IOException;

/*
 * Lee del socket los mensajes que manda el servidor. Rechaza cualquier
 * opcode que no sea de un evento, incluidos los de comandos.
 */
public class EventReader implements MessageReader<ServerEvent> {
    private final DataInputStream in;

    public EventReader(DataInputStream in) {
        this.in = in;
    }

    public ServerEvent read() throws IOException {
        int opcode = in.readUnsignedByte();
        return switch (opcode) {
            case Opcodes.WELCOME -> WelcomeEvent.readFrom(in);
            case Opcodes.PLAYER_MOVED -> PlayerMovedEvent.readFrom(in);
            case Opcodes.PLAYER_SPAWNED -> PlayerSpawnedEvent.readFrom(in);
            case Opcodes.PLAYER_LEFT -> PlayerLeftEvent.readFrom(in);
            default -> throw new ProtocolException("Opcode de evento desconocido: " + opcode);
        };
    }
}
