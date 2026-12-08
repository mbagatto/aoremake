package io.github.aoremake.server.game;

import io.github.aoremake.server.net.ClientHandler;
import io.github.aoremake.server.net.ClientsMonitor;
import io.github.aoremake.shared.concurrent.Worker;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.protocol.*;

import java.util.*;

/*
 * Hilo del juego: loop a ritmo constante detecta conexiones, procesa los mensajes
 * de cada cliente y desconexiones, y reparte los eventos que produce Game.
 */
public class GameLoop extends Worker implements CommandHandler {
    private final ClientsMonitor clients;
    private final Game game;
    private final Set<PlayerId> knownPlayers = new HashSet<>();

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

    @Override
    public void onMove(PlayerId id, MoveCommand move) {
        clients.broadcast(game.move(id, move.direction()));
    }

    void tick() {
        List<ClientHandler> snapshot = clients.snapshot();
        acceptNewPlayers(snapshot);
        processMessages(snapshot);
        removeGonePlayers(snapshot);
    }

    private void acceptNewPlayers(List<ClientHandler> snapshot) {
        for (ClientHandler client : snapshot) {
            PlayerId id = client.playerId();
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

    private void processMessages(List<ClientHandler> snapshot) {
        for (ClientHandler client : snapshot) {
            PlayerId id = client.playerId();
            if (knownPlayers.contains(id)) {
                Optional<ClientCommand> command = client.tryReceive();
                while (command.isPresent()) {
                    command.get().dispatchTo(this, id);
                    command = client.tryReceive();
                }
            }
        }
    }

    private void removeGonePlayers(List<ClientHandler> snapshot) {
        Set<PlayerId> stillAlive = new HashSet<>();
        for (ClientHandler client : snapshot) {
            if (client.isAlive()) {
                stillAlive.add(client.playerId());
            }
        }

        List<PlayerId> gone = new ArrayList<>();
        for (PlayerId id : knownPlayers) {
            if (!stillAlive.contains(id)) {
                gone.add(id);
            }
        }

        for (PlayerId id : gone) {
            knownPlayers.remove(id);
            clients.broadcast(game.disconnect(id));
        }
    }
}
