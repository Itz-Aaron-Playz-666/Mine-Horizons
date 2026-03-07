package com.minehorizons.settings;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import java.util.ArrayList;
import java.util.List;

public class Settings {
    public enum RendererMode { MODEL_BATCH, CUSTOM_SHADER }

    private static final String PREFS_NAME = "minehorizons_prefs";

    private RendererMode rendererMode = RendererMode.CUSTOM_SHADER;
    private float mouseSensitivity = 1.0f;
    private float masterVolume = 1.0f;
    private boolean vsync = true;
    private boolean showDebug = false;

    private final Preferences prefs;
    private final List<Runnable> changeListeners = new ArrayList<>();

    public Settings() {
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        load();
    }

    public void load() {
        rendererMode = RendererMode.valueOf(prefs.getString("rendererMode", rendererMode.name()));
        mouseSensitivity = prefs.getFloat("mouseSensitivity", mouseSensitivity);
        masterVolume = prefs.getFloat("masterVolume", masterVolume);
        vsync = prefs.getBoolean("vsync", vsync);
        showDebug = prefs.getBoolean("showDebug", showDebug);
    }

    public void save() {
        prefs.putString("rendererMode", rendererMode.name());
        prefs.putFloat("mouseSensitivity", mouseSensitivity);
        prefs.putFloat("masterVolume", masterVolume);
        prefs.putBoolean("vsync", vsync);
        prefs.putBoolean("showDebug", showDebug);
        prefs.flush();
        notifyListeners();
    }

    private void notifyListeners() {
        for (Runnable r : changeListeners) r.run();
    }

    public void addChangeListener(Runnable r) { changeListeners.add(r); }
    public void removeChangeListener(Runnable r) { changeListeners.remove(r); }

    // Getters and setters that mark changes and optionally auto-save
    public RendererMode getRendererMode() { return rendererMode; }
    public void setRendererMode(RendererMode mode) {
        if (mode == null) return;
        this.rendererMode = mode;
        notifyListeners();
    }

    public float getMouseSensitivity() { return mouseSensitivity; }
    public void setMouseSensitivity(float s) {
        mouseSensitivity = Math.max(0.1f, Math.min(10f, s));
        notifyListeners();
    }

    public float getMasterVolume() { return masterVolume; }
    public void setMasterVolume(float v) {
        masterVolume = Math.max(0f, Math.min(1f, v));
        notifyListeners();
    }

    public boolean isVsync() { return vsync; }
    public void setVsync(boolean v) { vsync = v; notifyListeners(); }

    public boolean isShowDebug() { return showDebug; }
    public void setShowDebug(boolean d) { showDebug = d; notifyListeners(); }
}
