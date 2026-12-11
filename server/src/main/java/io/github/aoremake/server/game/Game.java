package io.github.aoremake.server.game;

import io.github.aoremake.server.world.Player;
import io.github.aoremake.server.world.PlayerNotFoundException;
import io.github.aoremake.server.world.World;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.protocol.PlayerLeftEvent;
import io.github.aoremake.shared.protocol.PlayerMovedEvent;
import io.github.aoremake.shared.protocol.PlayerSpawnedEvent;
import io.github.aoremake.shared.protocol.WelcomeEvent;

import java.time.Duration;
import java.util.*;

/*
 * Lógica del juego sin hilos ni red: traduce conexiones, comandos y
 * desconexiones en cambios del mundo y en los eventos que los describen.
 */
public class Game {
    private final World world;
    private final Map<PlayerId, Player> players = new LinkedHashMap<>();

    public Game(World world) {
        this.world = world;
    }

    public WelcomeEvent connect(PlayerId id) {
        Player player = new Player();
        world.spawn(player);
        players.put(id, player);
        return new WelcomeEvent(id, player.pose());
    }

    public List<PlayerSpawnedEvent> playersVisibleTo(PlayerId id) {
        List<PlayerSpawnedEvent> visible = new ArrayList<>();
        for (Map.Entry<PlayerId, Player> entry : players.entrySet()) {
            PlayerId otherId = entry.getKey();
            if (!otherId.equals(id)) {
                visible.add(new PlayerSpawnedEvent(otherId, entry.getValue().pose()));
            }
        }
        return visible;
    }

    public Optional<PlayerMovedEvent> move(PlayerId id, Direction direction) {
        Player player = playerWith(id);
        Pose before = player.pose();
        player.tryStep(direction, world);
        return movedSince(id, player, before);
    }

    public PlayerLeftEvent disconnect(PlayerId id) {
        Player player = playerWith(id);
        players.remove(id);
        world.removePlayer(player);
        return new PlayerLeftEvent(id);
    }

    public List<PlayerMovedEvent> tick(Duration elapsed) {
        List<PlayerMovedEvent> moved = new ArrayList<>();
        players.forEach((id, player) -> {
            Pose before = player.pose();
            player.tick(world, elapsed);
            movedSince(id, player, before).ifPresent(moved::add);
        });
        return moved;
    }

    private Player playerWith(PlayerId id) {
        Player player = players.get(id);
        if (player == null) {
            throw new PlayerNotFoundException("No hay jugador con id: " + id);
        }
        return player;
    }

    private Optional<PlayerMovedEvent> movedSince(PlayerId id, Player player, Pose before) {
        return player.pose().equals(before)
            ? Optional.empty()
            : Optional.of(new PlayerMovedEvent(id, player.pose()));
    }
}
