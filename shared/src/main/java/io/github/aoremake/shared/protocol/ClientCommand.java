package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.PlayerId;

/*
 * Mensaje que el cliente le manda al servidor. Cada comando sabe a qué
 * método del handler corresponde.
 */
public interface ClientCommand extends Message {
    void dispatchTo(CommandHandler handler, PlayerId playerId);
}
