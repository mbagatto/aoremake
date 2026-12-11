package io.github.aoremake.shared.protocol;

/*
 * Recibe los eventos del servidor ya clasificados por tipo: cada evento
 * llama al método que le corresponde.
 */
public interface EventHandler {
    void onWelcome(WelcomeEvent welcome);
    void onPlayerSpawned(PlayerSpawnedEvent spawned);
    void onPlayerMoved(PlayerMovedEvent moved);
    void onPlayerLeft(PlayerLeftEvent left);
}
