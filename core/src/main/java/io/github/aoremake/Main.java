package io.github.aoremake;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import io.github.aoremake.client.net.ServerConnection;
import io.github.aoremake.screen.GameScreen;

import java.io.IOException;

public class Main extends Game {
    private static final String HOST = "localhost";
    private static final int PORT = 8080;

    @Override
    public void create() {
        try {
            ServerConnection connection = new ServerConnection(HOST, PORT);
            connection.start();
            setScreen(new GameScreen(connection));
        } catch (IOException e) {
            Gdx.app.error("red", "No se pudo conectar al servidor", e);
            Gdx.app.exit();
        }
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }
    }
}
