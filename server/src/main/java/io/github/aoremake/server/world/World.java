package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;

import java.util.ArrayList;
import java.util.List;

/*
 * Reglas del mundo: qué tiles se pueden ocupar, dónde aparece cada jugador
 * y cómo se mueve.
 */
public class World {
    private final GameMap map;
    private final Position initialSpawn;
    private final List<Player> players = new ArrayList<>();

    public World(GameMap map, Position initialSpawn) {
        this.map = map;
        this.initialSpawn = initialSpawn;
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

    public boolean move(Player player, Direction direction) {
        if (!players.contains(player)) {
            throw new PlayerNotFoundException("El jugador no se encuentra en el mundo");
        }

        player.face(direction);
        Position destination = player.position().adjacent(direction);
        if (isFree(destination)) {
            player.placeAt(destination);
            return true;
        }
        return false;
    }

    public Position spawn(Player player) {
        Position position = initialSpawn;
        while (map.contains(position)) {
            if (isFree(position)) {
                addPlayer(player, position);
                return position;
            }
            position = position.adjacent(Direction.RIGHT);
        }
        throw new InvalidPositionException("No hay lugar libre a la derecha de " + initialSpawn);
    }

    public void removePlayer(Player player) {
        if (!players.remove(player)) {
            throw new PlayerNotFoundException("El jugador no se encuentra en el mundo");
        }
    }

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
