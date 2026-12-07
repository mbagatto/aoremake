package io.github.aoremake.server.net;

import java.io.*;
import java.net.Socket;

/*
 * Socket falso para tests: lo que se lee nunca termina hasta que se cierra,
 * y lo que se escribe queda en memoria. Simula un cliente conectado y callado.
 */
public class FakeSocket extends Socket {
    private final PipedOutputStream feed = new PipedOutputStream();
    private final PipedInputStream input;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    FakeSocket() throws IOException {
        input = new PipedInputStream(feed);
    }

    @Override
    public InputStream getInputStream() {
        return input;
    }

    @Override
    public OutputStream getOutputStream() {
        return output;
    }

    @Override
    public synchronized void close() throws IOException {
        feed.close();
        super.close();
    }
}
