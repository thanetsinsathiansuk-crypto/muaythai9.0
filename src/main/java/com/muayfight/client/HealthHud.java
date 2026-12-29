package com.muayfight.client;

import com.muayfight.MuayFight;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** ตัวอักษร xN ข้างหัวใจ */
@Mod.EventBusSubscriber(modid = MuayFight.ID, value = Dist.CLIENT)
public class HealthHud {
    private static int bars;

    public static void set(int value) {
        bars = value;
    }

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (bars <= 0 || mc.options.hideGui || mc.gameMode == null || !mc.gameMode.canHurtPlayer()
                || event.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) return;
        String text = "x" + bars;
        int x = event.getWindow().getGuiScaledWidth() / 2 - 91 - mc.font.width(text) - 4;
        int y = event.getWindow().getGuiScaledHeight() - 39;
        event.getGuiGraphics().drawString(mc.font, text, x, y, 0xFF5555);
    }
}
