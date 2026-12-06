package io.github.aoremake.server;

import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.map.InvalidMapException;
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
        assertThatThrownBy(() -> new GameMap(width, height))
            .isInstanceOf(InvalidMapException.class);
    }
}
