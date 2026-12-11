package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import io.github.aoremake.shared.model.Direction;

final class NoPart implements CharacterPart {
    public static final NoPart INSTANCE = new NoPart();

    private NoPart() {}

    @Override
    public void draw(SpriteBatch batch, Direction facing, float walkProgress, float x, float y) {
        // no hay nada equipado en esta capa
    }
}
