package io.github.aoremake.server;

import io.github.aoremake.server.world.*;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AddPlayerTest {
    private World world;
    private GameMap map;
    private Player player;

    @BeforeEach
    void setUp() {
        map = new GameMap(5, 5);
        world = new World(map);
        player = new Player();
    }

    @Test
    void addingAPlayerOnABlockedTileThrowsInvalidPositionException() {
        // arrange
        Position blockedTile = new Position(3, 3);
        map.block(blockedTile);

        // act&assert
        assertThatThrownBy(() -> world.addPlayer(player, blockedTile))
            .isInstanceOf(InvalidPositionException.class);
    }

    @Test
    void addingAPlayerOnAnOccupiedTileThrowsInvalidPositionException() {
        // arrange
        Position occupiedTile = new Position(3, 3);
        world.addPlayer(new Player(), occupiedTile);

        // act&assert
        assertThatThrownBy(() -> world.addPlayer(player, occupiedTile))
            .isInstanceOf(InvalidPositionException.class);
    }

    @Test
    void addingTheSamePlayerTwiceThrowsPlayerAlreadyInWorldException() {
        // arrange
        world.addPlayer(player, new Position(0, 0));

        // act&assert
        assertThatThrownBy(() -> world.addPlayer(player, new Position(0, 0)))
            .isInstanceOf(PlayerAlreadyInWorldException.class);
    }
}
