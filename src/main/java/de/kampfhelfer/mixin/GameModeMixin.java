package de.kampfhelfer.mixin;

import de.kampfhelfer.Config;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public class GameModeMixin {
    // Drop im Inventar: Q über einem Slot oder Item aus dem Fenster ziehen
    @Inject(method = "handleInventoryMouseClick", at = @At("HEAD"), cancellable = true)
    private void kampfhelfer$klick(int fensterId, int slot, int taste, ClickType art, Player player, CallbackInfo ci) {
        boolean qImSlot = art == ClickType.THROW && slot >= 0 && slot < player.containerMenu.slots.size()
                && Config.INSTANZ.istGesperrt(player.containerMenu.getSlot(slot).getItem());
        boolean rausziehen = art == ClickType.PICKUP && slot == -999
                && Config.INSTANZ.istGesperrt(player.containerMenu.getCarried());
        if (qImSlot || rausziehen) ci.cancel();
    }
}
