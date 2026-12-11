package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import io.github.aoremake.client.world.Stance;
import io.github.aoremake.shared.model.Direction;

import java.util.EnumMap;
import java.util.Map;

public final class SpriteSheet implements CharacterPart {
    private final SheetLayout layout;
    private final Map<Direction, TextureRegion[]> regions = new EnumMap<>(Direction.class);

    public SpriteSheet(Texture texture, SheetLayout layout) {
        this.layout = layout;
        for (Direction direction : Direction.values()) {
            regions.put(direction, cutRow(texture, direction));
        }
    }

    @Override
    public void draw(SpriteBatch batch, Stance stance, float x, float y) {
        batch.draw(frame(stance), x, y);
    }

    public TextureRegion frame(Stance stance) {
        Direction facing = stance.facing();
        int frames = layout.framesFacing(facing);
        int index = Math.min((int) (stance.walkPhase() * frames), frames - 1);
        return regions.get(facing)[index];
    }

    private TextureRegion[] cutRow(Texture texture, Direction direction) {
        int width = layout.frameWidth();
        int height = layout.frameHeight();
        int y = rowOf(direction) * height;
        TextureRegion[] row = new TextureRegion[layout.framesFacing(direction)];
        for (int column = 0; column < row.length; column++) {
            row[column] = new TextureRegion(texture, column * width, y, width, height);
        }
        return row;
    }

    private static int rowOf(Direction direction) {
        return switch (direction) {
            case DOWN -> 0;
            case UP -> 1;
            case LEFT -> 2;
            case RIGHT -> 3;
        };
    }
}
