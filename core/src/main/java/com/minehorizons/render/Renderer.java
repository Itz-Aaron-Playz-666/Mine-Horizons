package com.minehorizons.render;

import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.PerspectiveCamera;

public interface Renderer {
    void create();
    void render(PerspectiveCamera camera, Environment env, float delta);
    void resize(int width, int height);
    void dispose();
}