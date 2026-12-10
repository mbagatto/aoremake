package io.github.aoremake.render;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import io.github.aoremake.client.world.AvatarView;
import io.github.aoremake.client.world.ClientWorld;
import io.github.aoremake.client.world.Point;
import io.github.aoremake.render.character.CharacterAssets;
import io.github.aoremake.shared.model.Pose;
import io.github.aoremake.shared.model.Position;


public class WorldRenderer implements Disposable {
    private static final int VIEW_WIDTH_IN_TILES = 17;
    private static final int VIEW_HEIGHT_IN_TILES = 13;

    private final ClientWorld world;
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer mapRenderer;
    private final CharacterAssets characterAssets;
    private final SpriteBatch batch;
    private final OrthographicCamera camera = new OrthographicCamera();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final int tileSize;
    private final int mapWidth;
    private final int mapHeight;
    private final FitViewport viewport;

    public WorldRenderer(ClientWorld world, String mapPath, CharacterAssets characterAssets) {
        this.world = world;
        this.map = new TmxMapLoader().load(mapPath);
        this.mapRenderer = new OrthogonalTiledMapRenderer(map);
        this.characterAssets = characterAssets;
        this.batch = new SpriteBatch();
        this.tileSize = map.getProperties().get("tilewidth", Integer.class);
        this.mapWidth = map.getProperties().get("width", Integer.class);
        this.mapHeight = map.getProperties().get("height", Integer.class);
        this.viewport = new FitViewport(
            VIEW_WIDTH_IN_TILES * tileSize,
            VIEW_HEIGHT_IN_TILES * tileSize,
            camera);
        map.getLayers().get("collision").setVisible(false);
    }

    @Override
    public void dispose() {
        map.dispose();
        mapRenderer.dispose();
        shapes.dispose();
    }

    public void render() {
        followMe();
        ScreenUtils.clear(0, 0, 0, 1);
        viewport.apply();
        mapRenderer.setView(camera);
        mapRenderer.render();
        drawPlayers();
    }

    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    private void followMe() {
        world.myAvatar().ifPresent(this::centerCameraOn);
    }

    private void centerCameraOn(AvatarView me) {
        Vector2 center = toPixels(me.position()).add(tileSize / 2f, tileSize / 2f);
        camera.position.set(
            clampToMap(center.x, viewport.getWorldWidth(), mapWidth * tileSize),
            clampToMap(center.y, viewport.getWorldHeight(), mapHeight * tileSize),
            0);
        camera.update();
    }

    private float clampToMap(float center, float viewSize, float mapSize) {
        if (mapSize <= viewSize) {
            return mapSize / 2f;
        }
        return MathUtils.clamp(center, viewSize / 2f, mapSize - viewSize / 2f);
    }

    private void drawPlayers() {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        for (AvatarView avatar : DepthOrder.backToFront(world.players().values())) {
            Vector2 corner = toPixels(avatar.position());
            characterAssets.mage().draw(batch, avatar.facing(), corner.x, corner.y);
        }
        batch.end();
    }

    private float screenY(float tileY) {
        return (mapHeight - 1 - tileY) * tileSize;
    }

    private Vector2 toPixels(Point point) {
        return new Vector2(point.x() * tileSize, screenY(point.y()));
    }
}
