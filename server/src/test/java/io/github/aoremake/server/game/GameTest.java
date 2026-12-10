package io.github.aoremake.server.game;

import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.MapSize;
import io.github.aoremake.server.world.PlayerNotFoundException;
import io.github.aoremake.server.world.World;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.PlayerLeftEvent;
import io.github.aoremake.shared.protocol.PlayerMovedEvent;
import io.github.aoremake.shared.protocol.PlayerSpawnedEvent;
import io.github.aoremake.shared.protocol.WelcomeEvent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameTest {
    private static final Position SPAWN = new Position(5, 5);
    private final Game game = new Game(new World(new GameMap(new MapSize(10, 10), SPAWN)));

    @Test
    void connectReturnsWelcomeWithTheIdAndTheSpawnPosition() {
        // act
        WelcomeEvent welcome = game.connect(new PlayerId(1));

        // assert
        assertThat(welcome).isEqualTo(new WelcomeEvent(new PlayerId(1), new Pose(SPAWN, Direction.DOWN)));
    }

    @Test
    void playersVisibleToReturnsEveryOtherPlayerWithItsPosition() {
        // arrange
        game.connect(new PlayerId(1));
        game.connect(new PlayerId(2));

        // act
        List<PlayerSpawnedEvent> others = game.playersVisibleTo(new PlayerId(2));

        // assert
        assertThat(others).containsExactly(new PlayerSpawnedEvent(new PlayerId(1), new Pose(SPAWN, Direction.DOWN)));
    }

    @Test
    void moveReturnsThePlayerMovedEventWithTheNewPositionAndDirection() {
        // arrange
        game.connect(new PlayerId(1));

        // act
        Optional<PlayerMovedEvent> moved = game.move(new PlayerId(1), Direction.RIGHT);

        // assert
        assertThat(moved).contains(new PlayerMovedEvent(new PlayerId(1), new Pose(SPAWN.adjacent(Direction.RIGHT), Direction.RIGHT)));
    }

    @Test
    void moveDoesNotChangeThePositionButChangeTheDirectionWhenTheDestinationIsBlocked() {
        // arrange
        GameMap map = new GameMap(new MapSize(10, 10), SPAWN);
        map.block(SPAWN.adjacent(Direction.RIGHT));
        Game game = new Game(new World(map));
        game.connect(new PlayerId(1));

        // act
        Optional<PlayerMovedEvent> moved = game.move(new PlayerId(1), Direction.RIGHT);

        // assert
        assertThat(moved).contains(new PlayerMovedEvent(new PlayerId(1), new Pose(SPAWN, Direction.RIGHT)));
    }

    @Test
    void moveThrowsPlayerNotFoundExceptionWhenThePlayerIsNotInTheGame() {
        // act&assert
        assertThatThrownBy(() -> game.move(new PlayerId(1), Direction.RIGHT))
            .isInstanceOf(PlayerNotFoundException.class);
    }

    @Test
    void disconnectReturnsPlayerLeftEventAndFreesTheTile() {
        // arrange
        game.connect(new PlayerId(1));

        // act
        PlayerLeftEvent left = game.disconnect(new PlayerId(1));

        // assert
        assertThat(left).isEqualTo(new PlayerLeftEvent(new PlayerId(1)));
        assertThat(game.playersVisibleTo(new PlayerId(2))).isEmpty();
    }

    @Test
    void aPlayerCannotStepAgainUntilTheCurrentStepFinishes() {
        // arrange
        PlayerId playerId = new PlayerId(1);
        game.connect(playerId);
        game.move(playerId, Direction.RIGHT);

        // act
        Optional<PlayerMovedEvent> secondStep = game.move(playerId, Direction.RIGHT);

        // assert
        assertThat(secondStep).isEmpty();
    }

    @Test
    void aPlayerCannotStepAgainBeforeTheStepFinishes() {
        // arrange
        PlayerId playerId = new PlayerId(1);
        game.connect(playerId);
        game.move(playerId, Direction.RIGHT);
        tick(3);

        // act
        Optional<PlayerMovedEvent> nextStep = game.move(playerId, Direction.RIGHT);

        // assert
        assertThat(nextStep).isEmpty();
    }

    @Test
    void aPlayerCanStepAgainOnceTheStepFinishes() {
        // arrange
        PlayerId playerId = new PlayerId(1);
        game.connect(playerId);
        game.move(playerId, Direction.RIGHT);
        tick(4);

        // act
        Optional<PlayerMovedEvent> nextStep = game.move(playerId, Direction.RIGHT);

        // assert
        assertThat(nextStep).isPresent();
    }

    private void tick(int times) {
        for (int i = 0; i < times; i++) {
            game.tick();
        }
    }
}
