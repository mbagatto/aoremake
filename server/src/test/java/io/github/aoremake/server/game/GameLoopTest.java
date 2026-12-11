package io.github.aoremake.server.game;

import io.github.aoremake.server.net.ClientHandler;
import io.github.aoremake.server.net.ClientsMonitor;
import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.MapSize;
import io.github.aoremake.server.world.World;
import io.github.aoremake.shared.model.Direction;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;
import io.github.aoremake.shared.protocol.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;

class GameLoopTest {
    private static final Position SPAWN = new Position(5, 5);

    private final ClientsMonitor clients = mock(ClientsMonitor.class);
    private final Game game = new Game(new World(new GameMap(new MapSize(10, 10), SPAWN)));
    private final GameLoop loop = new GameLoop(clients, game);

    @Test
    void newClientReceivesItsWelcome() {
        // arrange
        PlayerId id = new PlayerId(1);
        ClientHandler client = aliveClient(id);
        when(clients.snapshot()).thenReturn(List.of(client));

        // act
        loop.tick();

        // assert
        verify(client).send(new WelcomeEvent(id, new Pose(SPAWN, Direction.DOWN)));
    }

    @Test
    void newClientReceivesAPlayerSpawnedEventForEachExistingPlayer() {
        // arrange
        PlayerId existingId = new PlayerId(1);
        ClientHandler existing = aliveClient(existingId);
        when(clients.snapshot()).thenReturn(List.of(existing));
        loop.tick();

        ClientHandler newClient = aliveClient(new PlayerId(2));
        when(clients.snapshot()).thenReturn(List.of(existing, newClient));

        // act
        loop.tick();

        // assert
        verify(newClient).send(new PlayerSpawnedEvent(existingId, new Pose(SPAWN, Direction.DOWN)));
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
        verify(clients, never()).broadcast(any(PlayerLeftEvent.class));
    }

    @Test
    void otherPlayersAreToldAboutTheNewOne() {
        // arrange
        PlayerId id = new PlayerId(1);
        ClientHandler newClient = aliveClient(id);
        when(clients.snapshot()).thenReturn(List.of(newClient));

        // act
        loop.tick();

        // assert
        verify(clients).broadcastExcept(id, new PlayerSpawnedEvent(id, new Pose(SPAWN, Direction.DOWN)));
    }

    @Test
    void moveCommandIsBroadcastAsPlayerMovedEvent() {
        // arrange
        PlayerId id = new PlayerId(1);
        ClientHandler client = aliveClient(id);
        when(client.tryReceive())
            .thenReturn(Optional.of(new MoveCommand(Direction.RIGHT)))
            .thenReturn(Optional.empty());
        when(clients.snapshot()).thenReturn(List.of(client));

        // act
        loop.tick();

        // assert
        verify(clients).broadcast(
            new PlayerMovedEvent(id, new Pose(SPAWN.adjacent(Direction.RIGHT), Direction.RIGHT)));
    }

    @Test
    void playerLeftEventIsBroadcastWhenAClientDisappearsFromTheSnapshot() {
        // arrange
        PlayerId id = new PlayerId(1);
        ClientHandler client = aliveClient(id);
        when(clients.snapshot()).thenReturn(List.of(client));
        loop.tick();
        when(clients.snapshot()).thenReturn(List.of()); // el cliente se va

        // act
        loop.tick(); // "descubre" que el cliente se fue

        // assert
        verify(clients).broadcast(new PlayerLeftEvent(id));
    }

    @Test
    void playerLeftEventIsBroadcastWhenAClientIsNoLongerAlive() {
        // arrange
        PlayerId id = new PlayerId(1);
        ClientHandler client = aliveClient(id);
        when(clients.snapshot()).thenReturn(List.of(client));
        loop.tick();
        when(client.isAlive()).thenReturn(false);

        // act
        loop.tick();

        // assert
        verify(clients).broadcast(new PlayerLeftEvent(id));
    }

    @Test
    void aClientThatCannotSpawnIsDisconnectedAndTheOthersStillPlay() {
        // arrange
        ClientsMonitor clients = mock(ClientsMonitor.class);
        Position onlyTile = new Position(0, 0);
        GameLoop tinyLoop = new GameLoop(clients, new Game(new World(new GameMap(new MapSize(1, 1), onlyTile))));
        ClientHandler first = aliveClient(new PlayerId(1));
        ClientHandler second = aliveClient(new PlayerId(2));
        when(clients.snapshot()).thenReturn(List.of(first, second));

        // act
        tinyLoop.tick();

        // assert
        verify(first).send(new WelcomeEvent(new PlayerId(1), new Pose(onlyTile, Direction.DOWN)));
        verify(second).stop();
        verify(second, never()).send(any());
    }

    @Test
    void aMoveWhileWalkingHappensOnceTheStepFinishes() {
        // arrange
        ClientHandler client = aliveClient(new PlayerId(1));
        when(clients.snapshot()).thenReturn(List.of(client));
        receives(client, new MoveCommand(Direction.RIGHT));
        loop.tick();
        receives(client, new MoveCommand(Direction.RIGHT));
        loop.tick();
        verify(clients, times(1)).broadcast(any(PlayerMovedEvent.class));

        // act
        loop.tick();
        loop.tick();
        loop.tick();

        // assert
        verify(clients, times(2)).broadcast(any(PlayerMovedEvent.class));
    }

    @Test
    void aPlayerCanMoveAgainOnceTheStepFinishes() {
        // arrange
        ClientHandler client = aliveClient(new PlayerId(1));
        when(clients.snapshot()).thenReturn(List.of(client));
        receives(client, new MoveCommand(Direction.RIGHT));
        loop.tick();
        loop.tick();
        loop.tick();
        loop.tick();
        receives(client, new MoveCommand(Direction.RIGHT));

        // act
        loop.tick();

        // assert
        verify(clients, times(2)).broadcast(any(PlayerMovedEvent.class));
    }

    private ClientHandler aliveClient(PlayerId id) {
        ClientHandler client = mock(ClientHandler.class);
        when(client.playerId()).thenReturn(id);
        when(client.isAlive()).thenReturn(true);
        return client;
    }

    private void receives(ClientHandler client, ClientCommand command) {
        when(client.tryReceive())
            .thenReturn(Optional.of(command))
            .thenReturn(Optional.empty());
    }
}
