package io.github.aoremake.input;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import io.github.aoremake.client.input.StepPacer;
import io.github.aoremake.client.net.ServerConnection;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.protocol.MoveCommand;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InputController {
    private static final List<Map.Entry<Integer, Direction>> MOVE_KEYS = List.of(
        Map.entry(Input.Keys.W, Direction.UP),
        Map.entry(Input.Keys.S, Direction.DOWN),
        Map.entry(Input.Keys.A, Direction.LEFT),
        Map.entry(Input.Keys.D, Direction.RIGHT));

    private final ServerConnection connection;
    private final StepPacer pacer = new StepPacer();

    public InputController(ServerConnection connection) {
        this.connection = connection;
    }

    public void update(float delta) {
        pacer.update(delta);
        heldDirection().ifPresent(this::tryStep);
    }

    private Optional<Direction> heldDirection() {
        return MOVE_KEYS.stream()
            .filter(entry -> Gdx.input.isKeyPressed(entry.getKey()))
            .map(Map.Entry::getValue)
            .findFirst();
    }

    private void tryStep(Direction direction) {
        if (pacer.tryStart()) {
            connection.send(new MoveCommand(direction));
        }
    }
}
