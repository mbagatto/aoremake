package io.github.aoremake.client.input;

import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HeldDirectionsTest {
    private final HeldDirections held = new HeldDirections();

    @Test
    void holdsNothingAtTheStart() {
        // act&assert
        assertThat(held.current()).isEmpty();
    }

    @Test
    void theLastPressedWins() {
        // act
        held.press(Direction.UP);
        held.press(Direction.RIGHT);

        // assert
        assertThat(held.current()).contains(Direction.RIGHT);
    }

    @Test
    void releasingTheLastGoesBackToThePreviousOne() {
        // act
        held.press(Direction.UP);
        held.press(Direction.RIGHT);
        held.release(Direction.RIGHT);

        // assert
        assertThat(held.current()).contains(Direction.UP);
    }

    @Test
    void releasingEverythingHoldsNothing() {
        // act
        held.press(Direction.UP);
        held.release(Direction.UP);

        // assert
        assertThat(held.current()).isEmpty();
    }
}
