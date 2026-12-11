package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.mockito.Mockito.*;

class CharacterSpritesTest {
    private static final float STANDING = 0f;

    private final SpriteBatch batch = mock();
    private final CharacterPart body = mock();
    private final CharacterPart head = mock();
    private final CharacterPart helmet = mock();
    private final CharacterPart weapon = mock();
    private CharacterSprites naked;

    @BeforeEach
    void setUp() {
        naked = CharacterSprites.of(body, head);
    }

    @Test
    void drawsBodyThenHeadAboveIt() {
        // act
        naked.draw(batch, Direction.DOWN, STANDING, 64, 96);

        // assert
        InOrder inOrder = inOrder(body, head);
        inOrder.verify(body).draw(batch, Direction.DOWN, STANDING, 66f, 96f);
        inOrder.verify(head).draw(batch, Direction.DOWN, STANDING, 66f, 100f);
    }

    @Test
    void drawsHelmetOverTheHead() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.HELMET, helmet);

        // act
        sprites.draw(batch, Direction.DOWN, STANDING, 64, 96);

        // assert
        InOrder inOrder = inOrder(head, helmet);
        inOrder.verify(head).draw(batch, Direction.DOWN, STANDING, 66f, 100f);
        inOrder.verify(helmet).draw(batch, Direction.DOWN, STANDING, 66f, 100f);
    }

    @Test
    void drawsWeaponAfterTheHelmet() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.HELMET, helmet).with(Layer.WEAPON, weapon);

        // act
        sprites.draw(batch, Direction.DOWN, STANDING, 64, 96);

        // assert
        InOrder inOrder = inOrder(helmet, weapon);
        inOrder.verify(helmet).draw(batch, Direction.DOWN, STANDING, 66f, 100f);
        inOrder.verify(weapon).draw(batch, Direction.DOWN, STANDING, 66f, 96f);
    }

    @Test
    void drawsWeaponBehindTheBodyWhenFacingUp() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.WEAPON, weapon);

        // act
        sprites.draw(batch, Direction.UP, STANDING, 64, 96);

        // assert
        InOrder inOrder = inOrder(weapon, body);
        inOrder.verify(weapon).draw(batch, Direction.UP, STANDING, 66f, 96f);
        inOrder.verify(body).draw(batch, Direction.UP, STANDING, 66f, 96f);
    }

    @Test
    void drawsWeaponBehindTheBodyWhenFacingLeft() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.WEAPON, weapon);

        // act
        sprites.draw(batch, Direction.LEFT, STANDING, 64, 96);

        // assert
        InOrder inOrder = inOrder(weapon, body);
        inOrder.verify(weapon).draw(batch, Direction.LEFT, STANDING, 66f, 96f);
        inOrder.verify(body).draw(batch, Direction.LEFT, STANDING, 66f, 96f);
    }

    @Test
    void everyPartWalksAtTheSameProgress() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.HELMET, helmet).with(Layer.WEAPON, weapon);

        // act
        sprites.draw(batch, Direction.DOWN, 0.5f, 64, 96);

        // assert
        verify(body).draw(batch, Direction.DOWN, 0.5f, 66f, 96f);
        verify(head).draw(batch, Direction.DOWN, 0.5f, 66f, 100f);
        verify(helmet).draw(batch, Direction.DOWN, 0.5f, 66f, 100f);
        verify(weapon).draw(batch, Direction.DOWN, 0.5f, 66f, 96f);
    }

    @Test
    void equippingReturnsANewInstanceWithoutChangingTheOriginal() {
        // arrange
        naked.with(Layer.HELMET, helmet);

        // act
        naked.draw(batch, Direction.DOWN, STANDING, 64, 96);

        // assert
        verifyNoInteractions(helmet);
    }
}
