package dev.customcrosshair;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
    public static final int SLOTS = 5;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean enabled = true;
    public boolean mirror = false;
    public int selected = 0;
    public Crosshair[] slots = new Crosshair[SLOTS];

    public Crosshair current() {
        return slots[selected];
    }

    private static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("customcrosshair.json");
    }

    private void repair() {
        if (slots == null || slots.length != SLOTS) slots = new Crosshair[SLOTS];
        for (int i = 0; i < SLOTS; i++) {
            Crosshair c = slots[i];
            if (c != null && c.pixels != null && c.pixels.length == 21 * 21) {
                // Rysunek z wersji 1.0 (21x21) przenosimy na srodek nowej siatki.
                boolean[] old = c.pixels;
                c.pixels = new boolean[Crosshair.N * Crosshair.N];
                for (int k = 0; k < old.length; k++) c.set(k % 21 + 5, k / 21 + 5, old[k]);
            }
            if (c == null || c.pixels == null || c.pixels.length != Crosshair.N * Crosshair.N) {
                slots[i] = new Crosshair();
                Library.ALL.get(i).apply(slots[i]);
            }
        }
        selected = Math.max(0, Math.min(SLOTS - 1, selected));
    }

    public static Config load() {
        Config c = null;
        try {
            if (Files.exists(path())) c = GSON.fromJson(Files.readString(path()), Config.class);
        } catch (IOException | RuntimeException e) {
            System.err.println("[customcrosshair] Nie mozna wczytac ustawien: " + e);
        }
        if (c == null) c = new Config();
        c.repair();
        return c;
    }

    public void save() {
        try {
            Files.writeString(path(), GSON.toJson(this));
        } catch (IOException e) {
            System.err.println("[customcrosshair] Nie mozna zapisac ustawien: " + e);
        }
    }
}
