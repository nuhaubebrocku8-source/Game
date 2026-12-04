package com.pcsim;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import java.util.ArrayList;
import java.util.List;

/** Игровое состояние и простое сохранение через Preferences. */
public class GameState {
    public float money = 1000f;
    public float bitcoin = 0f;
    public float temperature = 22f;
    public boolean gravity = true;
    public boolean hardcore = false;
    public boolean light = true;
    public boolean pcPowered = false;
    public String roomName = "New Scene";
    public String roomType = "Средняя";
    public String installedCpu = "";
    public String installedBoard = "";
    public String installedRam = "";
    public String installedGpu = "";
    public String installedPsu = "";
    public String installedStorage = "";
    public final List<String> inventory = new ArrayList<String>();

    public GameState() { load(); }

    public void save() {
        Preferences p = Gdx.app.getPreferences("pcsim-save-1");
        p.putFloat("money", money).putFloat("bitcoin", bitcoin).putFloat("temperature", temperature);
        p.putBoolean("gravity", gravity).putBoolean("hardcore", hardcore).putBoolean("light", light);
        p.putString("roomName", roomName).putString("roomType", roomType);
        p.putString("cpu", installedCpu).putString("board", installedBoard).putString("ram", installedRam);
        p.putString("gpu", installedGpu).putString("psu", installedPsu).putString("storage", installedStorage);
        p.flush();
    }

    private void load() {
        Preferences p = Gdx.app.getPreferences("pcsim-save-1");
        money = p.getFloat("money", 1000f); bitcoin = p.getFloat("bitcoin", 0f);
        temperature = p.getFloat("temperature", 22f); gravity = p.getBoolean("gravity", true);
        hardcore = p.getBoolean("hardcore", false); light = p.getBoolean("light", true);
        roomName = p.getString("roomName", "New Scene"); roomType = p.getString("roomType", "Средняя");
        installedCpu = p.getString("cpu", ""); installedBoard = p.getString("board", "");
        installedRam = p.getString("ram", ""); installedGpu = p.getString("gpu", "");
        installedPsu = p.getString("psu", ""); installedStorage = p.getString("storage", "");
    }

    public boolean isPcComplete() {
        return !installedCpu.isEmpty() && !installedBoard.isEmpty() && !installedRam.isEmpty()
                && !installedPsu.isEmpty() && !installedStorage.isEmpty();
    }
}
