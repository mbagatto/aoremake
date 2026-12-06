package io.github.aoremake.server.net;

import java.io.IOException;
import java.net.Socket;

final class Sockets {

    private Sockets() {}

    static void closeQuietly(Socket socket) {
        try {
            socket.close();
        } catch (IOException ignored) {
            // si falla cerrar un socket que ya descartamos, no hay nada que hacer
        }
    }
}
