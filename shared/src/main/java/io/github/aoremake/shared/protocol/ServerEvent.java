package io.github.aoremake.shared.protocol;

/*
 * Mensaje que el servidor le manda al cliente. Cada evento sabe a qué
 * método del handler corresponde.
 */
public interface ServerEvent extends Message {
    void dispatchTo(EventHandler handler);
}
