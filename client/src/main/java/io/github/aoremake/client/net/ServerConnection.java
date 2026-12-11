package io.github.aoremake.client.net;

import io.github.aoremake.shared.concurrent.Queue;
import io.github.aoremake.shared.concurrent.QueueClosedException;
import io.github.aoremake.shared.net.Closeables;
import io.github.aoremake.shared.net.Receiver;
import io.github.aoremake.shared.net.Sender;
import io.github.aoremake.shared.protocol.ClientCommand;
import io.github.aoremake.shared.protocol.EventReader;
import io.github.aoremake.shared.protocol.ProtocolWriter;
import io.github.aoremake.shared.protocol.ServerEvent;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Optional;

/*
 * Conexión del cliente con el servidor: dueña del socket, su sender, su receiver
 * y sus dos colas. El render loop la usa sin bloquearse nunca en la red.
 */
public class ServerConnection {
    private static final int QUEUE_CAPACITY = 100;

    private final Socket socket;
    private final Queue<ClientCommand> outQueue = new Queue<>(QUEUE_CAPACITY);
    private final Queue<ServerEvent> inQueue = new Queue<>(QUEUE_CAPACITY);
    private final Sender<ClientCommand> sender;
    private final Receiver<ServerEvent> receiver;

    public ServerConnection(String host, int port) throws IOException {
        socket = new Socket(host, port);
        ProtocolWriter writer = new ProtocolWriter(new DataOutputStream(socket.getOutputStream()));
        EventReader reader = new EventReader(new DataInputStream(socket.getInputStream()));
        sender = new Sender<>(writer, outQueue);
        receiver = new Receiver<>(reader, inQueue);
    }

    public void start() {
        sender.start();
        receiver.start();
    }

    public void send(ClientCommand command) {
        try {
            outQueue.tryPush(command); // si la cola está llena, el comando se descarta
        } catch (QueueClosedException ignored) {
            // la conexión ya se cerró: no hay a quién mandarle el comando
        }
    }

    public Optional<ServerEvent> tryReceive() {
        return inQueue.tryPop();
    }

    public boolean isAlive() { return sender.isAlive() && receiver.isAlive(); }

    public void close() {
        Closeables.closeQuietly(socket);
        sender.stop();
        sender.join();
        receiver.join();
    }
}
