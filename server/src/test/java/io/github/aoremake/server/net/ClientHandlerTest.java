package io.github.aoremake.server.net;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.net.Closeables;
import io.github.aoremake.shared.protocol.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@Timeout(value = 2, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
class ClientHandlerTest {
    private final ServerSocket listener = new ServerSocket(0);
    private final Socket clientSide = new Socket("localhost", listener.getLocalPort());
    private final ClientHandler handler = new ClientHandler(listener.accept(), new PlayerId(1));

    ClientHandlerTest() throws IOException { }

    @BeforeEach
    void start() {
        handler.start();
    }

    @AfterEach
    void stopEverything() {
        handler.stop();
        handler.join();
        Closeables.closeQuietly(clientSide);
        Closeables.closeQuietly(listener);
    }

    @Test
    void receivesTheCommandsTheClientSends() throws IOException {
        // arrange
        ProtocolWriter writer = new ProtocolWriter(new DataOutputStream(clientSide.getOutputStream()));
        MoveCommand move = new MoveCommand(Direction.RIGHT);

        // act
        writer.write(move);

        // assert
        assertThat(nextCommand()).isEqualTo(move);
    }

    @Test
    void sendsEventsToTheClient() throws IOException {
        // arrange
        EventReader reader = new EventReader(new DataInputStream(clientSide.getInputStream()));
        WelcomeEvent welcome = new WelcomeEvent(new PlayerId(1), new Pose(new Position(5, 5), Direction.DOWN));

        // act
        handler.send(welcome);

        // assert
        assertThat(reader.read()).isEqualTo(welcome);
    }

    @Test
    void diesWhenTheClientDisconnects() throws IOException {
        // act
        clientSide.close();

        // assert
        while (handler.isAlive()) {
            Thread.onSpinWait();
        }
        assertThat(handler.isAlive()).isFalse();
    }

    @Test
    void stopEndsTheHandler() {
        // act
        handler.stop();
        handler.join();

        // assert
        assertThat(handler.isAlive()).isFalse();
    }

    private ClientCommand nextCommand() {
        Optional<ClientCommand> command = handler.tryReceive();
        while (command.isEmpty()) {
            Thread.onSpinWait();
            command = handler.tryReceive();
        }
        return command.get();
    }
}
