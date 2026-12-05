package io.github.aoremake.server;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class CollisionReaderTest {
    private String tmxWithCollisionLayer(int width, int height, String data) {
        return
            """
            <map width="%d" height="%d">
                <layer name="collision">
                    <data encoding="csv">
                    %s
                    </data>
                </layer>
            </map>
            """.formatted(width, height, data);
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
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Position position = new Position(x, y);
                assertThat(map.isWalkable(position)).as("Posición: " + position).isTrue();
            }
        }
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
}
