package io.github.aoremake.server.game;

/* Todo lo que el juego puede recibir desde la red: conexiones, comandos y desconexiones. */
public sealed interface GameInput permits PlayerConnected, PlayerCommand, PlayerDisconnected {
}
