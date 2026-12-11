package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class StepTest {
    private static final float DURATION = 0.2f;
    private static final float START_OF_CYCLE = 0f;

    private final Step step = new Step(new Position(5, 5), new Position(6, 5), DURATION, START_OF_CYCLE);

    @Test
    void startsAtTheOrigin() {
        assertThat(step.position()).isEqualTo(new Point(5, 5));
    }

    @Test
    void isHalfwayAfterHalfTheDuration() {
        // act
        step.update(DURATION / 2);

        // assert
        Point position = step.position();
        assertThat(position.x()).isCloseTo(5.5f, within(0.001f));
        assertThat(position.y()).isCloseTo(5f, within(0.001f));
    }

    @Test
    void arrivesAtTheDestinationWhenTheDurationEnds() {
        // act
        step.update(DURATION);

        // assert
        assertThat(step.position()).isEqualTo(new Point(6, 5));
    }

    @Test
    void doesNotOvershootTheDestination() {
        // act
        step.update(DURATION * 5);

        // assert
        assertThat(step.position()).isEqualTo(new Point(6, 5));
    }

    @Test
    void keepsWalkingWhileTheStepIsNotOver() {
        assertThat(step.update(DURATION / 2)).isSameAs(step);
    }

    @Test
    void becomesIdleOnTheDestinationWhenTheStepIsOver() {
        // act
        Motion next = step.update(DURATION);

        // assert
        assertThat(next.position()).isEqualTo(new Point(6, 5));
        assertThat(next.walkPhase()).isZero();
    }

    @Test
    void aStepCoversHalfAWalkCycle() {
        // act
        step.update(DURATION / 2);

        // assert
        assertThat(step.walkPhase()).isCloseTo(0.25f, within(0.001f));
    }

    @Test
    void theWalkCycleStartsWhereItWasToldTo() {
        // arrange
        Step second = new Step(new Position(5, 5), new Position(6, 5), DURATION, 0.5f);

        // act
        second.update(DURATION / 2);

        // assert
        assertThat(second.walkPhase()).isCloseTo(0.75f, within(0.001f));
    }
}
