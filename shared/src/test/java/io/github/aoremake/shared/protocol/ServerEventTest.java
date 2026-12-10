package io.github.aoremake.shared.protocol;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ServerEventTest {
    private final EventHandler handler = mock(EventHandler.class);

    @Test
    void welcomeEventDispatchesItselfToOnWelcome() {
        // arrange
        WelcomeEvent welcome = new WelcomeEvent(new PlayerId(1), new Pose(new Position(5, 5), Direction.DOWN));

        // act
        welcome.dispatchTo(handler);

        // assert
        verify(handler).onWelcome(welcome);
    }

    @Test
    void playerMovedEventDispatchesItselfToOnPlayerMoved() {
        // arrange
        PlayerMovedEvent moved = new PlayerMovedEvent(new PlayerId(1), new Pose(new Position(5, 5), Direction.RIGHT));

        // act
        moved.dispatchTo(handler);

        // assert
        verify(handler).onPlayerMoved(moved);
    }

    @Test
    void playerSpawnedEventDispatchesItselfToOnPlayerSpawned() {
        // arrange
        PlayerSpawnedEvent spawned = new PlayerSpawnedEvent(new PlayerId(1), new Pose(new Position(5, 5), Direction.DOWN));

        // act
        spawned.dispatchTo(handler);

        // assert
        verify(handler).onPlayerSpawned(spawned);
    }

    @Test
    void playerLeftEventDispatchesItselfToOnPlayerLeft() {
        // arrange
        PlayerLeftEvent left = new PlayerLeftEvent(new PlayerId(1));

        // act
        left.dispatchTo(handler);

        // assert
        verify(handler).onPlayerLeft(left);
    }
}
