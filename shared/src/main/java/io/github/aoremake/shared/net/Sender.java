package io.github.aoremake.shared.net;

import io.github.aoremake.shared.concurrent.Queue;
import io.github.aoremake.shared.concurrent.QueueClosedException;
import io.github.aoremake.shared.concurrent.Worker;
import io.github.aoremake.shared.protocol.Message;
import io.github.aoremake.shared.protocol.ProtocolWriter;

import java.io.IOException;

public class Sender<T extends Message> extends Worker {
    private final ProtocolWriter writer;
    private final Queue<T> queue;

    public Sender(ProtocolWriter writer, Queue<T> queue) {
        this.writer = writer;
        this.queue = queue;
    }

    @Override
    protected void run() {
        try {
            while (shouldKeepRunning()) {
                writer.write(queue.pop());
            }
        } catch (QueueClosedException ignored) {
            // salida normal: cerraron la cola
        } catch (IOException ignored) {
            // se cortó la conexión: el sender termina
        }
    }

    @Override
    public void stop() {
        super.stop();
        queue.close(); // sin este paso, el Sender no se despierta si está bloqueado en queue.pop()
    }
}
