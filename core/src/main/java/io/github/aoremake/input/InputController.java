package io.github.aoremake.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.aoremake.client.net.ServerConnection;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.protocol.MoveCommand;

import java.util.Map;

public class InputController {
    private static final Map<Integer, Direction> MOVE_KEYS = Map.of(
        Input.Keys.W, Direction.UP,
        Input.Keys.S, Direction.DOWN,
        Input.Keys.A, Direction.LEFT,
        Input.Keys.D, Direction.RIGHT);

    private final ServerConnection connection;

    public InputController(ServerConnection connection) {
        this.connection = connection;
    }

    public void update() {
        for (Map.Entry<Integer, Direction> key : MOVE_KEYS.entrySet()) {
            if (Gdx.input.isKeyJustPressed(key.getKey())) {
                connection.send(new MoveCommand(key.getValue()));
            }
        }
    }
}
