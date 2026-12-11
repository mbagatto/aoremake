package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.client.world.Stance;
import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

class NoPartTest {

    @Test
    void drawsNothing() {
        // arrange
        SpriteBatch batch = mock();

        // act
        NoPart.INSTANCE.draw(batch, new Stance(Direction.UP, 0.5f), 10f, 20f);

        // assert
        verifyNoInteractions(batch);
    }
}
