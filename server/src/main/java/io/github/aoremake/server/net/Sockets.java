package io.github.aoremake.server.net;

import java.io.Closeable;
import java.io.IOException;

final class Sockets {

    private Sockets() {}

    static void closeQuietly(Closeable closeable) {
        try {
            closeable.close();
        } catch (IOException ignored) {
            // si falla cerrar algo que ya descartamos, no hay nada que hacer
        }
    }
}
