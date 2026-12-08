package io.github.aoremake.server;

import io.github.aoremake.server.game.Game;
import io.github.aoremake.server.game.GameLoop;
import io.github.aoremake.server.net.Acceptor;
import io.github.aoremake.server.net.ClientsMonitor;
import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.World;
import io.github.aoremake.shared.model.Position;

import java.io.IOException;
import java.net.ServerSocket;

/*
 * El servidor del juego: dueño del acceptor, el loop del juego y el monitor
 * de clientes que comparten. Sabe arrancarlos y cerrarlos en orden.
 */
public class Server {
    private final static Position SPAWN = new Position(5, 5);

    private final ServerSocket listener;
    private final Acceptor acceptor;
    private final GameLoop loop;

    public Server(GameMap map, int port) throws IOException {
        ClientsMonitor clients = new ClientsMonitor();
        listener = new ServerSocket(port);
        acceptor = new Acceptor(listener, clients);
        loop = new GameLoop(clients, new Game(new World(map, SPAWN)));
    }

    public void start() { acceptor.start(); loop.start(); }

    public void stop() { loop.stop(); loop.join(); acceptor.stop(); acceptor.join(); }

    public int port() { return listener.getLocalPort(); }
}
