package io.github.aoremake.client.input;

import io.github.aoremake.client.world.ClientMovement;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StepPacerTest {
    private final StepPacer pacer = new StepPacer();

    @Test
    void canStartTheFirstStepRightAway() {
        // act&assert
        assertThat(pacer.tryStart()).isTrue();
    }

    @Test
    void cannotStartAnotherStepRightAfter() {
        // arrange
        pacer.tryStart();

        // act & assert
        assertThat(pacer.tryStart()).isFalse();
    }

    @Test
    void canStartAgainOnceAStepHasPassed() {
        // arrange
        pacer.tryStart();
        pacer.update(ClientMovement.STEP_SECONDS);

        // act & assert
    }
}
