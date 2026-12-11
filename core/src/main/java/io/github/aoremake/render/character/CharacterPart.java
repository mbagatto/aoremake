package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.client.world.Stance;

public interface CharacterPart {
    void draw(SpriteBatch batch, Stance stance, float x, float y);
}
