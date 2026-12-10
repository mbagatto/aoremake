package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class StepTest {
    private static final float DURATION = 0.2f;
    private final Step step = new Step(new Position(5, 5), new Position(6, 5), DURATION);

    @Test
    void startsAtTheOrigin() {
        // act&assert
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
        assertThat(step.isFinished()).isFalse();
    }

    @Test
    void arrivesAtTheDestinationWhenTheDurationEnds() {
        // act
        step.update(DURATION);

        // assert
        assertThat(step.position()).isEqualTo(new Point(6, 5));
        assertThat(step.isFinished()).isTrue();
    }

    @Test
    void doesNotOvershootTheDestination() {
        // act
        step.update(DURATION * 5);

        // assert
        assertThat(step.position()).isEqualTo(new Point(6, 5));
    }
}
