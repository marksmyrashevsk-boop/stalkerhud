package com.example.stalkerhud;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = StalkerHudMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ForgeBusEvents {
    // Ховаємо ванільні серця, броню, голод і повітря
    @SubscribeEvent
    public static void hideVanilla(RenderGuiOverlayEvent.Pre event) {
        var id = event.getOverlay();
        if (id == VanillaGuiOverlay.PLAYER_HEALTH.type()
                || id == VanillaGuiOverlay.ARMOR_LEVEL.type()
                || id == VanillaGuiOverlay.FOOD_LEVEL.type()
                || id == VanillaGuiOverlay.AIR_LEVEL.type()) {
            event.setCanceled(true);
        }
    }
}
