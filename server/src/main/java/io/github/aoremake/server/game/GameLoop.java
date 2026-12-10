package io.github.aoremake.server.game;

import io.github.aoremake.server.net.ClientHandler;
import io.github.aoremake.server.net.ClientsMonitor;
import io.github.aoremake.server.world.GameException;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.protocol.*;

import java.time.Duration;
import java.util.*;

/*
 * Hilo del juego: loop a ritmo constante detecta conexiones, procesa los mensajes
 * de cada cliente y desconexiones, y reparte los eventos que produce Game.
 */
public class GameLoop extends ConstantRateLoop implements CommandHandler {
    private static final Duration TICK_PERIOD = Duration.ofMillis(50); // 20 ticks por segundo

    private final ClientsMonitor clients;
    private final Game game;
    private final Set<PlayerId> knownPlayers = new HashSet<>();

    public GameLoop(ClientsMonitor clients, Game game) {
        super(TICK_PERIOD);
        this.clients = clients;
        this.game = game;
    }

    @Override
    protected void tick() {
        game.tick(TICK_PERIOD).forEach(clients::broadcast);
        List<ClientHandler> snapshot = clients.snapshot();
        acceptNewPlayers(snapshot);
        processMessages(snapshot);
        removeGonePlayers(snapshot);
    }

    @Override
    public void onMove(PlayerId id, MoveCommand move) {
        game.move(id, move.direction()).ifPresent(clients::broadcast);
    }

    private void acceptNewPlayers(List<ClientHandler> snapshot) {
        for (ClientHandler client : snapshot) {
            PlayerId id = client.playerId();
            if (!client.isAlive() || knownPlayers.contains(id)) {
                continue;
            }
            try {
                welcome(client, id);
                knownPlayers.add(id);
            } catch (GameException e) {
                System.err.println("No se pudo conectar al jugador " + id + ": " + e.getMessage());
                client.stop();
            }
        }
    }

    private void welcome(ClientHandler client, PlayerId id) {
        WelcomeEvent welcome = game.connect(id);
        client.send(welcome);
        for (PlayerSpawnedEvent visible : game.playersVisibleTo(id)) {
            client.send(visible);
        }
        clients.broadcastExcept(id, new PlayerSpawnedEvent(id, welcome.pose()));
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
