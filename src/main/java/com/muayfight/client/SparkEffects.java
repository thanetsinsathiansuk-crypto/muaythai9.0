package com.muayfight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.muayfight.Knuckle;
import com.muayfight.MuayFight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** สะเก็ดไฟสีทอง/เงิน พุ่งออกจากเป้าแล้วตกลง */
@Mod.EventBusSubscriber(modid = MuayFight.ID, value = Dist.CLIENT)
public class SparkEffects {
    private static final class Spark {
        Vec3 pos, velocity;
        int age, life;
        boolean golden;
    }

    private static final List<Spark> SPARKS = new ArrayList<>();
    private static final Random RANDOM = new Random();

    public static void spawn(double x, double y, double z, int knuckle) {
        for (int i = 0; i < 36 && SPARKS.size() < 600; i++) {
            Spark s = new Spark();
            s.pos = new Vec3(x, y, z);
            double angle = RANDOM.nextDouble() * Math.PI * 2;
            double speed = 0.15 + RANDOM.nextDouble() * 0.3;
            s.velocity = new Vec3(Math.cos(angle) * speed, RANDOM.nextDouble() * 0.4 - 0.05, Math.sin(angle) * speed);
            s.life = 6 + RANDOM.nextInt(8);
            s.golden = knuckle == Knuckle.GOLDEN;
            SPARKS.add(s);
        }
    }

    static void tick() {
        SPARKS.removeIf(s -> {
            s.pos = s.pos.add(s.velocity);
            s.velocity = new Vec3(s.velocity.x * 0.85, s.velocity.y - 0.05, s.velocity.z * 0.85);
            return ++s.age > s.life;
        });
    }

    static void clear() {
        SPARKS.clear();
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SPARKS.isEmpty()) return;
        MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());
        PoseStack pose = event.getPoseStack();
        Vec3 cam = event.getCamera().getPosition();
        pose.pushPose();
        pose.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = pose.last().pose();
        for (Spark s : SPARKS) {
            Vec3 head = s.pos.add(s.velocity.scale(event.getPartialTick()));
            Vec3 tail = head.subtract(s.velocity.scale(0.9));
            Vec3 side = s.velocity.cross(cam.subtract(head)).normalize().scale(0.018);
            float alpha = 1F - (float) s.age / (s.life + 1);
            float g = s.golden ? 0.72F : 0.88F;
            float b = s.golden ? 0.12F : 0.97F;
            float r = s.golden ? 1.0F : 0.85F;
            Glow.quad(vc, m, r, g, b, alpha, point(head.add(side)), point(head.subtract(side)),
                    point(tail.subtract(side)), point(tail.add(side)));
        }
        pose.popPose();
        buffer.endBatch(RenderType.lightning());
    }

    private static float[] point(Vec3 v) {
        return new float[]{(float) v.x, (float) v.y, (float) v.z};
    }
}
