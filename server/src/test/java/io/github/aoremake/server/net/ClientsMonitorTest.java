package io.github.aoremake.server.net;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ClientsMonitorTest {
    private final ClientsMonitor monitor = new ClientsMonitor();

    @Test
    void newMonitorReturnsEmptySnapshot() {
        // act&assert
        assertThat(monitor.snapshot()).isEmpty();
    }

    @Test
    void afterAddTheSnapshotHasTheClient() throws IOException {
        // arrange
        ClientHandler client = new ClientHandler(new FakeSocket(), 1);

        // act
        monitor.add(client);

        // assert
        assertThat(monitor.snapshot()).containsExactly(client);
    }

    @Test
    void removeDeadReturnsTheDeadClientsAndKeepsTheAliveOnes() throws IOException {
        // arrange
        ClientHandler aliveClient = new ClientHandler(new FakeSocket(), 1);
        aliveClient.start();
        ClientHandler deadClient = new ClientHandler(new FakeSocket(), 2);

        monitor.add(aliveClient);
        monitor.add(deadClient);

        // act
        List<ClientHandler> removed = monitor.removeDead();

        // assert
        assertThat(removed).containsExactly(deadClient);
        assertThat(monitor.snapshot()).containsExactly(aliveClient);
    }

    @Test
    void removeAllReturnsAllClientsAndLeavesTheMonitorEmpty() throws IOException {
        // arrange
        ClientHandler aClient = new ClientHandler(new FakeSocket(), 1);
        ClientHandler otherClient = new ClientHandler(new FakeSocket(), 2);

        monitor.add(aClient);
        monitor.add(otherClient);

        // act
        List<ClientHandler> removed = monitor.removeAll();

        // assert
        assertThat(removed).containsExactly(aClient, otherClient);
        assertThat(monitor.snapshot()).isEmpty();
    }

    @Test
    void snapshotDoesNotChangeAfterAddingAnotherClient() throws IOException {
        // arrange
        ClientHandler aClient = new ClientHandler(new FakeSocket(), 1);
        ClientHandler otherClient = new ClientHandler(new FakeSocket(), 2);

        monitor.add(aClient);
        List<ClientHandler> snapshot = monitor.snapshot();

        // act
        monitor.add(otherClient);

        // assert
        assertThat(snapshot).containsExactly(aClient);
        assertThat(monitor.snapshot()).containsExactly(aClient, otherClient);
    }
}
