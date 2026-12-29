package com.muayfight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.muayfight.Anim;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** ออร่าสีขาวครอบขา/หมัด ตามหลังการเคลื่อนที่เล็กน้อย */
public class TrailLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public TrailLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        FightAnimator.Playing playing = FightAnimator.get(player);
        if (playing == null || player.isInvisible()) return;
        float t = playing.elapsed(player, partialTick);
        boolean kick = playing.anim == Anim.ROUND_R && t > 0.5F && t < playing.length + 1;
        boolean fist = playing.anim == Anim.GAZELLE && t > playing.length * 0.44F && t < playing.length * 0.9F;
        boolean jaw = playing.anim == Anim.JAW && t > playing.length * 0.3F && t < playing.length * 0.9F;
        if (!kick && !fist && !jaw) return;

        ModelPart part = kick ? getParentModel().rightLeg : getParentModel().leftArm;
        ModelPart lower = part.getChild(FightPlayerModel.LOWER);
        int channel = kick ? Poses.RLX : Poses.LAX;
        float nowYaw = Poses.sample(playing.anim, t, playing.length)[Poses.YAW];
        float ox = part.xRot, oy = part.yRot, oz = part.zRot;
        float lx = lower.xRot, lz = lower.zRot, ly = lower.yScale;
        VertexConsumer vc = buffer.getBuffer(RenderType.lightning());

        for (int i = 0; i < 4; i++) {
            float past = t - i * playing.length * (kick ? 0.06F : 0.036F);
            float[] p = Poses.sample(playing.anim, past, playing.length);
            if (i > 0) {
                part.xRot = p[channel] * Mth.DEG_TO_RAD;
                part.yRot = p[channel + 1] * Mth.DEG_TO_RAD;
                part.zRot = p[channel + 2] * Mth.DEG_TO_RAD;
                lower.xRot = (kick ? p[Poses.RK] : -p[Poses.LE]) * Mth.DEG_TO_RAD;
                lower.zRot = kick ? 0 : p[Poses.LEZ] * Mth.DEG_TO_RAD;
                lower.yScale = 1 + (kick ? 0.75F * p[Poses.SRL] : 0.9F * p[Poses.SLA]);
            }
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(p[Poses.YAW] - nowYaw));
            part.translateAndRotate(pose);
            float alpha = 0.42F - i * 0.09F;
            if (kick) {
                box(vc, pose.last().pose(), -2.8F, 0, -2.8F, 2.8F, 6, 2.8F, alpha);
                lower.translateAndRotate(pose);
                box(vc, pose.last().pose(), -2.8F, 0, -2.8F, 2.8F, 7, 2.8F, alpha);
            } else {
                if (jaw) {
                    box(vc, pose.last().pose(), -1.7F, -2.6F, -2.7F, 3.7F, 4F, 2.7F, alpha);
                }
                lower.translateAndRotate(pose);
                box(vc, pose.last().pose(), -2.2F, jaw ? 0F : 1.5F, -3.2F, 4.2F, 7.2F, 3.2F, alpha);
            }
            pose.popPose();
        }
        part.xRot = ox;
        part.yRot = oy;
        part.zRot = oz;
        lower.xRot = lx;
        lower.zRot = lz;
        lower.yScale = ly;
    }

    private static void box(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0,
                            float x1, float y1, float z1, float a) {
        float s = 1 / 16F;
        x0 *= s; y0 *= s; z0 *= s; x1 *= s; y1 *= s; z1 *= s;
        float[] p000 = {x0, y0, z0}, p100 = {x1, y0, z0}, p110 = {x1, y1, z0}, p010 = {x0, y1, z0};
        float[] p001 = {x0, y0, z1}, p101 = {x1, y0, z1}, p111 = {x1, y1, z1}, p011 = {x0, y1, z1};
        Glow.quad(vc, m, a, p000, p100, p110, p010);
        Glow.quad(vc, m, a, p001, p101, p111, p011);
        Glow.quad(vc, m, a, p000, p001, p011, p010);
        Glow.quad(vc, m, a, p100, p101, p111, p110);
        Glow.quad(vc, m, a, p000, p100, p101, p001);
        Glow.quad(vc, m, a, p010, p110, p111, p011);
    }
}
