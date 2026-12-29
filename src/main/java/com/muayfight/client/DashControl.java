package com.muayfight.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.muayfight.Anim;
import com.muayfight.FightItem;
import com.muayfight.MuayFight;
import com.muayfight.Network;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** W/A/S/D + Q = แดช 2 บล็อก คูลดาวน์ 1 วินาที */
@Mod.EventBusSubscriber(modid = MuayFight.ID, value = Dist.CLIENT)
public class DashControl {
    static final KeyMapping KEY = new KeyMapping("key.muayfight.dash", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Q, "key.categories.muayfight");

    private static final double DISTANCE = 2.0;
    private static final int MOVE_TICKS = 2;
    private static final int COOLDOWN = 20;

    private static int cooldown, moving;
    private static Vec3 step = Vec3.ZERO;

    private static boolean holdingItem(LocalPlayer player) {
        return player != null && player.getMainHandItem().getItem() instanceof FightItem;
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (mc.screen != null || !holdingItem(player) || event.getAction() != GLFW.GLFW_PRESS
                || event.getKey() != KEY.getKey().getValue()) return;
        if (cooldown > 0 || player.hasEffect(MuayFight.STUN.get()) || player.isPassenger()
                || FightAnimator.isAttacking(player)) return;

        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        Vec3 left = new Vec3(forward.z, 0, -forward.x);
        int direction;
        Vec3 way;
        if (mc.options.keyUp.isDown()) {
            direction = 0;
            way = forward;
        } else if (mc.options.keyDown.isDown()) {
            direction = 1;
            way = forward.scale(-1);
        } else if (mc.options.keyLeft.isDown()) {
            direction = 2;
            way = left;
        } else if (mc.options.keyRight.isDown()) {
            direction = 3;
            way = left.scale(-1);
        } else {
            return;
        }
        cooldown = COOLDOWN;
        moving = MOVE_TICKS;
        step = way.scale(DISTANCE / MOVE_TICKS);
        Anim anim = Anim.values()[Anim.DASH_F.ordinal() + direction];
        FightAnimator.play(player.getId(), anim, anim.baseLength);
        player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.6F, 1.6F);
        Network.sendDash(direction);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (event.phase == TickEvent.Phase.START) {
            // ถือไอเทมของมอดอยู่: ปุ่ม Q ใช้แดช ไม่ทิ้งของ
            if (holdingItem(player) && mc.options.keyDrop.same(KEY)) {
                while (mc.options.keyDrop.consumeClick()) {
                }
            }
            return;
        }
        if (player == null || mc.isPaused()) return;
        if (cooldown > 0) cooldown--;
        if (moving > 0) {
            moving--;
            player.move(MoverType.SELF, step);
        }
    }
}
