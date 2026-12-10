package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

class CharacterSpritesTest {
    private SpriteBatch batch;
    private CharacterPart body;
    private CharacterPart head;

    @BeforeEach
    void setUp() {
        batch = mock();
        body = mock();
        head = mock();
    }

    @Test
    void drawsBodyThenHeadAboveIt() {
        // arrange
        CharacterSprites sprites = CharacterSprites.of(body, head);

        // act
        sprites.draw(batch, Direction.DOWN, 64, 96);

        // assert
        InOrder inOrder = inOrder(body, head);
        inOrder.verify(body).draw(batch, Direction.DOWN, 66f, 96f);
        inOrder.verify(head).draw(batch, Direction.DOWN, 66f, 100f);
    }
}
