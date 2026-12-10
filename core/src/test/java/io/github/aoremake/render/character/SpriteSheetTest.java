package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SpriteSheetTest {
    private static final int FRAME_WIDTH = 27;
    private static final int FRAME_HEIGHT = 47;

    private SpriteSheet sheet;

    @BeforeEach
    void setUp() {
        Texture texture = mock();
        when(texture.getWidth()).thenReturn(162);
        when(texture.getHeight()).thenReturn(188);
        sheet = new SpriteSheet(texture, FRAME_WIDTH, FRAME_HEIGHT);
    }

    @Test
    void framesFacingDownAreInTheFirstRow() {
        // act
        TextureRegion frame = sheet.frame(Direction.DOWN, 0);

        // assert
        assertThat(frame.getRegionX()).isEqualTo(0);
        assertThat(frame.getRegionY()).isEqualTo(0); // primera fila: 0 * 47
        assertThat(frame.getRegionWidth()).isEqualTo(FRAME_WIDTH);
        assertThat(frame.getRegionHeight()).isEqualTo(FRAME_HEIGHT);
    }

    @Test
    void framesFacingUpAreInTheSecondRow() {
        // act
        TextureRegion frame = sheet.frame(Direction.UP, 0);

        // assert
        assertThat(frame.getRegionX()).isEqualTo(0);
        assertThat(frame.getRegionY()).isEqualTo(47); // segunda fila: 1 * 47
        assertThat(frame.getRegionWidth()).isEqualTo(FRAME_WIDTH);
        assertThat(frame.getRegionHeight()).isEqualTo(FRAME_HEIGHT);
    }

    @Test
    void framesFacingLeftAreInTheThirdRow() {
        // act
        TextureRegion frame = sheet.frame(Direction.LEFT, 0);

        // assert
        assertThat(frame.getRegionX()).isEqualTo(0);
        assertThat(frame.getRegionY()).isEqualTo(94); // tercera fila: 2 * 47
        assertThat(frame.getRegionWidth()).isEqualTo(FRAME_WIDTH);
        assertThat(frame.getRegionHeight()).isEqualTo(FRAME_HEIGHT);
    }

    @Test
    void framesFacingRightAreInTheFourthRow() {
        // act
        TextureRegion frame = sheet.frame(Direction.RIGHT, 0);

        // assert
        assertThat(frame.getRegionX()).isEqualTo(0);
        assertThat(frame.getRegionY()).isEqualTo(141); // cuarta fila: 3 * 47
        assertThat(frame.getRegionWidth()).isEqualTo(FRAME_WIDTH);
        assertThat(frame.getRegionHeight()).isEqualTo(FRAME_HEIGHT);
    }

    @Test
    void frameIndexSelectsTheColumn() {
        // act
        TextureRegion frame = sheet.frame(Direction.DOWN, 2);

        // assert
        assertThat(frame.getRegionX()).isEqualTo(54); // tercera columna: 2 * 27
        assertThat(frame.getRegionY()).isEqualTo(0);
        assertThat(frame.getRegionWidth()).isEqualTo(FRAME_WIDTH);
        assertThat(frame.getRegionHeight()).isEqualTo(FRAME_HEIGHT);
    }

    @Test
    void drawsTheFrameFacingTheGivenDirectionAtTheGivenPosition() {
        // arrange
        SpriteBatch batch = mock();
        ArgumentCaptor<TextureRegion> drawn = ArgumentCaptor.forClass(TextureRegion.class);

        // act
        sheet.draw(batch, Direction.UP, 10f, 20f);

        // assert
        verify(batch).draw(drawn.capture(), eq(10f), eq(20f));
        assertThat(drawn.getValue().getRegionY()).isEqualTo(FRAME_HEIGHT);
    }
}
