package io.github.aoremake.server.net;

import io.github.aoremake.server.game.GameInput;
import io.github.aoremake.server.game.PlayerCommand;
import io.github.aoremake.server.game.PlayerConnected;
import io.github.aoremake.server.game.PlayerDisconnected;
import io.github.aoremake.shared.protocol.Message;
import io.github.aoremake.shared.protocol.ProtocolReader;
import io.github.aoremake.shared.protocol.ProtocolWriter;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class ClientHandler {
    private final Socket socket;
    private final BlockingQueue<Message> senderQueue = new LinkedBlockingQueue<>();
    private final BlockingQueue<GameInput> gameInputs;
    private final ProtocolWriter writer;
    private final ProtocolReader reader;
    private final AtomicBoolean disconnected = new AtomicBoolean(false);
    private final int playerId;
    private Thread sender;
    private Thread receiver;

    public ClientHandler(Socket socket, BlockingQueue<GameInput> gameInputs, int playerId) throws IOException {
        this.socket = socket;
        this.gameInputs = gameInputs;
        this.playerId = playerId;
        writer = new ProtocolWriter(new DataOutputStream(socket.getOutputStream()));
        reader = new ProtocolReader(new DataInputStream(socket.getInputStream()));
    }

    public void start() {
        gameInputs.add(new PlayerConnected(playerId));
        sender = Thread.ofVirtual().start(this::sendLoop);
        receiver = Thread.ofVirtual().start(this::receiveLoop);
    }

    public void stop() {
        if (sender != null) {
            sender.interrupt();
        }
        Sockets.closeQuietly(socket);
        try {
            sender.join();
            receiver.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // private methods
    private void sendLoop() {
        try {
            while (true) {
                writer.write(senderQueue.take());
            }
        } catch (InterruptedException e) {
            // stop() interrumpió el hilo: salida normal
        } catch (IOException e) {
            disconnect();
        }
    }

    private void receiveLoop() {
        try {
            while (true) {
                gameInputs.add(new PlayerCommand(playerId, reader.read()));
            }
        } catch (IOException e) {
            stop();
        }
    }

    private void disconnect() {
        if (!disconnected.compareAndSet(false, true)) {
            return;
        }
        Sockets.closeQuietly(socket);
        if (sender != null) {
            sender.interrupt();
        }
        gameInputs.add(new PlayerDisconnected(playerId));
    }
}
