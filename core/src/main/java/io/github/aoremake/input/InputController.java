package io.github.aoremake.input;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import io.github.aoremake.client.input.HeldDirections;
import io.github.aoremake.client.input.StepPacer;
import io.github.aoremake.client.net.ServerConnection;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.protocol.MoveCommand;

import java.util.Map;
import java.util.Optional;

public class InputController extends InputAdapter {
    private static final Map<Integer, Direction> MOVE_KEYS = Map.of(
        Input.Keys.UP, Direction.UP,
        Input.Keys.DOWN, Direction.DOWN,
        Input.Keys.LEFT, Direction.LEFT,
        Input.Keys.RIGHT, Direction.RIGHT);

    private final ServerConnection connection;
    private final HeldDirections held = new HeldDirections();
    private final StepPacer pacer = new StepPacer();

    public InputController(ServerConnection connection) {
        this.connection = connection;
    }

    @Override
    public boolean keyDown(int keycode) {
        return directionFor(keycode).map(direction -> {
            held.press(direction);
            tryStep(direction);
            return true;
        }).orElse(false);
    }

    @Override
    public boolean keyUp(int keycode) {
        return directionFor(keycode).map(direction -> {
            held.release(direction);
            return true;
        }).orElse(false);
    }

    public void update(float delta) {
        pacer.update(delta);
        held.current().ifPresent(this::tryStep);
    }

    private Optional<Direction> directionFor(int keycode) {
        return Optional.ofNullable(MOVE_KEYS.get(keycode));
    }

    private void tryStep(Direction direction) {
        if (pacer.tryStart(direction)) {
            connection.send(new MoveCommand(direction));
        }
    }
}
