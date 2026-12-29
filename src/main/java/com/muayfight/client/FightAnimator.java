package com.muayfight.client;

import com.muayfight.Anim;
import com.muayfight.FightItem;
import com.muayfight.Height;
import com.muayfight.Knuckle;
import net.minecraft.world.entity.Pose;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class FightAnimator {
    private static final float BLEND_IN = 2.5F;
    private static final float BLEND_OUT = 5F;

    static final class Playing {
        Anim anim;
        int start;
        int length;
        float[] from;
        float fromWeight;

        float elapsed(Player p, float partial) {
            return p.tickCount + partial - start;
        }
    }

    /** weight = น้ำหนักลำตัว/แขน, legs = น้ำหนักขา (ลดลงตอนเดิน เพื่อให้ขาก้าวได้) */
    record Sample(float[] pose, float weight, float legs) {}

    /** น้ำหนักท่าการ์ดของผู้เล่นแต่ละคน: {ก่อนหน้า, ปัจจุบัน} */
    private static final Map<Integer, float[]> GUARD = new HashMap<>();

    private static final Map<Integer, Playing> PLAYING = new HashMap<>();

    public static void play(int entityId, Anim anim, int length) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(entityId) instanceof Player player)) return;
        Sample current = attack(player, 0);
        Playing p = new Playing();
        p.anim = anim;
        p.length = length;
        p.start = player.tickCount;
        if (current != null) {
            p.from = current.pose();
            p.from[Poses.YAW] = Mth.wrapDegrees(p.from[Poses.YAW]);
            p.fromWeight = current.weight();
        } else {
            p.from = Poses.guard(player.tickCount);
            p.fromWeight = guardWeight(player, 0);
        }
        PLAYING.put(entityId, p);
    }

    static Playing get(Player player) {
        return PLAYING.get(player.getId());
    }

    static Sample attack(Player player, float partial) {
        Playing p = PLAYING.get(player.getId());
        if (p == null) return null;
        float t = Math.max(0, p.elapsed(player, partial));
        float[] pose = Poses.sample(p.anim, t, p.length);
        float weight = 1;
        float blendIn = Mth.clamp(p.length * 0.2F, 0.7F, BLEND_IN);
        if (t < blendIn) {
            float s = smooth(t / blendIn);
            for (int i = 0; i < Poses.SIZE; i++) pose[i] = Mth.lerp(s, p.from[i], pose[i]);
            weight = Mth.lerp(s, p.fromWeight, 1);
        }
        if (t > p.length) {
            pose[Poses.YAW] = Mth.wrapDegrees(pose[Poses.YAW]);
            weight = 1 - smooth((t - p.length) / BLEND_OUT);
        }
        return weight <= 0 ? null : new Sample(pose, weight, weight);
    }

    private static float guardWeight(Player player, float partial) {
        float[] g = GUARD.get(player.getId());
        return g == null ? 0 : Mth.lerp(partial, g[0], g[1]);
    }

    /** รวมท่าโจมตีกับท่าตั้งการ์ด */
    static Sample sample(Player player, float partial) {
        if (player.isPassenger() || (player.getPose() != Pose.STANDING && player.getPose() != Pose.CROUCHING)) return null;
        Sample a = attack(player, partial);
        float g = guardWeight(player, partial);
        float aw = a == null ? 0 : a.weight();
        float rest = (1 - aw) * g;
        float total = aw + rest;
        if (total < 0.001F) return null;
        float walk = Math.min(1F, player.walkAnimation.speed(partial) * 2.5F);
        float[] pose = Poses.guard(player.tickCount + partial);
        if (a != null) {
            float yaw = a.pose()[Poses.YAW];
            for (int i = 0; i < Poses.SIZE; i++) pose[i] = Mth.lerp(aw / total, pose[i], a.pose()[i]);
            pose[Poses.YAW] = yaw * aw / total;
        }
        return new Sample(pose, total, aw + rest * (1 - walk));
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            clear();
            return;
        }
        for (Player player : mc.level.players()) {
            float[] g = GUARD.computeIfAbsent(player.getId(), id -> new float[2]);
            float target = player.getMainHandItem().getItem() instanceof FightItem ? 1F : 0F;
            g[0] = g[1];
            g[1] += (target - g[1]) * 0.35F;
            if (g[1] < 0.01F) g[1] = 0;
        }
        Iterator<Map.Entry<Integer, Playing>> it = PLAYING.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Playing> entry = it.next();
            Entity e = mc.level.getEntity(entry.getKey());
            Playing p = entry.getValue();
            if (!(e instanceof Player player) || player.tickCount - p.start > p.length + BLEND_OUT) {
                it.remove();
                continue;
            }
            int t = player.tickCount - p.start;
            // ให้ลำตัวหันตามกล้องตอนโจมตี
            player.yBodyRot = player.getYRot();
            player.yHeadRot = player.getYRot();
            if (p.anim != Anim.GAZELLE) continue;
            Vec3 dir = Vec3.directionFromRotation(0, player.getYRot());
            int dashStart = Anim.dashStart(p.length);
            int dashTicks = Anim.dashTicks(p.length);
            if (t == dashStart) SonicBoom.spawn(player.position().add(0, 1.1 * Height.yScale(player), 0), dir);
            // พุ่ง 1 บล็อกใน 3 tick (ชนกำแพงได้ตามปกติ)
            if (player == mc.player && t >= dashStart && t < dashStart + dashTicks) {
                player.move(MoverType.SELF, dir.scale(1.0 / dashTicks));
            }
        }
    }

    static boolean isAttacking(Player player) {
        Playing p = PLAYING.get(player.getId());
        return p != null && player.tickCount - p.start <= p.length + 1;
    }

    public static void setLook(int entityId, float height, int knuckle) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getEntity(entityId) instanceof Player player) {
            Height.set(player, height);
            Knuckle.set(player, knuckle);
        }
    }

    static void clear() {
        GUARD.clear();
        PLAYING.clear();
    }
}
