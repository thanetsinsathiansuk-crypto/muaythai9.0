package com.muayfight.client;

import com.muayfight.MuayFight;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;

@Mod.EventBusSubscriber(modid = MuayFight.ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientSetup {
    @SubscribeEvent
    public static void onKeys(RegisterKeyMappingsEvent event) {
        event.register(DashControl.KEY);
    }

    @SubscribeEvent
    public static void onAddLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            Object renderer = event.getSkin(skin);
            if (!(renderer instanceof PlayerRenderer player)) continue;
            boolean slim = skin.equals("slim");
            FightPlayerModel model = new FightPlayerModel(slim);
            replaceModel(player, model);
            player.addLayer(new TrailLayer(player));
            player.addLayer(new KnuckleLayer(player));
        }
    }

    /** หา field ด้วยชนิด จึงไม่ขึ้นกับชื่อที่ถูก obfuscate */
    private static void replaceModel(PlayerRenderer renderer, FightPlayerModel model) {
        for (Field field : LivingEntityRenderer.class.getDeclaredFields()) {
            if (field.getType() == EntityModel.class) {
                try {
                    field.setAccessible(true);
                    field.set(renderer, model);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("muayfight: cannot replace player model", e);
                }
                return;
            }
        }
    }
}
