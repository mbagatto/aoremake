package io.github.aoremake.shared.net;

import io.github.aoremake.shared.concurrent.Queue;
import io.github.aoremake.shared.concurrent.QueueClosedException;
import io.github.aoremake.shared.concurrent.Worker;
import io.github.aoremake.shared.protocol.Message;
import io.github.aoremake.shared.protocol.MessageReader;

import java.io.IOException;

public class Receiver<T extends Message> extends Worker {
    private final MessageReader<T> reader;
    private final Queue<T> queue;

    public Receiver(MessageReader<T> reader, Queue<T> queue) {
        this.reader = reader;
        this.queue = queue;
    }

    @Override
    protected void run() {
        try {
            while (shouldKeepRunning()) {
                T message = reader.read();
                queue.push(message);
            }
        } catch (QueueClosedException ignored) {
            // salida normal: cerraron la cola
        } catch (IOException ignored) {
            // se cortó la conexión o se cerró el socket o llegaron datos inválidos
        }
    }
}
