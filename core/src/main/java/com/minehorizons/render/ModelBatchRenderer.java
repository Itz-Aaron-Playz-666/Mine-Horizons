package com.minehorizons.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.utils.CameraInputController;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.minehorizons.world.ChunkManager;

public class ModelBatchRenderer implements Renderer {
    private final ChunkManager chunkManager;
    private ModelBatch modelBatch;
    private CameraInputController camController;

    public ModelBatchRenderer(ChunkManager chunkManager) {
        this.chunkManager = chunkManager;
    }

    @Override
    public void create() {
        modelBatch = new ModelBatch();
    }

    @Override
    public void render(PerspectiveCamera camera, Environment env, float delta) {
        camera.update();
        modelBatch.begin(camera);
        modelBatch.render(chunkManager.getModelInstances(), env);
        modelBatch.end();
    }

    @Override
    public void resize(int width, int height) { /* nothing special */ }

    @Override
    public void dispose() {
        if (modelBatch != null) modelBatch.dispose();
    }
}
