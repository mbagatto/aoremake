package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.aoremake.client.world.Stance;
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
        sheet = new SpriteSheet(texture, SheetLayout.BODY);
    }

    @Test
    void framesFacingDownAreInTheFirstRow() {
        // act
        TextureRegion frame = sheet.frame(new Stance(Direction.DOWN, 0f));

        // assert
        assertThat(frame.getRegionX()).isZero();
        assertThat(frame.getRegionY()).isZero(); // primera fila: 0 * 47
        assertThat(frame.getRegionWidth()).isEqualTo(FRAME_WIDTH);
        assertThat(frame.getRegionHeight()).isEqualTo(FRAME_HEIGHT);
    }

    @Test
    void framesFacingUpAreInTheSecondRow() {
        // act
        TextureRegion frame = sheet.frame(new Stance(Direction.UP, 0f));

        // assert
        assertThat(frame.getRegionY()).isEqualTo(FRAME_HEIGHT); // segunda fila: 1 * 47
    }

    @Test
    void framesFacingLeftAreInTheThirdRow() {
        // act
        TextureRegion frame = sheet.frame(new Stance(Direction.LEFT, 0f));

        // assert
        assertThat(frame.getRegionY()).isEqualTo(2 * FRAME_HEIGHT);
    }

    @Test
    void framesFacingRightAreInTheFourthRow() {
        // act
        TextureRegion frame = sheet.frame(new Stance(Direction.RIGHT, 0f));

        // assert
        assertThat(frame.getRegionY()).isEqualTo(3 * FRAME_HEIGHT);
    }

    @Test
    void walkingAdvancesThroughTheRow() {
        // act
        TextureRegion frame = sheet.frame(new Stance(Direction.DOWN, 0.5f));

        // assert
        assertThat(frame.getRegionX()).isEqualTo(3 * FRAME_WIDTH); // 6 frames × 0.5 → columna 3
    }

    @Test
    void aRowWithFiveFramesNeverShowsTheEmptySixthCell() {
        // act
        TextureRegion frame = sheet.frame(new Stance(Direction.LEFT, 0.99f));

        // assert
        assertThat(frame.getRegionX()).isEqualTo(4 * FRAME_WIDTH); // 5 frames: la última es la 4
    }

    @Test
    void aHeadSheetAlwaysShowsItsOnlyFrame() {
        // arrange
        Texture headTexture = mock();
        when(headTexture.getWidth()).thenReturn(27);
        when(headTexture.getHeight()).thenReturn(256);
        SpriteSheet head = new SpriteSheet(headTexture, SheetLayout.HEAD);

        // act
        TextureRegion frame = head.frame(new Stance(Direction.DOWN, 0.9f));

        // assert
        assertThat(frame.getRegionX()).isZero();
    }

    @Test
    void drawsTheFrameForTheDirectionAndProgressAtTheGivenPosition() {
        // arrange
        SpriteBatch batch = mock();
        ArgumentCaptor<TextureRegion> drawn = ArgumentCaptor.forClass(TextureRegion.class);

        // act
        sheet.draw(batch, new Stance(Direction.UP, 0.5f), 10f, 20f);

        // assert
        verify(batch).draw(drawn.capture(), eq(10f), eq(20f));
        assertThat(drawn.getValue().getRegionY()).isEqualTo(FRAME_HEIGHT);
        assertThat(drawn.getValue().getRegionX()).isEqualTo(3 * FRAME_WIDTH);
    }
}
