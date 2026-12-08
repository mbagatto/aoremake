package io.github.aoremake.server.game;

import io.github.aoremake.server.net.ClientHandler;
import io.github.aoremake.server.net.ClientsMonitor;
import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.World;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.MoveCommand;
import io.github.aoremake.shared.protocol.PlayerMovedEvent;
import io.github.aoremake.shared.protocol.PlayerSpawnedEvent;
import io.github.aoremake.shared.protocol.WelcomeEvent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

class GameLoopTest {
    private static final Position SPAWN = new Position(5, 5);

    private final ClientsMonitor clients = mock(ClientsMonitor.class);
    private final Game game = new Game(new World(new GameMap(10, 10), SPAWN));
    private final GameLoop loop = new GameLoop(clients, game);

    @Test
    void newClientReceivesItsWelcome() {
        // arrange
        ClientHandler client = aliveClient(new PlayerId(1));
        when(clients.snapshot()).thenReturn(List.of(client));

        // act
        loop.tick();

        // assert
        verify(client).send(new WelcomeEvent(new PlayerId(1), SPAWN));
    }

    @Test
    void newClientReceivesAPlayerSpawnedEventForEachExistingPlayer() {
        // arrange
        ClientHandler existing = aliveClient(new PlayerId(1));
        when(clients.snapshot()).thenReturn(List.of(existing));
        loop.tick();

        ClientHandler newClient = aliveClient(new PlayerId(2));
        when(clients.snapshot()).thenReturn(List.of(existing, newClient));

        // act
        loop.tick();

        // assert
        verify(newClient).send(new PlayerSpawnedEvent(new PlayerId(1), SPAWN));
    }

    @Test
    void knownClientReceivesNothingNewInTheNextTick() {
        // arrange
        ClientHandler client = aliveClient(new PlayerId(1));
        when(clients.snapshot()).thenReturn(List.of(client));
        loop.tick();
        clearInvocations(client);

        // act
        loop.tick();

        // assert
        verify(client, never()).send(any());
    }

    @Test
    void otherPlayersAreToldAboutTheNewOne() {
        // arrange
        ClientHandler newClient = aliveClient(new PlayerId(1));
        when(clients.snapshot()).thenReturn(List.of(newClient));

        // act
        loop.tick();

        // assert
        verify(clients).broadcastExcept(new PlayerId(1), new PlayerSpawnedEvent(new PlayerId(1), SPAWN));
    }

    @Test
    void moveCommandIsBroadcastAsPlayerMovedEvent() {
        // arrange
        ClientHandler client = aliveClient(new PlayerId(1));
        when(client.tryReceive())
            .thenReturn(Optional.of(new MoveCommand(Direction.RIGHT)))
            .thenReturn(Optional.empty());
        when(clients.snapshot()).thenReturn(List.of(client));

        // act
        loop.tick();

        // assert
        verify(clients).broadcast(
            new PlayerMovedEvent(new PlayerId(1), SPAWN.adjacent(Direction.RIGHT), Direction.RIGHT));
    }

    private ClientHandler aliveClient(PlayerId id) {
        ClientHandler client = mock(ClientHandler.class);
        when(client.playerId()).thenReturn(id);
        when(client.isAlive()).thenReturn(true);
        return client;
    }
}
