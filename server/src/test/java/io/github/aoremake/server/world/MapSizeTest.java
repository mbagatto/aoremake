package io.github.aoremake.server.world;

import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MapSizeTest {

    @ParameterizedTest
    @CsvSource({"0, 5", "5, 0", "-1, 5", "5, -1"})
    void rejectNonPositiveSizes(int width, int height) {
        assertThatThrownBy(() -> new MapSize(width, height))
            .isInstanceOf(InvalidMapException.class);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, true",
        "2, 1, true",
        "3, 0, false",
        "0, 2, false",
        "-1, 0, false",
        "0, -1, false"
    })
    void containsOnlyPositionsInsideTheMap(int x, int y, boolean expected) {
        MapSize size = new MapSize(3, 2);

        assertThat(size.contains(new Position(x, y))).isEqualTo(expected);
    }
}
