package io.github.aoremake.render.character;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.List;

public class CharacterAssets implements Disposable {
    private static final int BODY_WIDTH = 27;
    private static final int BODY_HEIGHT = 47;
    private static final int HEAD_HEIGHT = 64;

    private final List<Texture> textures = new ArrayList<>();
    private final CharacterSprites mageSprites;

    public CharacterAssets() {
        SpriteSheet tunic = bodySheet("ao/animations/tier0/mage/tunica_del_principiante.png");
        SpriteSheet head = headSheet("ao/animations/heads/elf/101.png");
        SpriteSheet hat = headSheet("ao/animations/tier0/mage/sombrero_del_principiante.png");
        SpriteSheet staff = bodySheet("ao/animations/tier0/mage/baston_del_principiante.png");

        mageSprites = CharacterSprites.of(tunic, head)
            .with(Layer.HELMET, hat)
            .with(Layer.WEAPON, staff);
    }

    @Override
    public void dispose() {
        textures.forEach(Texture::dispose);
    }

    public CharacterSprites mage() {
        return mageSprites;
    }

    private SpriteSheet bodySheet(String path) {
        return new SpriteSheet(load(path), BODY_WIDTH, BODY_HEIGHT);
    }

    private SpriteSheet headSheet(String path) {
        return new SpriteSheet(load(path), BODY_WIDTH, HEAD_HEIGHT);
    }

    private Texture load(String path) {
        Texture texture = new Texture(path);
        textures.add(texture);
        return texture;
    }
}
