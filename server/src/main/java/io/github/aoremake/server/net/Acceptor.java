package io.github.aoremake.server.net;

import io.github.aoremake.server.game.GameInput;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CopyOnWriteArrayList;

public class Acceptor implements Runnable {
    private final ServerSocket listener;
    private final List<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private final BlockingQueue<GameInput> gameInputs;
    private int nextPlayerId = 1;

    public Acceptor(ServerSocket listener, BlockingQueue<GameInput> gameInputs) {
        this.listener = listener;
        this.gameInputs = gameInputs;
    }

    @Override
    public void run() {
        try {
            while (true) {
                Socket client = listener.accept();
                try {
                    ClientHandler handler = new ClientHandler(client, gameInputs, nextPlayerId++);
                    clients.add(handler);
                    handler.start();
                } catch (IOException e) {
                    Sockets.closeQuietly(client);
                    System.err.println("No se pudo crear el nuevo cliente: " + e.getMessage());
                }
            }
        } catch (SocketException ignored) {
            // el listener se cerró desde stop(): salida normal
        } catch (IOException e) {
            throw new RuntimeException("Error al aceptar conexiones", e);
        } finally {
            for (ClientHandler handler : clients) {
                handler.stop();
            }
        }
    }

    public void stop() throws IOException {
        listener.close();
    }
}
