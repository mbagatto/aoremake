package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.protocol.*;

import java.util.HashMap;
import java.util.Map;

/*
 * Estado del juego visto desde el cliente: quién soy y dónde está cada
 * jugador.
 */
public class ClientWorld implements EventHandler {
    private final Map<PlayerId, Pose> players = new HashMap<>();
    private PlayerId myId;

    @Override
    public void onWelcome(WelcomeEvent welcome) {
        myId = welcome.id();
        players.put(myId, welcome.pose());
    }

    @Override
    public void onPlayerMoved(PlayerMovedEvent moved) {
        players.replace(moved.id(), moved.pose());
    }

    @Override
    public void onPlayerSpawned(PlayerSpawnedEvent spawned) {
        players.put(spawned.id(), spawned.pose());
    }

    @Override
    public void onPlayerLeft(PlayerLeftEvent left) {
        players.remove(left.id());
    }

    public Pose poseOf(PlayerId id) {
        return players.get(id);
    }

    public PlayerId myId() { return myId; }

    public Map<PlayerId, Pose> players() {
        return Map.copyOf(players);
    }
}
