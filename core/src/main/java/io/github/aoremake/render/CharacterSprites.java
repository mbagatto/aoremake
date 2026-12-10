package io.github.aoremake.render;

import java.util.Optional;

public record CharacterSprites(SpriteSheet body, SpriteSheet head,
                               Optional<SpriteSheet> helmet, Optional<SpriteSheet> weapon) {

    public Optional<SpriteSheet> sheetFor(Layer layer) {
        return switch (layer) {
            case BODY -> Optional.of(body);
            case HEAD -> Optional.of(head);
            case HELMET -> helmet;
            case WEAPON -> weapon;
        };
    }
}
