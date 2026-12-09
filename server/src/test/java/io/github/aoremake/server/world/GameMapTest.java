package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameMapTest {
    @ParameterizedTest
    @CsvSource({
        "0, 5",
        "5, 0",
        "-1, 5",
        "5, -1"
    })
    void creatingAMapWithInvalidSizeThrowsInvalidMapException(int width, int height) {
        // act&assert
        assertThatThrownBy(() -> new GameMap(new MapSize(width, height), new Position(3, 2)))
            .isInstanceOf(InvalidMapException.class);
    }
}
