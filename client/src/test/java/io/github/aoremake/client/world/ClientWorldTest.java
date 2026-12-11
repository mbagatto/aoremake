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
import static org.assertj.core.api.Assertions.within;

class ClientWorldTest {
    private final ClientWorld world = new ClientWorld();

    @Test
    void hasNoAvatarBeforeBeingWelcomed() {
        assertThat(world.myAvatar()).isEmpty();
    }

    @Test
    void afterTheWelcomeIStandOnMySpawn() {
        // act
        world.onWelcome(new WelcomeEvent(new PlayerId(1), new Pose(new Position(5, 5), Direction.DOWN)));

        // assert
        assertThat(world.myAvatar()).hasValueSatisfying(me -> {
            assertThat(me.position()).isEqualTo(new Point(5, 5));
            assertThat(me.stance().facing()).isEqualTo(Direction.DOWN);
        });
    }

    @Test
    void onPlayerSpawnedAddsAnotherPlayer() {
        // arrange
        PlayerId other = new PlayerId(2);

        // act
        world.onPlayerSpawned(new PlayerSpawnedEvent(other, new Pose(new Position(3, 4), Direction.LEFT)));

        // assert
        assertStandsOn(other, new Point(3, 4), Direction.LEFT);
    }

    @Test
    void onPlayerMovedWalksTheAvatarToItsNewTile() {
        // arrange
        PlayerId me = new PlayerId(1);
        world.onWelcome(new WelcomeEvent(me, new Pose(new Position(5, 5), Direction.DOWN)));
        world.onPlayerMoved(new PlayerMovedEvent(me, new Pose(new Position(6, 5), Direction.RIGHT)));

        // act
        world.update(ClientMovement.STEP_SECONDS / 2);

        // assert
        assertThat(world.players().get(me).position().x()).isCloseTo(5.5f, within(0.001f));
    }

    @Test
    void onPlayerMovedWalksTheRightAvatar() {
        // arrange
        PlayerId me = new PlayerId(1);
        PlayerId other = new PlayerId(2);
        world.onWelcome(new WelcomeEvent(me, new Pose(new Position(5, 5), Direction.DOWN)));
        world.onPlayerSpawned(new PlayerSpawnedEvent(other, new Pose(new Position(8, 8), Direction.DOWN)));

        // act
        world.onPlayerMoved(new PlayerMovedEvent(other, new Pose(new Position(9, 8), Direction.RIGHT)));
        world.update(ClientMovement.STEP_SECONDS);

        // assert
        assertStandsOn(other, new Point(9, 8), Direction.RIGHT);
        assertStandsOn(me, new Point(5, 5), Direction.DOWN);
    }

    @Test
    void onPlayerMovedIgnoresAnUnknownPlayer() {
        // act
        world.onPlayerMoved(new PlayerMovedEvent(new PlayerId(9), new Pose(new Position(1, 1), Direction.UP)));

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
    void playersReturnsEveryPlayer() {
        // arrange
        PlayerId me = new PlayerId(1);
        PlayerId other = new PlayerId(2);
        world.onWelcome(new WelcomeEvent(me, new Pose(new Position(5, 5), Direction.DOWN)));
        world.onPlayerSpawned(new PlayerSpawnedEvent(other, new Pose(new Position(6, 5), Direction.LEFT)));

        // act & assert
        assertThat(world.players()).containsOnlyKeys(me, other);
    }

    @Test
    void playersIsACopyThatDoesNotChangeLater() {
        // arrange
        Map<PlayerId, AvatarView> before = world.players();

        // act
        world.onPlayerSpawned(new PlayerSpawnedEvent(new PlayerId(2), new Pose(new Position(3, 4), Direction.DOWN)));

        // assert
        assertThat(before).isEmpty();
    }

    private void assertStandsOn(PlayerId id, Point tile, Direction facing) {
        AvatarView avatar = world.players().get(id);
        assertThat(avatar.position()).isEqualTo(tile);
        assertThat(avatar.stance().facing()).isEqualTo(facing);
    }
}
