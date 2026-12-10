package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.protocol.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/*
 * Estado del juego visto desde el cliente: quién soy y dónde está cada
 * jugador.
 */
public class ClientWorld implements EventHandler {
    private final Map<PlayerId, Avatar> players = new HashMap<>();
    private PlayerId myId;

    @Override
    public void onWelcome(WelcomeEvent welcome) {
        myId = welcome.id();
        players.put(myId, new Avatar(welcome.pose()));
    }

    @Override
    public void onPlayerMoved(PlayerMovedEvent moved) {
        Optional.ofNullable(players.get(moved.id())).ifPresent(avatar -> avatar.moveTo(moved.pose()));
    }

    @Override
    public void onPlayerSpawned(PlayerSpawnedEvent spawned) {
        players.put(spawned.id(), new Avatar(spawned.pose()));
    }

    @Override
    public void onPlayerLeft(PlayerLeftEvent left) {
        players.remove(left.id());
    }

    public void update(float delta) {
        players.values().forEach(avatar -> avatar.update(delta));
    }

    public Optional<AvatarView> myAvatar() {
        return Optional.ofNullable(myId).map(players::get);
    }

    public Map<PlayerId, AvatarView> players() {
        return Map.copyOf(players);
    }
}
