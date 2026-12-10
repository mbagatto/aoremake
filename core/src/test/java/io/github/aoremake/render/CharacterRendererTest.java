package io.github.aoremake.render;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.aoremake.shared.model.Direction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;

import static org.mockito.Mockito.*;

class CharacterRendererTest {
    private CharacterRenderer renderer;
    private final SpriteBatch batch = mock();
    private final SpriteSheet body = mock();
    private final SpriteSheet head = mock();
    private final TextureRegion bodyFrame = mock();
    private final TextureRegion headFrame = mock();

    @BeforeEach
    void setUp() {
        when(body.frame(Direction.DOWN, 0)).thenReturn(bodyFrame);
        when(head.frame(Direction.DOWN, 0)).thenReturn(headFrame);
        renderer = new CharacterRenderer(batch);
    }

    @Test
    void drawsBodyThenHeadAboveIt() {
        // arrange
        CharacterSprites sprites = new CharacterSprites(body, head, Optional.empty(), Optional.empty());

        // act
        renderer.draw(sprites, Direction.DOWN, 64, 96);

        // assert
        InOrder inOrder = inOrder(batch);
        inOrder.verify(batch).draw(bodyFrame, 66f, 96f);
        inOrder.verify(batch).draw(headFrame, 66f, 100f);
    }

    @Test
    void drawsHelmetOverTheHead() {
        // arrange
        SpriteSheet helmet = mock();
        TextureRegion helmetFrame = mock();
        when(helmet.frame(Direction.DOWN, 0)).thenReturn(helmetFrame);
        CharacterSprites sprites = new CharacterSprites(body, head, Optional.of(helmet), Optional.empty());

        // act
        renderer.draw(sprites, Direction.DOWN, 64, 96);

        // assert
        InOrder inOrder = inOrder(batch);
        inOrder.verify(batch).draw(headFrame, 66f, 100f);
        inOrder.verify(batch).draw(helmetFrame, 66f, 100f);
    }

    @Test
    void drawsWeaponAfterTheHelmet() {
        // arrange
        SpriteSheet helmet = mock();
        TextureRegion helmetFrame = mock();
        SpriteSheet weapon = mock();
        TextureRegion weaponFrame = mock();
        when(helmet.frame(Direction.DOWN, 0)).thenReturn(helmetFrame);
        when(weapon.frame(Direction.DOWN, 0)).thenReturn(weaponFrame);
        CharacterSprites sprites = new CharacterSprites(body, head, Optional.of(helmet), Optional.of(weapon));

        // act
        renderer.draw(sprites, Direction.DOWN, 64, 96);

        // assert
        InOrder inOrder = inOrder(batch);
        inOrder.verify(batch).draw(helmetFrame, 66f, 100f);
        inOrder.verify(batch).draw(weaponFrame, 66f, 96f);
    }

    @Test
    void drawsOnlyBodyAndHeadWithoutEquipment() {
        // arrange
        CharacterSprites sprites = new CharacterSprites(body, head, Optional.empty(), Optional.empty());

        // act
        renderer.draw(sprites, Direction.DOWN, 64, 96);

        // assert
        verify(batch, times(2)).draw(any(TextureRegion.class), anyFloat(), anyFloat());
    }

    @Test
    void drawsWeaponBehindTheBodyWhenFacingUp() {
        // arrange
        when(body.frame(Direction.UP, 0)).thenReturn(bodyFrame);
        SpriteSheet weapon = mock();
        TextureRegion weaponFrame = mock();
        when(weapon.frame(Direction.UP, 0)).thenReturn(weaponFrame);
        CharacterSprites sprites = new CharacterSprites(body, head, Optional.empty(), Optional.of(weapon));

        // act
        renderer.draw(sprites, Direction.UP, 64, 96);

        // assert
        InOrder inOrder = inOrder(batch);
        inOrder.verify(batch).draw(weaponFrame, 66f, 96f);
        inOrder.verify(batch).draw(bodyFrame, 66f, 96f);
    }

    @Test
    void drawsWeaponBehindTheBodyWhenFacingLeft() {
        // arrange
        when(body.frame(Direction.LEFT, 0)).thenReturn(bodyFrame);
        SpriteSheet weapon = mock();
        TextureRegion weaponFrame = mock();
        when(weapon.frame(Direction.LEFT, 0)).thenReturn(weaponFrame);
        CharacterSprites sprites = new CharacterSprites(body, head, Optional.empty(), Optional.of(weapon));

        // act
        renderer.draw(sprites, Direction.LEFT, 64, 96);

        // assert
        InOrder inOrder = inOrder(batch);
        inOrder.verify(batch).draw(weaponFrame, 66f, 96f);
        inOrder.verify(batch).draw(bodyFrame, 66f, 96f);
    }
}
