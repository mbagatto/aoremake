package io.github.aoremake.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SpawnTest {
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
}
