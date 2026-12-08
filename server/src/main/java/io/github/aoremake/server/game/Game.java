package io.github.aoremake.server.game;

import io.github.aoremake.server.world.Player;
import io.github.aoremake.server.world.PlayerNotFoundException;
import io.github.aoremake.server.world.World;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.PlayerLeftEvent;
import io.github.aoremake.shared.protocol.PlayerMovedEvent;
import io.github.aoremake.shared.protocol.PlayerSpawnedEvent;
import io.github.aoremake.shared.protocol.WelcomeEvent;

import java.util.*;

public class Game {
    private final World world;
    private final Map<PlayerId, Player> players = new LinkedHashMap<>();

    public Game(World world) {
        this.world = world;
    }

    public WelcomeEvent connect(PlayerId id) {
        Player player = new Player();
        Position position = world.spawn(player);
        players.put(id, player);
        return new WelcomeEvent(id, position);
    }

    public List<PlayerSpawnedEvent> playersVisibleTo(PlayerId id) {
        List<PlayerSpawnedEvent> visible = new ArrayList<>();
        for (Map.Entry<PlayerId, Player> entry : players.entrySet()) {
            PlayerId otherId = entry.getKey();
            if (!otherId.equals(id)) {
                visible.add(new PlayerSpawnedEvent(otherId, entry.getValue().position()));
            }
        }
        return visible;
    }

    public PlayerMovedEvent move(PlayerId id, Direction direction) {
        Player player = players.get(id);
        if (player == null) {
            throw new PlayerNotFoundException("No hay jugador con id: " + id.id());
        }
        world.move(player, direction);
        return new PlayerMovedEvent(id, player.position(), player.facingDirection());
    }

    public PlayerLeftEvent disconnect(PlayerId id) {
        Player player = players.remove(id);
        if (player == null) {
            throw new PlayerNotFoundException("No hay jugador con id: " + id.id());
        }
        world.removePlayer(player);
        return new PlayerLeftEvent(id);
    }
}
