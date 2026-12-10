package io.github.aoremake.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.aoremake.shared.model.Direction;

public class SpriteSheet {
    private final Texture texture;
    private final int frameWidth;
    private final int frameHeight;

    public SpriteSheet(Texture texture, int frameWidth, int frameHeight) {
        this.texture = texture;
        this.frameWidth = frameWidth;
        this.frameHeight = frameHeight;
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
