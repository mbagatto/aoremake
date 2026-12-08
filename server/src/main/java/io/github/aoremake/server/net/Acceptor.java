package io.github.aoremake.server.net;

import io.github.aoremake.shared.concurrent.Worker;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.net.Closeables;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;

/*
 * Hilo que acepta conexiones nuevas y crea un ClientHandler por cliente.
 */
public class Acceptor extends Worker {
    private final ServerSocket listener;
    private final ClientsMonitor clients;
    private int nextPlayerId = 1;

    public Acceptor(ServerSocket listener, ClientsMonitor clients) {
        this.listener = listener;
        this.clients = clients;
    }

    @Override
    protected void run() {
        try {
            while (shouldKeepRunning()) {
                Socket peer = listener.accept();
                try {
                    ClientHandler client = new ClientHandler(peer, new PlayerId(nextPlayerId++));
                    client.start();
                    reap();
                    clients.add(client);
                } catch (IOException e) {
                    Closeables.closeQuietly(peer);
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
        Closeables.closeQuietly(listener);
    }

    private void reap() {
        for (ClientHandler c : clients.removeDead()) {
            c.stop();
            c.join();
        }
    }

    private void clear() {
        for (ClientHandler c : clients.removeAll()) {
            c.stop();
            c.join();
        }
    }
}
