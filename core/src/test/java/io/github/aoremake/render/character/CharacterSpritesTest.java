package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.client.world.Stance;
import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.mockito.Mockito.*;

class CharacterSpritesTest {
    private static final Stance STANDING_DOWN = new Stance(Direction.DOWN, 0f);
    private static final Stance STANDING_UP = new Stance(Direction.UP, 0f);
    private static final Stance STANDING_LEFT = new Stance(Direction.LEFT, 0f);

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
        naked.draw(batch, STANDING_DOWN, 64, 96);

        // assert
        InOrder inOrder = inOrder(body, head);
        inOrder.verify(body).draw(batch, STANDING_DOWN, 66f, 96f);
        inOrder.verify(head).draw(batch, STANDING_DOWN, 66f, 100f);
    }

    @Test
    void drawsHelmetOverTheHead() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.HELMET, helmet);

        // act
        sprites.draw(batch, STANDING_DOWN, 64, 96);

        // assert
        InOrder inOrder = inOrder(head, helmet);
        inOrder.verify(head).draw(batch, STANDING_DOWN, 66f, 100f);
        inOrder.verify(helmet).draw(batch, STANDING_DOWN, 66f, 100f);
    }

    @Test
    void drawsWeaponAfterTheHelmet() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.HELMET, helmet).with(Layer.WEAPON, weapon);

        // act
        sprites.draw(batch, STANDING_DOWN, 64, 96);

        // assert
        InOrder inOrder = inOrder(helmet, weapon);
        inOrder.verify(helmet).draw(batch, STANDING_DOWN, 66f, 100f);
        inOrder.verify(weapon).draw(batch, STANDING_DOWN, 66f, 96f);
    }

    @Test
    void drawsWeaponBehindTheBodyWhenFacingUp() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.WEAPON, weapon);

        // act
        sprites.draw(batch, STANDING_UP, 64, 96);

        // assert
        InOrder inOrder = inOrder(weapon, body);
        inOrder.verify(weapon).draw(batch, STANDING_UP, 66f, 96f);
        inOrder.verify(body).draw(batch, STANDING_UP, 66f, 96f);
    }

    @Test
    void drawsWeaponBehindTheBodyWhenFacingLeft() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.WEAPON, weapon);

        // act
        sprites.draw(batch, STANDING_LEFT, 64, 96);

        // assert
        InOrder inOrder = inOrder(weapon, body);
        inOrder.verify(weapon).draw(batch, STANDING_LEFT, 66f, 96f);
        inOrder.verify(body).draw(batch, STANDING_LEFT, 66f, 96f);
    }

    @Test
    void everyPartIsDrawnInTheSameStance() {
        // arrange
        CharacterSprites sprites = naked.with(Layer.HELMET, helmet).with(Layer.WEAPON, weapon);
        Stance walking = new Stance(Direction.DOWN, 0.5f);

        // act
        sprites.draw(batch, walking, 64, 96);

        // assert
        verify(body).draw(batch, walking, 66f, 96f);
        verify(head).draw(batch, walking, 66f, 100f);
        verify(helmet).draw(batch, walking, 66f, 100f);
        verify(weapon).draw(batch, walking, 66f, 96f);
    }

    @Test
    void equippingReturnsANewInstanceWithoutChangingTheOriginal() {
        // arrange
        naked.with(Layer.HELMET, helmet);

        // act
        naked.draw(batch, STANDING_DOWN, 64, 96);

        // assert
        verifyNoInteractions(helmet);
    }
}
