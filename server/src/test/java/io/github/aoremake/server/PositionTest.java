package io.github.aoremake.server;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class PositionTest {
    private static final Position ORIGIN = new Position(0, 0);

    @ParameterizedTest
    @CsvSource({
        "UP, 0, -1",
        "DOWN, 0, 1",
        "RIGHT, 1, 0",
        "LEFT, -1, 0"
    })
    void adjacentPositionInEachDirection(Direction direction, int expectedX, int expectedY) {
        Position adjacent = ORIGIN.adjacent(direction);
        assertThat(adjacent).isEqualTo(new Position(expectedX, expectedY));
    }
}
