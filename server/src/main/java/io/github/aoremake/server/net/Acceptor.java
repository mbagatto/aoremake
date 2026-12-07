package io.github.aoremake.server.net;

import io.github.aoremake.shared.concurrent.Worker;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.List;

/*
 * Hilo que acepta conexiones nuevas y crea un ClientHandler por cliente.
 */
public class Acceptor extends Worker {
    private final ServerSocket listener;
    private final List<ClientHandler> clients;
    private int nextPlayerId = 1;

    public Acceptor(ServerSocket listener, List<ClientHandler> clients) {
        this.listener = listener;
        this.clients = clients;
    }

    @Override
    protected void run() {
        try {
            while (!listener.isClosed()) {
                Socket peer = listener.accept();
                try {
                    ClientHandler client = new ClientHandler(peer, nextPlayerId++);
                    reap();
                    clients.add(client);
                    client.start();
                } catch (IOException e) {
                    Sockets.closeQuietly(peer);
                    System.err.println("No se pudo crear el cliente: " + e.getMessage());
                }
            }
        } catch (SocketException ignored) {
            // salida normal: cerraron el listener desde stop()
        } catch (IOException e) {
            System.err.println("Error al aceptar conexiones: " + e.getMessage());
        } finally {
            clear();
        }
    }

    @Override
    public void stop() {
        super.stop();
        Sockets.closeQuietly(listener);
    }

    private void reap() {
        clients.removeIf(client -> {
            boolean dead = !client.isAlive();
            if (dead) {
                client.stop(); // sin este paso, el sender no se despierta
                client.join();
            }
            return dead;
        });
    }

    private void clear() {
        for (ClientHandler client : clients) {
            client.stop();
            client.join();
        }
        clients.clear();
    }
}
