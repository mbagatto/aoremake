package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MovementTest {
    private World world;
    private GameMap map;
    private Player player;

    @BeforeEach
    void setUp() {
        map = new GameMap(new MapSize(5, 5), new Position(3, 2));
        world = new World(map);
        player = new Player();
    }

    @Test
    void moveToAWalkableTileChangesPlayerPosition() {
        // arrange
        world.addPlayer(player, new Position(0, 0));

        // act
        boolean moved = world.move(player, Direction.RIGHT);

        // assert
        assertThat(player.position()).isEqualTo(new Position(1, 0));
        assertThat(moved).isTrue();
    }

    @Test
    void moveToABlockedTileDoesNotChangePlayerPosition() {
        // arrange
        Position start = new Position(0, 0);
        world.addPlayer(player, start);
        map.block(new Position(1, 0));

        // act
        boolean moved = world.move(player, Direction.RIGHT);

        // assert
        assertThat(player.position()).isEqualTo(start);
        assertThat(moved).isFalse();
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, UP",
        "0, 0, LEFT",
        "4, 4, RIGHT",
        "4, 4, DOWN"
    })
    void movingOutsideTheMapDoesNotChangePlayerPosition(int startX, int startY, Direction direction) {
        // arrange
        Position start = new Position(startX, startY);
        world.addPlayer(player, start);

        // act
        boolean moved = world.move(player, direction);

        // assert
        assertThat(player.position()).isEqualTo(start);
        assertThat(moved).isFalse();
    }

    @Test
    void movingOntoAnOccupiedTileDoesNotChangePosition() {
        // arrange
        Position start = new Position(0, 0);
        world.addPlayer(player, start);
        world.addPlayer(new Player(), new Position(1, 0));

        // act
        boolean moved = world.move(player, Direction.RIGHT);

        // assert
        assertThat(player.position()).isEqualTo(start);
        assertThat(moved).isFalse();
    }

    @Test
    void facingChangesWhenMovementSucceeds() {
        // arrange
        world.addPlayer(player, new Position(0, 0));

        // act
        boolean moved = world.move(player, Direction.RIGHT);

        // assert
        assertThat(player.facingDirection()).isEqualTo(Direction.RIGHT);
        assertThat(moved).isTrue();
    }

    @Test
    void facingChangesEvenWhenMovementIsBlocked() {
        // arrange
        world.addPlayer(player, new Position(0, 0));
        map.block(new Position(1, 0));

        // act
        boolean moved = world.move(player, Direction.RIGHT);

        // assert
        assertThat(player.facingDirection()).isEqualTo(Direction.RIGHT);
        assertThat(moved).isFalse();
    }

    @Test
    void movingAPlayerThatIsNotInTheWorldThrowsPlayerNotFoundException() {
        // act&assert
        assertThatThrownBy(() -> world.move(player, Direction.RIGHT))
            .isInstanceOf(PlayerNotFoundException.class);
    }
}
