package io.github.aoremake.server;

import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.MapSize;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

import static org.assertj.core.api.Assertions.assertThat;

@Timeout(value = 5, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class ServerTest {
    private static final Position SPAWN = new Position(5, 5);
    private final Server server = new Server(new GameMap(new MapSize(10, 10), SPAWN), 0);

    ServerTest() throws IOException {}

    @BeforeEach
    void start() {
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    @Test
    void aClientIsWelcomedAndCanMove() throws IOException {
        try (Socket socket = new Socket("localhost", server.port())) {
            EventReader events = new EventReader(new DataInputStream(socket.getInputStream()));
            ProtocolWriter commands = new ProtocolWriter(new DataOutputStream(socket.getOutputStream()));

            assertThat(events.read()).isEqualTo(new WelcomeEvent(new PlayerId(1), new Pose(SPAWN, Direction.DOWN)));

            commands.write(new MoveCommand(Direction.RIGHT));

            assertThat(events.read()).isEqualTo(
                new PlayerMovedEvent(new PlayerId(1), new Pose(SPAWN.adjacent(Direction.RIGHT), Direction.RIGHT)));
        }
    }
}
