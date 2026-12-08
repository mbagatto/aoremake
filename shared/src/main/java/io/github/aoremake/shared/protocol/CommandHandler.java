package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.PlayerId;

/*
 * Recibe los comandos del cliente ya clasificados por tipo: cada comando
 * llama al método que le corresponde.
 */
public interface CommandHandler {
    void onMove(PlayerId playerId, MoveCommand move);
}
