package io.github.aoremake.server.net;

import io.github.aoremake.shared.concurrent.Queue;
import io.github.aoremake.shared.concurrent.QueueClosedException;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.net.Closeables;
import io.github.aoremake.shared.net.Receiver;
import io.github.aoremake.shared.net.Sender;
import io.github.aoremake.shared.protocol.ClientCommand;
import io.github.aoremake.shared.protocol.CommandReader;
import io.github.aoremake.shared.protocol.ProtocolWriter;
import io.github.aoremake.shared.protocol.ServerEvent;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Optional;

/*
 * Un cliente conectado: dueño de su socket, su sender, su receiver y sus dos colas.
 */
public class ClientHandler {
    private static final int QUEUE_CAPACITY = 100;
    private final Socket socket;
    private final PlayerId id;
    private final Queue<ServerEvent> outQueue = new Queue<>(QUEUE_CAPACITY);
    private final Queue<ClientCommand> inQueue = new Queue<>(QUEUE_CAPACITY);
    private final Sender<ServerEvent> sender;
    private final Receiver<ClientCommand> receiver;

    public ClientHandler(Socket socket, PlayerId id) throws IOException {
        this.socket = socket;
        this.id = id;
        ProtocolWriter writer = new ProtocolWriter(new DataOutputStream(socket.getOutputStream()));
        CommandReader reader = new CommandReader(new DataInputStream(socket.getInputStream()));
        sender = new Sender<>(writer, outQueue);
        receiver = new Receiver<>(reader, inQueue);
    }

    public void start() {
        sender.start();
        receiver.start();
    }

    public void send(ServerEvent event) {
        try {
            outQueue.tryPush(event); // si la cola está llena, el mensaje se descarta
        } catch (QueueClosedException ignored) {
            // el cliente ya se detuvo: el mensaje no le llega
        }
    }

    public Optional<ClientCommand> tryReceive() {
        return inQueue.tryPop();
    }

    public boolean isAlive() {
        return sender.isAlive() && receiver.isAlive();
    }

    public void stop() {
        Closeables.closeQuietly(socket); // despierta al Receiver
        sender.stop(); // cierra la outQueue
    }

    public void join() {
        sender.join();
        receiver.join();
    }

    public PlayerId playerId() { return id; }
}
