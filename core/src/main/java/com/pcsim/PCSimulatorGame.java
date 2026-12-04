package com.pcsim;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.Disposable;

/** Основной класс libGDX. Здесь создаются общие ресурсы и начальный экран. */
public class PCSimulatorGame extends Game {
    private AssetManager assets;
    private BitmapFont font;
    private GameState state;

    @Override
    public void create() {
        assets = new AssetManager();
        // Встроенный шрифт — гарантированный fallback для устройств без внешних ресурсов.
        font = new BitmapFont();
        font.getData().setScale(1.15f);
        state = new GameState();
        setScreen(new SimulatorScreen(this));
    }

    public BitmapFont font() { return font; }
    public GameState state() { return state; }
    public AssetManager assets() { return assets; }

    @Override
    public void dispose() {
        if (getScreen() != null) getScreen().dispose();
        font.dispose();
        assets.dispose();
    }
}
