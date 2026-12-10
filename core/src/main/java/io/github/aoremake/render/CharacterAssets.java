package io.github.aoremake.render;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

import java.util.Optional;

public class CharacterAssets implements Disposable {
    private static final int BODY_WIDTH = 27;
    private static final int BODY_HEIGHT = 47;
    private static final int HEAD_HEIGHT = 64;

    private final Texture tunicTexture;
    private final Texture headTexture;
    private final Texture hatTexture;
    private final Texture weaponTexture;
    private final CharacterSprites mageSprites;

    public CharacterAssets() {
        tunicTexture = new Texture("ao/animations/tier0/mage/tunica_del_principiante.png");
        headTexture = new Texture("ao/animations/heads/elf/101.png");
        hatTexture = new Texture("ao/animations/tier0/mage/sombrero_del_principiante.png");
        weaponTexture = new Texture("ao/animations/tier0/mage/baston_del_principiante.png");

        mageSprites = new CharacterSprites(
            new SpriteSheet(tunicTexture, BODY_WIDTH, BODY_HEIGHT),
            new SpriteSheet(headTexture, BODY_WIDTH, HEAD_HEIGHT),
            Optional.of(new SpriteSheet(hatTexture, BODY_WIDTH, HEAD_HEIGHT)),
            Optional.of(new SpriteSheet(weaponTexture, BODY_WIDTH, BODY_HEIGHT)));
    }

    @Override
    public void dispose() {
        tunicTexture.dispose();
        headTexture.dispose();
        hatTexture.dispose();
        weaponTexture.dispose();
    }

    public CharacterSprites mage() {
        return mageSprites;
    }
}
