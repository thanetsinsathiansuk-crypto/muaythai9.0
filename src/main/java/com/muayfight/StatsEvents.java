package com.muayfight;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** ระบบหลอดเลือด: หัวใจแสดงแถวเดียว หลอดที่เหลือเก็บเป็นตัวเลข */
@Mod.EventBusSubscriber(modid = MuayFight.ID)
public class StatsEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int bars = Stats.bars(player);
        float health = player.getHealth();
        if (bars <= 1 || event.getAmount() < health) return;
        float max = player.getMaxHealth();
        float total = health + (bars - 1) * max - event.getAmount();
        if (total <= 0) return;
        int left = (int) Math.ceil(total / max);
        Stats.setBars(player, left);
        player.setHealth(total - (left - 1) * max);
        event.setAmount(0);
        Network.sendBars(player);
    }

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int bars = Stats.bars(player);
        float max = player.getMaxHealth();
        float over = player.getHealth() + event.getAmount() - max;
        if (bars < 1 || bars >= Stats.maxBars(player) || over <= 0) return;
        Stats.setBars(player, bars + 1);
        player.setHealth(Math.min(max, Math.max(1F, over)));
        event.setAmount(0);
        Network.sendBars(player);
    }

    /** vanilla ไม่ฟื้นเลือดเมื่อหลอดเต็ม จึงเติมหลอดถัดไปให้ที่นี่ */
    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 40 != 0 || !player.isAlive()) return;
        int bars = Stats.bars(player);
        if (bars < 1 || bars >= Stats.maxBars(player) || player.getHealth() < player.getMaxHealth()
                || player.getFoodData().getFoodLevel() < 18
                || !player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION)) return;
        Stats.setBars(player, bars + 1);
        player.setHealth(1F);
        Network.sendBars(player);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Player old = event.getOriginal();
        Player now = event.getEntity();
        float speed = old.getPersistentData().getFloat(Stats.SPEED);
        if (speed > 0) now.getPersistentData().putFloat(Stats.SPEED, speed);
        int max = Stats.maxBars(old);
        if (max > 0) {
            now.getPersistentData().putInt(Stats.BARS_MAX, max);
            Stats.setBars(now, event.isWasDeath() ? max : Stats.bars(old));
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Network.sendBars(player);
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Network.sendBars(player);
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Network.sendBars(player);
    }
}
