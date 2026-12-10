package io.github.aoremake.screen;

import com.badlogic.gdx.ScreenAdapter;
import io.github.aoremake.client.net.ServerConnection;
import io.github.aoremake.client.world.ClientWorld;
import io.github.aoremake.input.InputController;
import io.github.aoremake.render.WorldRenderer;
import io.github.aoremake.render.character.CharacterAssets;
import io.github.aoremake.shared.protocol.ServerEvent;

import java.util.Optional;

public class GameScreen extends ScreenAdapter {
    private final ServerConnection connection;
    private final ClientWorld world = new ClientWorld();
    private final CharacterAssets characterAssets = new CharacterAssets();
    private final WorldRenderer worldRenderer;
    private final InputController input;


    public GameScreen(ServerConnection connection) {
        this.connection = connection;
        this.worldRenderer = new WorldRenderer(world, "maps/rhel.tmx", characterAssets);
        this.input = new InputController(connection);
    }

    @Override
    public void render(float delta) {
        receiveEvents();
        input.update(delta);
        world.update(delta);
        worldRenderer.render();
    }

    @Override
    public void resize(int width, int height) {
        worldRenderer.resize(width, height);
    }

    @Override
    public void dispose() {
        connection.close();
        worldRenderer.dispose();
        characterAssets.dispose();
    }

    private void receiveEvents() {
        Optional<ServerEvent> event = connection.tryReceive();
        while (event.isPresent()) {
            event.get().dispatchTo(world);
            event = connection.tryReceive();
        }
    }
}
