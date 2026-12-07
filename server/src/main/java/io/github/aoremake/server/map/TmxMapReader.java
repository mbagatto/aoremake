package io.github.aoremake.server.map;

import io.github.aoremake.server.world.GameMap;
import io.github.aoremake.server.world.InvalidMapException;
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

public class TmxMapReader {
    private static final ErrorHandler ERROR_HANDLER = new SilentXmlErrorHandler();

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

    public GameMap read(String tmx) {
        try {
            DocumentBuilder parser = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            parser.setErrorHandler(ERROR_HANDLER);
            Document doc = parser.parse(new InputSource(new StringReader(tmx)));
            Element mapElement = doc.getDocumentElement();
            int width = Integer.parseInt(mapElement.getAttribute("width"));
            int height = Integer.parseInt(mapElement.getAttribute("height"));
            GameMap map = new GameMap(width, height);

            NodeList layers = mapElement.getElementsByTagName("layer");
            for (int i = 0; i < layers.getLength(); i ++) {
                Element layer = (Element) layers.item(i);
                if (!"collision".equals(layer.getAttribute("name"))) { continue; }
                String collisionData = layer.getElementsByTagName("data").item(0).getTextContent();
                blockPositions(map, collisionData, width, height);
            }

            return map;
        } catch (ParserConfigurationException | IOException | SAXException | NumberFormatException e) {
            throw new InvalidMapException("Mapa inválido: no se pudo leer el archivo .tmx", e);
        }
    }
}
