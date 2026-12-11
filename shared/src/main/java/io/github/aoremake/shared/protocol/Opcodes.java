package io.github.aoremake.shared.protocol;

/*
 * Códigos de operación del protocolo.
 * 0x01–0x7F: cliente → servidor
 * 0x80–0xFF: servidor → cliente
 */
final class Opcodes {
    private Opcodes() {}

    /*
        CLIENT COMMANDS
     */
    static final int MOVE = 0x01;

    /*
        SERVER EVENTS
     */
    static final int WELCOME = 0x80;
    static final int PLAYER_MOVED = 0x81;
    static final int PLAYER_SPAWNED = 0x82;
    static final int PLAYER_LEFT = 0x83;
}
