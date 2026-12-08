package io.github.aoremake.render;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import io.github.aoremake.client.world.ClientWorld;
import io.github.aoremake.shared.model.PlayerId;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;

import java.util.Map;

public class WorldRenderer implements Disposable {
    private final ClientWorld world;
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final int tileSize;
    private final int mapHeight;

    public WorldRenderer(ClientWorld world, String mapPath) {
        this.world = world;
        this.map = new TmxMapLoader().load(mapPath);
        this.mapRenderer = new OrthogonalTiledMapRenderer(map);
        this.tileSize = map.getProperties().get("tilewidth", Integer.class);
        this.mapHeight = map.getProperties().get("height", Integer.class);
        map.getLayers().get("collision").setVisible(false);
    }

    public void render() {
        followMe();
        ScreenUtils.clear(0, 0, 0, 1);
        mapRenderer.setView(camera);
        mapRenderer.render();
        drawPlayers();
    }

    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
    }

    @Override
    public void dispose() {
        map.dispose();
        mapRenderer.dispose();
        shapes.dispose();
    }

    private void followMe() {
        if (world.myId() == null) {
            return;
        }
        Position me = world.poseOf(world.myId()).position();
        camera.position.set((me.x() + 0.5f) * tileSize, screenY(me) + tileSize / 2f, 0);
        camera.update();
    }

    private void drawPlayers() {
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (Map.Entry<PlayerId, Pose> player : world.players().entrySet()) {
            boolean isMe = player.getKey().equals(world.myId());
            shapes.setColor(isMe ? Color.GOLD : Color.RED);
            Position position = player.getValue().position();
            shapes.rect(position.x() * tileSize, screenY(position), tileSize, tileSize);
        }
        shapes.end();
    }

    private float screenY(Position position) {
        return (mapHeight - 1 - position.y()) * tileSize;
    }
}
