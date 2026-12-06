package io.github.aoremake.server.game;

/* Un jugador nuevo se conectó y hay que agregarlo al mundo. */
public record PlayerConnected(int playerId) implements GameInput {
}
