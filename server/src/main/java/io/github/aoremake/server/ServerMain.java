package io.github.aoremake.server;

import io.github.aoremake.server.map.TmxMapReader;
import io.github.aoremake.server.world.GameMap;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

public class ServerMain {
    private ServerMain() {}

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.err.println("Uso: ServerMain <mapa.tmx> <puerto>");
            return;
        }
        GameMap map = new TmxMapReader().read(Files.readString(Path.of(args[0])));
        int port = Integer.parseInt(args[1]);

        Server server = new Server(map, port);
        server.start();
        System.out.println("Servidor escuchando...");
        waitForQuit();
        server.stop();
    }

    private static void waitForQuit() throws IOException {
        BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
        String line = console.readLine();
        while (line != null && !line.equals("q")) {
            line = console.readLine();
        }
    }
}
