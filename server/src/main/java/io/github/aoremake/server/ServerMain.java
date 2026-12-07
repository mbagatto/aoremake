package io.github.aoremake.server;

import io.github.aoremake.server.map.TmxMapReader;
import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.World;
import io.github.aoremake.shared.model.Position;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ServerMain {

    public static void main(String[] args) throws IOException {
        if (args.length != 1) {
            System.err.println("Uso: ServerMain <ruta del mapa .tmx>");
            System.exit(1);
        }

        String tmxContent = Files.readString(Path.of(args[0]));
        GameMap map = new TmxMapReader().read(tmxContent);
        World world = new World(map, new Position(5, 5));
        System.out.println("Servidor iniciado con el mapa: " + args[0]);
    }
}
