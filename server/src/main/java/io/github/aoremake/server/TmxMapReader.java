package io.github.aoremake.server;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.StringReader;

public class TmxMapReader {
    private void blockPositions(GameMap map, String collisionData) {
        String[] rows = collisionData.trim().split("\n");
        for (int y = 0; y < rows.length; y++) {
            String[] cells = rows[y].trim().split(",");
            for (int x = 0; x < cells.length; x++) {
                int tile = Integer.parseInt(cells[x].trim());
                if (tile != 0) {
                    map.block(new Position(x, y));
                }
            }
        }
    }

    public GameMap read(String tmx){
        try {
            DocumentBuilder parser = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = parser.parse(new InputSource(new StringReader(tmx)));
            Element mapElement = doc.getDocumentElement();
            int width = Integer.parseInt(mapElement.getAttribute("width"));
            int height = Integer.parseInt(mapElement.getAttribute("height"));
            GameMap map = new GameMap(width, height);

            NodeList layers = mapElement.getElementsByTagName("layer");
            for (int i = 0; i < layers.getLength(); i ++) {
                Element layer = (Element) layers.item(i);
                if (!"collision".equals(layer.getAttribute("name"))) { continue; }
                blockPositions(map, layer.getElementsByTagName("data").item(0).getTextContent());
            }

            return map;
        } catch (ParserConfigurationException | IOException | SAXException e) {
            throw new InvalidMapException("Mapa inválido", e);
        }
    }
}
