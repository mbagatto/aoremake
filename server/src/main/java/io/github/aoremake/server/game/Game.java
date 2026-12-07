package io.github.aoremake.server.game;

import io.github.aoremake.server.world.Player;
import io.github.aoremake.server.world.PlayerNotFoundException;
import io.github.aoremake.server.world.World;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.PlayerLeftEvent;
import io.github.aoremake.shared.protocol.PlayerMovedEvent;
import io.github.aoremake.shared.protocol.PlayerSpawnedEvent;
import io.github.aoremake.shared.protocol.WelcomeEvent;

import java.util.*;

public class Game {
    private final World world;
    private final Map<Integer, Player> players = new LinkedHashMap<>();

    public Game(World world) {
        this.world = world;
    }

    public WelcomeEvent connect(int playerId) {
        Player player = new Player();
        Position position = world.spawn(player);
        players.put(playerId, player);
        return new WelcomeEvent(playerId, position);
    }

    public List<PlayerSpawnedEvent> playersVisibleTo(int playerId) {
        List<PlayerSpawnedEvent> visible = new ArrayList<>();
        for (Map.Entry<Integer, Player> entry : players.entrySet()) {
            int otherId = entry.getKey();
            if (otherId != playerId) {
                visible.add(new PlayerSpawnedEvent(otherId, entry.getValue().position()));
            }
        }
        return visible;
    }

    public PlayerMovedEvent move(int playerId, Direction direction) {
        Player player = players.get(playerId);
        if (player == null) {
            throw new PlayerNotFoundException("No hay jugador con id: " + playerId);
        }
        world.move(player, direction);
        return new PlayerMovedEvent(playerId, player.position(), player.facingDirection());
    }

    public PlayerLeftEvent disconnect(int playerId) {
        Player player = players.remove(playerId);
        if (player == null) {
            throw new PlayerNotFoundException("No hay jugador con id: " + playerId);
        }
        world.removePlayer(player);
        return new PlayerLeftEvent(playerId);
    }
}
