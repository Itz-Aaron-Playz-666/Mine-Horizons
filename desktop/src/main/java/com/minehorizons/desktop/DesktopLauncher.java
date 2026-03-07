package com.minehorizons.desktop;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.minehorizons.MHGame; // core game class

public class DesktopLauncher {
    public static void main(String[] args) {
        LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        config.title = "Mine Horizons";
        config.width = 1280;
        config.height = 720;
        config.resizable = true;
        new LwjglApplication(new MHGame(), config);
    }
}
