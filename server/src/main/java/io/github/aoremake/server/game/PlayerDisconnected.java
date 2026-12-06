package io.github.aoremake.server.game;

/* Un jugador se desconectó y hay que sacarlo del mundo. */
public record PlayerDisconnected(int playerId) implements GameInput {
}
