package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.PlayerMovedEvent;
import io.github.aoremake.shared.protocol.WelcomeEvent;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ClientWorldTest {
    private final ClientWorld world = new ClientWorld();

    @Test
    void afterTheWelcomeItKnowsWhoIAmAndWhereIAm() {
        // arrange
        PlayerId me = new PlayerId(1);
        Position spawn = new Position(5, 5);

        // act
        world.onWelcome(new WelcomeEvent(me, new Pose(spawn, Direction.DOWN)));

        // assert
        assertThat(world.myId()).isEqualTo(me);
        assertThat(world.positionOf(me)).isEqualTo(spawn);
    }

    @Test
    void onPlayerMovedUpdatesThePosition() {
        // arrange
        PlayerId me = new PlayerId(1);
        Pose spawn = new Pose(new Position(5, 5), Direction.DOWN);
        world.onWelcome(new WelcomeEvent(me, spawn));

        // act
        world.onPlayerMoved(new PlayerMovedEvent(me, new Pose(spawn.position().adjacent(Direction.RIGHT), Direction.RIGHT)));

        // assert
        assertThat(world.positionOf(me)).isEqualTo(spawn.position().adjacent(Direction.RIGHT));
    }
}
