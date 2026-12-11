package io.github.aoremake.shared.net;

import java.io.Closeable;
import java.io.IOException;

/*
 * Utilidades para cerrar sockets y streams sin tener que manejar
 * una IOException que no se puede resolver.
 */
public final class Closeables {

    private Closeables() {}

    public static void closeQuietly(Closeable closeable) {
        try {
            closeable.close();
        } catch (IOException ignored) {
            // si falla cerrar algo que ya descartamos, no hay nada que hacer
        }
    }
}
