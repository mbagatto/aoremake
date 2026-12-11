package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Movement;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class AvatarTest {
    private static final float STEP_SECONDS = Movement.STEP_DURATION.toMillis() / 1000f;

    private final Avatar avatar = new Avatar(new Pose(new Position(5, 5), Direction.DOWN));

    @Test
    void startsStandingOnItsTile() {
        // act&assert
        assertThat(avatar.position()).isEqualTo(new Point(5, 5));
        assertThat(avatar.stance().facing()).isEqualTo(Direction.DOWN);
    }

    @Test
    void movingToAnotherTileWalksThere() {
        // act
        avatar.moveTo(new Pose(new Position(6, 5), Direction.RIGHT));
        avatar.update(STEP_SECONDS / 2);

        // assert
        assertThat(avatar.stance().facing()).isEqualTo(Direction.RIGHT);
        assertThat(avatar.position().x()).isCloseTo(5.5f, within(0.001f));
    }

    @Test
    void turningOnTheSameTileDoesNotWalk() {
        // act
        avatar.moveTo(new Pose(new Position(5, 5), Direction.LEFT));

        // assert
        assertThat(avatar.stance().facing()).isEqualTo(Direction.LEFT);
        assertThat(avatar.position()).isEqualTo(new Point(5, 5));
    }

    @Test
    void consecutiveStepsContinueTheWalkCycle() {
        // arrange
        avatar.moveTo(new Pose(new Position(6, 5), Direction.RIGHT));
        avatar.update(ClientMovement.STEP_SECONDS);

        // act
        avatar.moveTo(new Pose(new Position(7, 5), Direction.RIGHT));

        // assert
        assertThat(avatar.stance().walkPhase()).isCloseTo(0.5f, within(0.001f));
    }
}
