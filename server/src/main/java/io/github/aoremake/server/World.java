package io.github.aoremake.server;

import java.util.ArrayList;
import java.util.List;

public class World {
    private final GameMap map;
    private final List<Player> players = new ArrayList<>();

    public World(GameMap map) {
        this.map = map;
    }

    public void addPlayer(Player player, Position position) {
        if (!isFree(position)) {
            throw new InvalidPositionException("posición ocupada o bloqueada");
        }
        player.placeAt(position);
        players.add(player);
    }

    public void move(Player player, Direction direction) {
        if (!players.contains(player)) {
            throw new PlayerNotFoundException("el jugador no se encuentra en el mundo");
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
