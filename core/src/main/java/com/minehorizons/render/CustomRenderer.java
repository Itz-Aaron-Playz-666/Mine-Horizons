package com.minehorizons.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.minehorizons.world.ChunkManager;

public class CustomRenderer implements Renderer {
    private final ChunkManager chunkManager;
    private ShaderProgram shader;
    private Texture atlas;

    public CustomRenderer(ChunkManager chunkManager, Texture atlas) {
        this.chunkManager = chunkManager;
        this.atlas = atlas;
    }

    @Override
    public void create() {
        ShaderProgram.pedantic = false;
        shader = new ShaderProgram(vertexSource(), fragmentSource());
        if (!shader.isCompiled()) throw new RuntimeException(shader.getLog());
    }

    @Override
    public void render(PerspectiveCamera camera, Environment env, float delta) {
        // bind atlas, set uniforms, frustum cull and render chunk meshes
        // chunkManager provides chunk.getMesh() and bounding boxes
        // Implementation omitted for brevity — see earlier CustomRenderer example
    }

    @Override
    public void resize(int width, int height) { /* update projection if needed */ }

    @Override
    public void dispose() {
        if (shader != null) shader.dispose();
        if (atlas != null) atlas.dispose();
    }

    private String vertexSource() { return "..."; }
    private String fragmentSource() { return "..."; }
}
