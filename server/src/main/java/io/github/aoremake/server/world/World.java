package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;

import java.util.ArrayList;
import java.util.List;

public class World {
    private final GameMap map;
    private final List<Player> players = new ArrayList<>();

    public World(GameMap map) {
        this.map = map;
    }

    public void addPlayer(Player player, Position position) {
        if (players.contains(player)) {
            throw new PlayerAlreadyInWorldException("El jugador ya está conectado");
        }
        if (!isFree(position)) {
            throw new InvalidPositionException("Posición ocupada o bloqueada: " + position);
        }
        player.placeAt(position);
        players.add(player);
    }

    public void move(Player player, Direction direction) {
        if (!players.contains(player)) {
            throw new PlayerNotFoundException("El jugador no se encuentra en el mundo");
        }

        player.face(direction);
        Position destination = player.position().adjacent(direction);
        if (isFree(destination)) {
            player.placeAt(destination);
        }
    }

    // private methods
    private boolean isOccupied(Position position) {
        for (Player player : players) {
            if (position.equals(player.position())) {
                return true;
            }
        }
        return false;
    }

    private boolean isFree(Position position) {
        return !isOccupied(position) && map.isWalkable(position);
    }
}
