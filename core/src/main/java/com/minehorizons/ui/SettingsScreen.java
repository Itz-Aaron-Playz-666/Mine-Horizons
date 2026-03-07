package com.minehorizons.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.minehorizons.settings.Settings;
import com.minehorizons.MHGame;

public class SettingsScreen {
    private final Stage stage;
    private final Settings settings;
    private final MHGame game;

    public SettingsScreen(MHGame game) {
        this.game = game;
        this.settings = game.getSettings();
        stage = new Stage();
        Skin skin = new Skin(Gdx.files.internal("ui/uiskin.json"));

        Table table = new Table();
        table.setFillParent(true);

        // Renderer mode select
        SelectBox<String> rendererBox = new SelectBox<>(skin);
        rendererBox.setItems("CUSTOM_SHADER", "MODEL_BATCH");
        rendererBox.setSelected(settings.getRendererMode().name());
        rendererBox.addListener(event -> {
            settings.setRendererMode(Settings.RendererMode.valueOf(rendererBox.getSelected()));
            return false;
        });

        // Sensitivity slider
        Slider sensSlider = new Slider(0.1f, 5f, 0.1f, false, skin);
        sensSlider.setValue(settings.getMouseSensitivity());
        sensSlider.addListener(event -> {
            settings.setMouseSensitivity(sensSlider.getValue());
            return false;
        });

        // Volume slider
        Slider volSlider = new Slider(0f, 1f, 0.01f, false, skin);
        volSlider.setValue(settings.getMasterVolume());
        volSlider.addListener(event -> {
            settings.setMasterVolume(volSlider.getValue());
            return false;
        });

        TextButton saveBtn = new TextButton("Save", skin);
        saveBtn.addListener(event -> {
            settings.save();
            return false;
        });

        table.add(new Label("Renderer", skin)).left();
        table.add(rendererBox).row();
        table.add(new Label("Mouse Sensitivity", skin)).left();
        table.add(sensSlider).row();
        table.add(new Label("Master Volume", skin)).left();
        table.add(volSlider).row();
        table.add(saveBtn).colspan(2).center();

        stage.addActor(table);
        Gdx.input.setInputProcessor(stage);
    }

    public void render(float delta) {
        stage.act(delta);
        stage.draw();
    }

    public void dispose() {
        stage.dispose();
    }
}
