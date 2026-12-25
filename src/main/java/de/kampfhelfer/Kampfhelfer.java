package de.kampfhelfer;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class Kampfhelfer implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping invsee = taste("key.kampfhelfer.invsee", GLFW.GLFW_KEY_V);
        KeyMapping menu = taste("key.kampfhelfer.menu", GLFW.GLFW_KEY_K);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean druck = false;
            while (invsee.consumeClick()) druck = true; // ein Befehl pro Tastendruck
            if (druck && mc.player != null) invsee(mc);
            while (menu.consumeClick()) mc.setScreen(new MenuScreen());
        });
    }

    private static KeyMapping taste(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyMapping(name, InputConstants.Type.KEYSYM, key, KeyMapping.Category.MISC));
    }

    private static void invsee(Minecraft mc) {
        Config c = Config.INSTANZ;
        Vec3 auge = mc.player.getEyePosition();
        Vec3 ende = auge.add(mc.player.getViewVector(1.0f).scale(c.radius));
        Player ziel = null;
        double beste = Double.MAX_VALUE;

        for (Player p : mc.level.players()) {
            String name = p.getScoreboardName();
            if (p == mc.player || !name.matches("[A-Za-z0-9_]{1,16}")) continue;
            if (mc.getConnection().getPlayerInfo(p.getUUID()) == null) continue; // keine NPCs
            if (c.unsichtbareIgnorieren && p.isInvisible()) continue;
            if (c.ausgeschlossen.contains(name.toLowerCase())) continue;
            if (!mc.player.hasLineOfSight(p)) continue;

            double abstand = mc.player.distanceTo(p);
            if (abstand > c.radius) continue;
            if (!c.naechsterSpieler && p.getBoundingBox().inflate(0.3).clip(auge, ende).isEmpty()) continue;
            if (abstand < beste) {
                beste = abstand;
                ziel = p;
            }
        }

        if (ziel == null) {
            mc.player.displayClientMessage(Component.literal("Kein Spieler gefunden"), true);
        } else {
            mc.player.connection.sendCommand("invsee " + ziel.getScoreboardName());
        }
    }
}
