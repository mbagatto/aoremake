package io.github.aoremake.client.net;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.net.Closeables;
import io.github.aoremake.shared.protocol.*;
import org.junit.jupiter.api.AfterEach;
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
class ServerConnectionTest {
    private final ServerSocket fakeServer = new ServerSocket(0);
    private ServerConnection connection;

    ServerConnectionTest() throws IOException {}

    @AfterEach
    void closeEverything() {
        if (connection != null) {
            connection.close();
        }
        Closeables.closeQuietly(fakeServer);
    }

    @Test
    void receivesTheEventsTheServerSends() throws IOException {
        // arrange
        connection = new ServerConnection("localhost", fakeServer.getLocalPort());
        connection.start();
        try (Socket peer = fakeServer.accept()) {
            ProtocolWriter writer = new ProtocolWriter(new DataOutputStream(peer.getOutputStream()));
            WelcomeEvent welcome = new WelcomeEvent(new PlayerId(1), new Pose(new Position(5, 5), Direction.DOWN));

            // act
            writer.write(welcome);

            // assert
            assertThat(nextEvent()).isEqualTo(welcome);
        }
    }

    @Test
    void sendsMoveCommandAndTheServerReceivesIt() throws IOException {
        // arrange
        connection = new ServerConnection("localhost", fakeServer.getLocalPort());
        connection.start();
        try (Socket peer = fakeServer.accept()) {
            CommandReader reader = new CommandReader(new DataInputStream(peer.getInputStream()));
            MoveCommand move = new MoveCommand(Direction.RIGHT);

            // act
            connection.send(move);

            // assert
            assertThat(reader.read()).isEqualTo(move);
        }
    }

    @Test
    void connectionDiesWhenTheServerClosesIt() throws IOException {
        // arrange
        connection = new ServerConnection("localhost", fakeServer.getLocalPort());
        connection.start();
        Socket peer = fakeServer.accept();

        // act
        peer.close();

        // assert
        while (connection.isAlive()) {
            Thread.onSpinWait();
        }
        assertThat(connection.isAlive()).isFalse();
    }

    @Test
    void closeEndsTheConnection() throws IOException {
        // arrange
        connection = new ServerConnection("localhost", fakeServer.getLocalPort());
        connection.start();
        fakeServer.accept();

        // act
        connection.close();

        // assert
        assertThat(connection.isAlive()).isFalse();
    }

    private ServerEvent nextEvent() {
        Optional<ServerEvent> event = connection.tryReceive();
        while (event.isEmpty()) {
            Thread.onSpinWait();
            event = connection.tryReceive();
        }
        return event.get();
    }
}
