package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.shared.model.Direction;

public interface CharacterPart {
    void draw(SpriteBatch batch, Direction facing, float walkProgress, float x, float y);
}
