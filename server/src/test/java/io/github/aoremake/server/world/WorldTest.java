package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorldTest {
    private static final Position SPAWN = new Position(5, 5);
    private final World world = new World(new GameMap(new MapSize(10, 10), SPAWN));

    @Test
    void spawnPlacesThePlayerAtTheSpawnWhenItIsFree() {
        // arrange
        Player player = new Player();

        // act
        Position position = world.spawn(player);

        // assert
        assertThat(position).isEqualTo(SPAWN);
        assertThat(player.position()).isEqualTo(SPAWN);
    }

    @Test
    void spawnPlacesThePlayerToTheRightWhenTheSpawnIsTaken() {
        // arrange
        world.spawn(new Player());

        // act
        Position position = world.spawn(new Player());

        // assert
        assertThat(position).isEqualTo(SPAWN.adjacent(Direction.RIGHT));
    }

    @Test
    @Timeout(1)
    void spawnThrowsWhenThereIsNoFreeTileToTheRight() {
        // arrange
        Position spawn = new Position(4, 4);
        World smallWorld = new World(new GameMap(new MapSize(5, 5), spawn));
        smallWorld.spawn(new Player());

        // act&assert
        assertThatThrownBy(() -> smallWorld.spawn(new Player())).isInstanceOf(InvalidPositionException.class);
    }

    @Test
    void removePlayerFreesItsTile() {
        // arrange
        Player player = new Player();
        world.spawn(player);

        // act
        world.removePlayer(player);

        // assert
        assertThat(world.spawn(new Player())).isEqualTo(SPAWN);
    }

    @Test
    void removingAPlayerThatIsNotInTheWorldThrows() {
        // arrange
        Player player = new Player();

        // act&assert
        assertThatThrownBy(() -> world.removePlayer(player))
            .isInstanceOf(PlayerNotFoundException.class);
    }
}
