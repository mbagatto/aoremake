package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.PlayerLeftEvent;
import io.github.aoremake.shared.protocol.PlayerMovedEvent;
import io.github.aoremake.shared.protocol.PlayerSpawnedEvent;
import io.github.aoremake.shared.protocol.WelcomeEvent;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.entry;

class ClientWorldTest {
    private final ClientWorld world = new ClientWorld();

    @Test
    void hasNoPoseBeforeBeingWelcomed() {
        assertThat(world.myPose()).isEmpty();
    }

    @Test
    void afterTheWelcomeItKnowsWhoIAmAndWhereIAm() {
        // arrange
        Pose spawn = new Pose(new Position(5, 5), Direction.DOWN);

        // act
        world.onWelcome(new WelcomeEvent(new PlayerId(1), spawn));

        // assert
        assertThat(world.myPose()).contains(spawn);
    }

    @Test
    void onPlayerMovedUpdatesThePosition() {
        // arrange
        PlayerId me = new PlayerId(1);
        Pose spawn = new Pose(new Position(5, 5), Direction.DOWN);
        Pose moved = new Pose(spawn.position().adjacent(Direction.RIGHT), Direction.RIGHT);
        world.onWelcome(new WelcomeEvent(me, spawn));

        // act
        world.onPlayerMoved(new PlayerMovedEvent(me, moved));

        // assert
        assertThat(world.players()).containsEntry(me, moved);
    }

    @Test
    void onPlayerSpawnedAddsAnotherPlayer() {
        // arrange
        PlayerId other = new PlayerId(2);
        Pose pose = new Pose(new Position(3, 4), Direction.LEFT);

        // act
        world.onPlayerSpawned(new PlayerSpawnedEvent(other, pose));

        // assert
        assertThat(world.players()).containsEntry(other, pose);
    }

    @Test
    void onPlayerMovedIgnoresAnUnknownPlayer() {
        // arrange
        PlayerId unknown = new PlayerId(9);

        // act
        world.onPlayerMoved(new PlayerMovedEvent(unknown, new Pose(new Position(1, 1), Direction.UP)));

        // assert
        assertThat(world.players()).isEmpty();
    }

    @Test
    void onPlayerLeftRemovesThePlayer() {
        // arrange
        PlayerId other = new PlayerId(2);
        world.onPlayerSpawned(new PlayerSpawnedEvent(other, new Pose(new Position(3, 4), Direction.DOWN)));

        // act
        world.onPlayerLeft(new PlayerLeftEvent(other));

        // assert
        assertThat(world.players()).doesNotContainKey(other);
    }

    @Test
    void playersReturnsEveryPlayerWithItsPose() {
        // arrange
        PlayerId me = new PlayerId(1);
        PlayerId other = new PlayerId(2);
        Pose myPose = new Pose(new Position(5, 5), Direction.DOWN);
        Pose otherPose = new Pose(new Position(6, 5), Direction.LEFT);
        world.onWelcome(new WelcomeEvent(me, myPose));
        world.onPlayerSpawned(new PlayerSpawnedEvent(other, otherPose));

        // act
        Map<PlayerId, Pose> players = world.players();

        // assert
        assertThat(players).containsOnly(entry(me, myPose), entry(other, otherPose));
    }

    @Test
    void playersIsACopyThatDoesNotChangeLater() {
        // arrange
        PlayerId other = new PlayerId(2);
        Map<PlayerId, Pose> before = world.players();

        // act
        world.onPlayerSpawned(new PlayerSpawnedEvent(other, new Pose(new Position(3, 4), Direction.DOWN)));

        // assert
        assertThat(before).isEmpty();
    }
}
