package de.kampfhelfer;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class Config {
    public Set<String> gesperrt = new HashSet<>();
    public Set<String> ausgeschlossen = new HashSet<>();
    public int radius = 5;
    public boolean unsichtbareIgnorieren = true;
    public boolean naechsterSpieler = false;

    private static final Path DATEI = FabricLoader.getInstance().getConfigDir().resolve("kampfhelfer.json");
    public static Config INSTANZ = laden();

    private static Config laden() {
        try {
            Config c = new Gson().fromJson(Files.readString(DATEI), Config.class);
            if (c != null) return c;
        } catch (Exception ignored) {
        }
        return new Config();
    }

    public void speichern() {
        try {
            Files.writeString(DATEI, new Gson().toJson(this));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Nur die Item-ID zählt: Trim, Verzauberung und Haltbarkeit sind egal
    public boolean istGesperrt(ItemStack stack) {
        return !stack.isEmpty() && gesperrt.contains(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }
}
