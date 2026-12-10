package io.github.aoremake.render;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.shared.model.Direction;

import java.util.List;

public class CharacterRenderer {
    private static final float CENTER_X = 2; // (32 - 27) / 2: centra el frame en el tile
    private static final List<Layer> WEAPON_IN_FRONT = List.of(Layer.BODY, Layer.HEAD, Layer.HELMET, Layer.WEAPON);
    private static final List<Layer> WEAPON_BEHIND = List.of(Layer.WEAPON, Layer.BODY, Layer.HEAD, Layer.HELMET);

    private final SpriteBatch batch;

    public CharacterRenderer(SpriteBatch batch) {
        this.batch = batch;
    }

    public void draw(CharacterSprites sprites, Direction direction, float x, float y) {
        for (Layer layer : drawOrder(direction)) {
            sprites.sheetFor(layer).ifPresent(sheet ->
                batch.draw(sheet.frame(direction, 0), x + CENTER_X, y + layer.offsetY()));
        }
    }

    private List<Layer> drawOrder(Direction direction) {
        return switch (direction) {
            case DOWN, RIGHT -> WEAPON_IN_FRONT;
            case UP, LEFT -> WEAPON_BEHIND;
        };
    }
}
