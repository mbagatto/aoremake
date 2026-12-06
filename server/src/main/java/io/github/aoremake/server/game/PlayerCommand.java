package io.github.aoremake.server.game;

import io.github.aoremake.shared.protocol.Message;

/* Un mensaje que mandó un jugador, junto con quién lo mandó. */
public record PlayerCommand(int playerId, Message message) implements GameInput {
}
