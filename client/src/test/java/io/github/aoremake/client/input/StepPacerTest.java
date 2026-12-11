package io.github.aoremake.client.input;

import io.github.aoremake.client.world.ClientMovement;
import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StepPacerTest {
    private final StepPacer pacer = new StepPacer();

    @Test
    void canStartTheFirstStepRightAway() {
        // act&assert
        assertThat(pacer.tryStart(Direction.RIGHT)).isTrue();
    }

    @Test
    void canStartAgainOnceAStepHasPassed() {
        // arrange
        pacer.tryStart(Direction.UP);
        pacer.update(ClientMovement.STEP_SECONDS);

        // act & assert
        assertThat(pacer.tryStart(Direction.UP)).isTrue();
    }

    @Test
    void changingDirectionStartsRightAway() {
        // arrange
        pacer.tryStart(Direction.UP);

        // act & assert
        assertThat(pacer.tryStart(Direction.RIGHT)).isTrue();
    }

    @Test
    void theSameDirectionWaitsForTheStep() {
        // arrange
        pacer.tryStart(Direction.UP);

        // act & assert
        assertThat(pacer.tryStart(Direction.UP)).isFalse();
    }
}
