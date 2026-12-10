package io.github.aoremake.server.net;

import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.PlayerLeftEvent;
import io.github.aoremake.shared.protocol.PlayerSpawnedEvent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class ClientsMonitorTest {
    private final ClientsMonitor monitor = new ClientsMonitor();

    @Test
    void newMonitorReturnsEmptySnapshot() {
        // act&assert
        assertThat(monitor.snapshot()).isEmpty();
    }

    @Test
    void afterAddTheSnapshotHasTheClient() {
        // arrange
        ClientHandler client = mock(ClientHandler.class);

        // act
        monitor.add(client);

        // assert
        assertThat(monitor.snapshot()).containsExactly(client);
    }

    @Test
    void removeDeadReturnsTheDeadClientsAndKeepsTheAliveOnes() {
        // arrange
        ClientHandler aliveClient = mock(ClientHandler.class);
        when(aliveClient.isAlive()).thenReturn(true);
        ClientHandler deadClient = mock(ClientHandler.class);
        when(deadClient.isAlive()).thenReturn(false);

        monitor.add(aliveClient);
        monitor.add(deadClient);

        // act
        List<ClientHandler> removed = monitor.removeDead();

        // assert
        assertThat(removed).containsExactly(deadClient);
        assertThat(monitor.snapshot()).containsExactly(aliveClient);
    }

    @Test
    void removeAllReturnsAllClientsAndLeavesTheMonitorEmpty() {
        // arrange
        ClientHandler aClient = mock(ClientHandler.class);
        ClientHandler otherClient = mock(ClientHandler.class);

        monitor.add(aClient);
        monitor.add(otherClient);

        // act
        List<ClientHandler> removed = monitor.removeAll();

        // assert
        assertThat(removed).containsExactly(aClient, otherClient);
        assertThat(monitor.snapshot()).isEmpty();
    }

    @Test
    void snapshotDoesNotChangeAfterAddingAnotherClient() {
        // arrange
        ClientHandler aClient = mock(ClientHandler.class);
        ClientHandler otherClient = mock(ClientHandler.class);

        monitor.add(aClient);
        List<ClientHandler> snapshot = monitor.snapshot();

        // act
        monitor.add(otherClient);

        // assert
        assertThat(snapshot).containsExactly(aClient);
        assertThat(monitor.snapshot()).containsExactly(aClient, otherClient);
    }

    @Test
    void broadcastSendsTheMessageToEveryClient() {
        // arrange
        ClientHandler aClient = mock(ClientHandler.class);
        ClientHandler otherClient = mock(ClientHandler.class);
        monitor.add(aClient);
        monitor.add(otherClient);
        PlayerLeftEvent event = new PlayerLeftEvent(new PlayerId(3));

        // act
        monitor.broadcast(event);

        // assert
        verify(aClient).send(event);
        verify(otherClient).send(event);
    }

    @Test
    void broadcastExceptSendsTheMessageToEveryClientButTheExcludedOne() {
        // arrange
        ClientHandler excluded = mock(ClientHandler.class);
        when(excluded.playerId()).thenReturn(new PlayerId(1));
        ClientHandler other = mock(ClientHandler.class);
        when(other.playerId()).thenReturn(new PlayerId(2));
        monitor.add(excluded);
        monitor.add(other);
        PlayerSpawnedEvent event = new PlayerSpawnedEvent(new PlayerId(1), new Pose(new Position(5, 5), Direction.DOWN));

        // act
        monitor.broadcastExcept(new PlayerId(1), event);

        // assert
        verify(other).send(event);
        verify(excluded, never()).send(any());
    }
}
