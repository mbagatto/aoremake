package io.github.aoremake.server.map;

import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.InvalidMapException;
import io.github.aoremake.shared.model.Position;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TmxMapReaderTest {
    private static final String SPAWN_AT_FIRST_TILE = spawnAt(0, 0);

    private static String spawnAt(double x, double y) {
        return """
        <objectgroup name="spawn">
            <object id="1" x="%s" y="%s">
                <point/>
            </object>
        </objectgroup>
        """.formatted(x, y);
    }

    private String tmx(String width, String height, String data, String spawn) {
        return """
        <map width="%s" height="%s" tilewidth="32" tileheight="32">
            <layer name="collision">
                <data encoding="csv">
                %s
                </data>
            </layer>
            %s
        </map>
        """.formatted(width, height, data, spawn);
    }

    private String tmxWithCollisionLayer(String width, String height, String data) {
        return tmx(width, height, data, SPAWN_AT_FIRST_TILE);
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
            <map width="%d" height="%d" tilewidth="32" tileheight="32">
            %s
            </map>
            """.formatted(width, height, SPAWN_AT_FIRST_TILE));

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

    @Test
    void readsTheSpawnPointInTiles() {
        // arrange
        String tmx = tmx("3", "3", "0,0,0,\n0,0,0,\n0,0,0", spawnAt(40.5, 70));

        // act
        GameMap map = new TmxMapReader().read(tmx);

        // assert
        assertThat(map.spawn()).isEqualTo(new Position(1, 2));
    }

    @Test
    void aTmxWithoutSpawnThrowsInvalidMapException() {
        // arrange
        String tmx = tmx("3", "2", "0,0,0,\n0,0,0", "");

        // act&assert
        assertThatThrownBy(() -> new TmxMapReader().read(tmx))
            .isInstanceOf(InvalidMapException.class);
    }

    @Test
    void aSpawnOutsideTheMapThrowsInvalidMapException() {
        // arrange
        String tmx = tmx("3", "2", "0,0,0,\n0,0,0", spawnAt(200, 10));

        // act&assert
        assertThatThrownBy(() -> new TmxMapReader().read(tmx))
            .isInstanceOf(InvalidMapException.class);
    }

    @Test
    void aSpawnOnABlockedTileThrowsInvalidMapException() {
        // arrange
        String tmx = tmx("3", "2", "1,0,0,\n0,0,0", SPAWN_AT_FIRST_TILE);

        // act&assert
        assertThatThrownBy(() -> new TmxMapReader().read(tmx))
            .isInstanceOf(InvalidMapException.class);
    }
}
