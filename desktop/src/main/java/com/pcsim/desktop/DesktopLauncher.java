package com.pcsim.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.pcsim.PCSimulatorGame;

/** Запуск игры на ПК. */
public final class DesktopLauncher {
    private DesktopLauncher() { }

    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("PC Simulator — сборка компьютера");
        config.setWindowedMode(1280, 720);
        config.setWindowIcon("icon128.png", "icon64.png", "icon32.png");
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(new PCSimulatorGame(), config);
    }
}
