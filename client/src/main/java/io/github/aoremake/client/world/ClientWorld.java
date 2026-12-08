package io.github.aoremake.client.world;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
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
        players.put(moved.id(), moved.pose());
    }

    @Override
    public void onPlayerSpawned(PlayerSpawnedEvent spawned) {

    }

    @Override
    public void onPlayerLeft(PlayerLeftEvent left) {

    }

    public Position positionOf(PlayerId id) {
        return players.get(id).position();
    }

    public Direction facingOf(PlayerId id) {
        return players.get(id).facing();
    }

    public PlayerId myId() { return myId; }
}
