package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.aoremake.shared.model.Direction;

public class SpriteSheet implements CharacterPart {
    private final Texture texture;
    private final int frameWidth;
    private final int frameHeight;

    public SpriteSheet(Texture texture, int frameWidth, int frameHeight) {
        this.texture = texture;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
    }

    @Override
    public void draw(SpriteBatch batch, Direction facing, float x, float y) {
        batch.draw(frame(facing, 0), x, y);
    }

    public TextureRegion frame(Direction direction, int index) {
        return new TextureRegion(texture, index * frameWidth, rowOf(direction) * frameHeight, frameWidth, frameHeight);
    }

    private int rowOf(Direction direction) {
        return switch (direction) {
            case DOWN -> 0;
            case UP -> 1;
            case LEFT -> 2;
            case RIGHT -> 3;
        };
    }
}
