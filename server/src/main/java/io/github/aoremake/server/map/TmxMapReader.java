package io.github.aoremake.server.map;

import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.InvalidMapException;
import io.github.aoremake.server.world.MapSize;
import io.github.aoremake.shared.model.Position;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;

/*
 * Lee un mapa de Tiled (.tmx): su tamaño, las colisiones
 * y el punto de aparición de la capa "spawn". Rechaza mapas inconsistentes.
 */
public class TmxMapReader {
    private static final ErrorHandler ERROR_HANDLER = new SilentXmlErrorHandler();

    public GameMap read(String tmx) {
        try {
            DocumentBuilder parser = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            parser.setErrorHandler(ERROR_HANDLER);
            Document doc = parser.parse(new InputSource(new StringReader(tmx)));
            Element mapElement = doc.getDocumentElement();
            int width = Integer.parseInt(mapElement.getAttribute("width"));
            int height = Integer.parseInt(mapElement.getAttribute("height"));
            Position spawn = readSpawn(mapElement);
            GameMap map = new GameMap(new MapSize(width, height), spawn);

            NodeList layers = mapElement.getElementsByTagName("layer");
            for (int i = 0; i < layers.getLength(); i++) {
                Element layer = (Element) layers.item(i);
                if (!"collision".equals(layer.getAttribute("name"))) {
                    continue;
                }
                String collisionData = layer.getElementsByTagName("data").item(0).getTextContent();
                blockPositions(map, collisionData, width, height);
            }

            if (!map.isWalkable(spawn)) {
                throw new InvalidMapException("El spawn está fuera del mapa o en un tile bloqueado: " + spawn);
            }

            return map;
        } catch (ParserConfigurationException | IOException | SAXException | NumberFormatException e) {
            throw new InvalidMapException("Mapa inválido: no se pudo leer el archivo .tmx", e);
        }
    }

    private void blockPositions(GameMap map, String collisionData, int width, int height) {
        String[] rows = collisionData.trim().split("\n");
        if (rows.length != height) {
            throw new InvalidMapException("Mapa inválido: se esperaban %d filas en la capa collision, hay %d".formatted(height, rows.length));
        }

        for (int y = 0; y < rows.length; y++) {
            String[] cells = rows[y].trim().split(",");
            if (cells.length != width) {
                throw new InvalidMapException("Mapa inválido: fila %d: se esperaban %d celdas, hay %d".formatted(y, width, cells.length));
            }
            for (int x = 0; x < cells.length; x++) {
                int tile = Integer.parseInt(cells[x].trim());
                if (tile != 0) {
                    map.block(new Position(x, y));
                }
            }
        }
    }

    private Position readSpawn(Element root) {
        int tileWidth = Integer.parseInt(root.getAttribute("tilewidth"));
        int tileHeight = Integer.parseInt(root.getAttribute("tileheight"));
        Element spawn = findSpawnObject(root);
        double x = parseCoordinate(spawn, "x");
        double y = parseCoordinate(spawn, "y");
        return new Position((int) Math.floor(x / tileWidth), (int) Math.floor(y / tileHeight));
    }

    private Element findSpawnObject(Element root) {
        NodeList groups = root.getElementsByTagName("objectgroup");
        for (int i = 0; i < groups.getLength(); i++) {
            Element group = (Element) groups.item(i);
            if ("spawn".equals(group.getAttribute("name"))) {
                NodeList objects = group.getElementsByTagName("object");
                if (objects.getLength() > 0) {
                    return (Element) objects.item(0);
                }
            }
        }
        throw new InvalidMapException("El mapa no tiene un punto de spawn");
    }

    private double parseCoordinate(Element element, String attribute) {
        try {
            return Double.parseDouble(element.getAttribute(attribute));
        } catch (NumberFormatException e) {
            throw new InvalidMapException("Coordenada inválida en el spawn: " + attribute, e);
        }
    }
}
