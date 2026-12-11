package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.client.world.Stance;
import io.github.aoremake.shared.model.Direction;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class CharacterSprites {

    private static final float CENTER_X = 2; // (32 - 27) / 2: centra el frame en el tile
    private static final List<Layer> WEAPON_IN_FRONT = List.of(Layer.BODY, Layer.HEAD, Layer.HELMET, Layer.WEAPON);
    private static final List<Layer> WEAPON_BEHIND = List.of(Layer.WEAPON, Layer.BODY, Layer.HEAD, Layer.HELMET);

    private final Map<Layer, CharacterPart> parts;

    private CharacterSprites(Map<Layer, CharacterPart> parts) {
        this.parts = parts;
    }

    public static CharacterSprites of(CharacterPart body, CharacterPart head) {
        Map<Layer, CharacterPart> parts = new EnumMap<>(Layer.class);
        for (Layer layer : Layer.values()) {
            parts.put(layer, NoPart.INSTANCE);
        }
        parts.put(Layer.BODY, body);
        parts.put(Layer.HEAD, head);
        return new CharacterSprites(parts);
    }

    public CharacterSprites with(Layer layer, CharacterPart part) {
        Map<Layer, CharacterPart> copy = new EnumMap<>(parts);
        copy.put(layer, part);
        return new CharacterSprites(copy);
    }

    public void draw(SpriteBatch batch, Stance stance, float x, float y) {
        for (Layer layer : drawOrder(stance.facing())) {
            parts.get(layer).draw(batch, stance, x + CENTER_X, y + layer.offsetY());
        }
    }

    private List<Layer> drawOrder(Direction facing) {
        return switch (facing) {
            case DOWN, RIGHT -> WEAPON_IN_FRONT;
            case UP, LEFT -> WEAPON_BEHIND;
        };
    }
}
