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
        player.placeAt(position);
        players.add(player);
    }

    public void move(Player player, Direction direction) {
        Position destination = player.position().adjacent(direction);
        if (!isOccupied(destination) && map.isWalkable(destination)) {
            player.placeAt(destination);
        }
        player.face(direction);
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
}
