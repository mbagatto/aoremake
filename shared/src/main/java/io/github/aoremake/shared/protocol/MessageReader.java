package io.github.aoremake.shared.protocol;

import java.io.IOException;

/*
 * Algo que lee del socket mensajes de un tipo T.
 */
public interface MessageReader<T extends Message> {
    T read() throws IOException;
}
