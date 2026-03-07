package com.minehorizons;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.minehorizons.render.CustomRenderer;
import com.minehorizons.render.ModelBatchRenderer;
import com.minehorizons.render.Renderer;
import com.minehorizons.settings.Settings;
import com.minehorizons.world.ChunkManager;
import com.badlogic.gdx.graphics.Texture;

public class MHGame extends ApplicationAdapter {
    private PerspectiveCamera camera;
    private Environment environment;
    private ChunkManager chunkManager;
    private Settings settings;
    private Renderer renderer;
    private Texture atlas;

    @Override
    public void create() {
        settings = new Settings();
        camera = new PerspectiveCamera(67, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        camera.position.set(0f, 40f, 80f);
        camera.near = 0.1f; camera.far = 1000f;
        camera.lookAt(0, 0, 0);
        camera.update();

        environment = new Environment();
        chunkManager = new ChunkManager();

        atlas = new Texture(Gdx.files.internal("textures/atlas.png"));

        // create initial renderer based on settings
        createRendererForMode(settings.getRendererMode());

        // listen for settings changes
        settings.addChangeListener(() -> {
            // swap renderer if mode changed
            if (rendererModeMismatch()) {
                swapRenderer();
            }
            // apply sensitivity and volume immediately
            applyInputSettings();
            applyAudioSettings();
        });

        applyInputSettings();
        applyAudioSettings();
    }

    private boolean rendererModeMismatch() {
        if (renderer == null) return true;
        if (settings.getRendererMode() == Settings.RendererMode.MODEL_BATCH && !(renderer instanceof ModelBatchRenderer)) return true;
        if (settings.getRendererMode() == Settings.RendererMode.CUSTOM_SHADER && !(renderer instanceof CustomRenderer)) return true;
        return false;
    }

    private void createRendererForMode(Settings.RendererMode mode) {
        if (renderer != null) { renderer.dispose(); renderer = null; }
        if (mode == Settings.RendererMode.MODEL_BATCH) {
            renderer = new ModelBatchRenderer(chunkManager);
        } else {
            renderer = new CustomRenderer(chunkManager, atlas);
        }
        renderer.create();
    }

    private void swapRenderer() {
        createRendererForMode(settings.getRendererMode());
    }

    private void applyInputSettings() {
        float sens = settings.getMouseSensitivity();
        // Example: your input handler should read this value each frame or be updated here
        // InputHandler.getInstance().setSensitivity(sens);
    }

    private void applyAudioSettings() {
        float vol = settings.getMasterVolume();
        // Example: set global volume on your audio manager
        // AudioManager.getInstance().setMasterVolume(vol);
    }

    @Override
    public void render() {
        float dt = Gdx.graphics.getDeltaTime();
        chunkManager.update(dt);
        renderer.render(camera, environment, dt);
    }

    @Override
    public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
        if (renderer != null) renderer.resize(width, height);
    }

    @Override
    public void dispose() {
        if (renderer != null) renderer.dispose();
        if (atlas != null) atlas.dispose();
        chunkManager.dispose();
    }

    public Settings getSettings() { return settings; }
}
