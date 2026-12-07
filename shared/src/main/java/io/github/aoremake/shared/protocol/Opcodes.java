package io.github.aoremake.shared.protocol;

public final class Opcodes {
    public static final int MOVE = 0x01;

    public static final int PLAYER_MOVED = 0x80;

    public static final int WELCOME = 0x81;

    public static final int PLAYER_SPAWNED = 0x82;

    public static final int PLAYER_LEFT = 0x83;

    private Opcodes() {}
}
