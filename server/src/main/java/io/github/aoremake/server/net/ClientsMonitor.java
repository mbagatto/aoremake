package io.github.aoremake.server.net;

import io.github.aoremake.shared.protocol.PlayerLeftEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class ClientsMonitor {
    private final List<ClientHandler> clients = new ArrayList<>();
    private final ReentrantLock lock = new ReentrantLock();

    public List<ClientHandler> snapshot() {
        lock.lock();
        try {
            return List.copyOf(clients);
        } finally {
            lock.unlock();
        }
    }

    public void add(ClientHandler client) {
        lock.lock();
        try {
            clients.add(client);
        } finally {
            lock.unlock();
        }
    }

    public List<ClientHandler> removeDead() {
        lock.lock();
        try {
            List<ClientHandler> removed = new ArrayList<>();
            clients.removeIf(client -> {
                boolean dead = !client.isAlive();
                if (dead) {
                    removed.add(client);
                }
                return dead;
            });
            return removed;
        } finally {
            lock.unlock();
        }
    }

    public List<ClientHandler> removeAll() {
        lock.lock();
        try {
            List<ClientHandler> removed = new ArrayList<>(clients);
            clients.clear();
            return removed;
        } finally {
            lock.unlock();
        }
    }

    public void broadcast(PlayerLeftEvent event) {
        lock.lock();
        try {
            for (ClientHandler c : clients) {
                c.send(event);
            }
        } finally {
            lock.unlock();
        }
    }
}
