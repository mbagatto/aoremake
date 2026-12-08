package io.github.aoremake.shared.protocol;

/*
 * Recibe los comandos del cliente ya clasificados por tipo: cada comando
 * llama al método que le corresponde.
 */
public interface CommandHandler {
    void onMove(int playerId, MoveCommand move);
}
