package io.github.aoremake.server;

import io.github.aoremake.server.map.TmxMapReader;
import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.map.InvalidMapException;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TmxMapReaderTest {
    private String tmxWithCollisionLayer(String width, String height, String data) {
        return
            """
            <map width="%s" height="%s">
                <layer name="collision">
                    <data encoding="csv">
                    %s
                    </data>
                </layer>
            </map>
            """.formatted(width, height, data);
    }

    private String tmxWithCollisionLayer(int width, int height, String data) {
        return tmxWithCollisionLayer(String.valueOf(width), String.valueOf(height), data);
    }

    private void assertEveryTileIsWalkable(GameMap map, int width, int height) {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Position position = new Position(x, y);
                assertThat(map.isWalkable(position)).as("Posición: " + position).isTrue();
            }
        }
    }

    @Test
    void allZerosMeansEveryTileIsWalkable() {
        // arrange
        int width = 3;
        int height = 2;
        String tmx = tmxWithCollisionLayer(width, height, "0,0,0,\n0,0,0");

        // act
        GameMap map = new TmxMapReader().read(tmx);

        // assert
        assertEveryTileIsWalkable(map, width, height);
    }

    @Test
    void nonZeroCellBlocksItsPosition() {
        // arrange
        int width = 3;
        int height = 2;
        String tmx = tmxWithCollisionLayer(width, height, "0,0,0,\n0,0,1");

        // act
        GameMap map = new TmxMapReader().read(tmx);

        // assert
        assertThat(map.isWalkable(new Position(2, 1))).isFalse();
        assertThat(map.isWalkable(new Position(1, 1))).isTrue();
    }

    @Test
    void malformedTmxThrowsInvalidMapException() {
        // arrange
        TmxMapReader reader = new TmxMapReader();

        // act&assert
        assertThatThrownBy(() -> reader.read("<map width=\\\"3\\\""))
            .isInstanceOf(InvalidMapException.class);
    }

    @ParameterizedTest
    @CsvSource({
        "'', 2",
        "3, ''",
        "abc, 2",
        "3, abc"
    })
    void invalidSizeAttributesThrowInvalidMapException(String width, String height) {
        // arrange
        TmxMapReader reader = new TmxMapReader();
        String tmx = tmxWithCollisionLayer(width, height, "0,0,0,\n0,0,0");

        // act&assert
        assertThatThrownBy(() -> reader.read(tmx))
            .isInstanceOf(InvalidMapException.class);
    }

    @Test
    void aTmxWithoutCollisionLayerMeansEveryTileIsWalkable() {
        // arrange
        int width = 3;
        int height = 2;
        TmxMapReader reader = new TmxMapReader();

        // act
        GameMap map = reader.read(
            """
            <map width="%d" height="%d">
            </map>
            """.formatted(width, height));

        // assert
        assertEveryTileIsWalkable(map, width, height);
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "0,0,0,\n0,0,0,\n0,0,0",
        "0,0,0,0,\n0,0,0",
        "0,0,0",
        "0,0,0,\n0,0"
    })
    void inconsistentCsvThrowsInvalidMapException(String data) {
        // arrange
        int width = 3;
        int height = 2;
        String tmx = tmxWithCollisionLayer(width, height, data);

        // act&assert
        assertThatThrownBy(() -> new TmxMapReader().read(tmx))
            .isInstanceOf(InvalidMapException.class);
    }
}
