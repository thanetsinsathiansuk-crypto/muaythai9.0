package com.muayfight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.muayfight.MuayFight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/** คลื่นโซนิคบูม 3 มิติ: วงแหวน 3 ชั้นขยายออกตามแนวพุ่ง */
@Mod.EventBusSubscriber(modid = MuayFight.ID, value = Dist.CLIENT)
public class SonicBoom {
    private static final int LIFE = 12;

    private static final class Boom {
        Vec3 pos, dir;
        int age;
    }

    private static final List<Boom> BOOMS = new ArrayList<>();

    static void spawn(Vec3 pos, Vec3 dir) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Boom b = new Boom();
        b.pos = pos;
        b.dir = dir;
        BOOMS.add(b);
        mc.level.playLocalSound(pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.6F, 1.7F, false);
    }

    static void tick() {
        BOOMS.removeIf(b -> ++b.age > LIFE);
    }

    static void clear() {
        BOOMS.clear();
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BOOMS.isEmpty()) return;
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        PoseStack pose = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = pose.last().pose();
        for (Boom b : BOOMS) {
            float age = b.age + event.getPartialTick();
            Vec3 side = new Vec3(-b.dir.z, 0, b.dir.x);
            Vec3 up = new Vec3(0, 1, 0);
            for (int ring = 0; ring < 3; ring++) {
                float t = (age - ring * 1.5F) / (LIFE - 3F);
                if (t <= 0 || t >= 1) continue;
                Vec3 center = b.pos.add(b.dir.scale(ring * 0.45));
                double radius = 0.25 + (1 - (1 - t) * (1 - t)) * (1.7 - ring * 0.3);
                float alpha = (1 - t) * 0.7F;
                for (int i = 0; i < 28; i++) {
                    double a0 = i * Math.PI * 2 / 28, a1 = (i + 1) * Math.PI * 2 / 28;
                    Glow.quad(vc, m, alpha,
                            point(center, side, up, b.dir, a0, radius, 0),
                            point(center, side, up, b.dir, a1, radius, 0),
                            point(center, side, up, b.dir, a1, radius * 0.72, 0.3),
                            point(center, side, up, b.dir, a0, radius * 0.72, 0.3));
                }
            }
        }
        pose.popPose();
        buffer.endBatch(RenderType.lightning());
    }

    private static float[] point(Vec3 c, Vec3 side, Vec3 up, Vec3 dir, double angle, double r, double depth) {
        Vec3 p = c.add(side.scale(Math.cos(angle) * r)).add(up.scale(Math.sin(angle) * r)).add(dir.scale(depth));
        return new float[]{(float) p.x, (float) p.y, (float) p.z};
    }
}
