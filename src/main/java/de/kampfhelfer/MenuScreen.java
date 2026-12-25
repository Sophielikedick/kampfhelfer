package de.kampfhelfer;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

public class MenuScreen extends Screen {
    private static final int PRO_SEITE = 6;
    private String suche = "";
    private int seite = 0;
    private final List<Button> zeilen = new ArrayList<>();
    private final List<ItemStack> sichtbar = new ArrayList<>();
    private EditBox spieler;

    public MenuScreen() {
        super(Component.literal("Kampfhelfer"));
    }

    @Override
    protected void init() {
        zeilen.clear();
        int links = width / 2 - 155;
        int rechts = width / 2 + 5;

        EditBox feld = new EditBox(font, links, 30, 150, 18, Component.literal("Item suchen"));
        feld.setHint(Component.literal("Item suchen..."));
        feld.setValue(suche);
        feld.setResponder(s -> { suche = s; seite = 0; liste(); });
        addRenderableWidget(feld);

        knopf(links, 196, 73, "< Zurück", () -> { seite = Math.max(0, seite - 1); liste(); });
        knopf(links + 77, 196, 73, "Weiter >", () -> { seite++; liste(); });

        Config c = Config.INSTANZ;
        knopf(rechts, 30, 30, "-", () -> { c.radius = Math.max(1, c.radius - 1); neu(); });
        knopf(rechts + 120, 30, 30, "+", () -> { c.radius = Math.min(64, c.radius + 1); neu(); });
        knopf(rechts, 54, 150, c.naechsterSpieler ? "Ziel: nächster Spieler" : "Ziel: angeschaut",
                () -> { c.naechsterSpieler = !c.naechsterSpieler; neu(); });
        knopf(rechts, 78, 150, "Unsichtbare ignorieren: " + (c.unsichtbareIgnorieren ? "AN" : "AUS"),
                () -> { c.unsichtbareIgnorieren = !c.unsichtbareIgnorieren; neu(); });

        spieler = new EditBox(font, rechts, 114, 150, 18, Component.literal("Spielername"));
        spieler.setHint(Component.literal("Spielername..."));
        spieler.setMaxLength(16);
        addRenderableWidget(spieler);
        knopf(rechts, 136, 150, "Ausschließen / wieder erlauben", () -> {
            String n = spieler.getValue().trim().toLowerCase();
            if (n.isEmpty()) return;
            if (!c.ausgeschlossen.remove(n)) c.ausgeschlossen.add(n);
            neu();
        });
        knopf(width / 2 - 50, height - 26, 100, "Fertig", this::onClose);
        liste();
    }

    private Button knopf(int x, int y, int breite, String text, Runnable aktion) {
        return addRenderableWidget(Button.builder(Component.literal(text), b -> aktion.run())
                .bounds(x, y, breite, 20).build());
    }

    private void neu() {
        rebuildWidgets();
    }

    private void liste() {
        zeilen.forEach(this::removeWidget);
        zeilen.clear();
        sichtbar.clear();
        String s = suche.toLowerCase();
        List<Item> treffer = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            String name = new ItemStack(item).getHoverName().getString().toLowerCase();
            if (id.contains(s) || name.contains(s)) treffer.add(item);
        }
        // Ausgewählte Items stehen oben
        treffer.sort((a, b) -> Boolean.compare(
                Config.INSTANZ.istGesperrt(new ItemStack(b)), Config.INSTANZ.istGesperrt(new ItemStack(a))));
        seite = Math.min(seite, Math.max(0, (treffer.size() - 1) / PRO_SEITE));

        for (int i = 0; i < PRO_SEITE && seite * PRO_SEITE + i < treffer.size(); i++) {
            ItemStack stack = new ItemStack(treffer.get(seite * PRO_SEITE + i));
            String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
            String text = (Config.INSTANZ.istGesperrt(stack) ? "[X] " : "[ ] ") + stack.getHoverName().getString();
            sichtbar.add(stack);
            zeilen.add(knopf(width / 2 - 135, 54 + i * 23, 130, text, () -> {
                if (!Config.INSTANZ.gesperrt.remove(id)) Config.INSTANZ.gesperrt.add(id);
                liste();
            }));
        }
    }

    @Override
    public void render(GuiGraphics g, int mausX, int mausY, float delta) {
        super.render(g, mausX, mausY, delta);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
        for (int i = 0; i < sichtbar.size(); i++) {
            g.renderItem(sichtbar.get(i), width / 2 - 155, 56 + i * 23);
        }
        int rechts = width / 2 + 5;
        g.drawCenteredString(font, "Radius: " + Config.INSTANZ.radius + " Blöcke", rechts + 75, 36, 0xFFFFFFFF);
        g.drawString(font, "Ausgeschlossen:", rechts, 160, 0xFFFFFFFF);
        String namen = String.join(", ", Config.INSTANZ.ausgeschlossen);
        g.drawWordWrap(font, Component.literal(namen), rechts, 172, 150, 0xFFAAAAAA);
    }

    @Override
    public void onClose() {
        Config.INSTANZ.speichern();
        super.onClose();
    }
}
