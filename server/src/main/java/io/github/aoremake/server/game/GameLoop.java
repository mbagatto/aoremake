package io.github.aoremake.server.game;

import io.github.aoremake.server.net.ClientHandler;
import io.github.aoremake.server.net.ClientsMonitor;
import io.github.aoremake.shared.concurrent.Worker;
import io.github.aoremake.shared.protocol.Message;
import io.github.aoremake.shared.protocol.PlayerSpawnedEvent;
import io.github.aoremake.shared.protocol.WelcomeEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/*
 * Hilo del juego: loop a ritmo constante detecta conexiones, procesa los mensajes
 * de cada cliente y desconexiones, y reparte los eventos que produce Game.
 */
public class GameLoop extends Worker {
    private final ClientsMonitor clients;
    private final Game game;
    private final Set<Integer> knownPlayers = new HashSet<>();

    public GameLoop(ClientsMonitor clients, Game game) {
        this.clients = clients;
        this.game = game;
    }

    @Override
    protected void run() {
        while (shouldKeepRunning()) {
            tick();
            // sleep();
        }
    }

    void tick() {
        List<ClientHandler> snapshot = clients.snapshot();
        acceptNewPlayers(snapshot);
        // processMessages(snapshot);
    }

    private void acceptNewPlayers(List<ClientHandler> snapshot) {
        for (ClientHandler client : snapshot) {
            int id = client.playerId();
            if (client.isAlive() && !knownPlayers.contains(id)) {
                WelcomeEvent welcome = game.connect(id);
                client.send(welcome);
                for (PlayerSpawnedEvent visible : game.playersVisibleTo(id)) {
                    client.send(visible);
                }
                clients.broadcastExcept(id, new PlayerSpawnedEvent(id, welcome.position()));
                knownPlayers.add(id);
            }
        }
    }

//    private void processMessages(List<ClientHandler> snapshot) {
//        for (ClientHandler client : snapshot) {
//            int id = client.playerId();
//            if (knownPlayers.contains(id)) {
//                Optional<Message> message = client.tryReceive();
//                while (message.isPresent()) {
//                    handle(id, message.get());
//                }
//            }
//        }
//    }
}
