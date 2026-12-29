package com.muayfight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.muayfight.Knuckle;
import com.muayfight.MuayFight;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** สนับมือ 3 มิติที่นิ้วทั้งสองข้าง */
public class KnuckleLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation GOLD = new ResourceLocation(MuayFight.ID, "textures/entity/knuckle_gold.png");
    private static final ResourceLocation SILVER = new ResourceLocation(MuayFight.ID, "textures/entity/knuckle_silver.png");

    private final ModelPart model = create();

    public KnuckleLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    /** แผ่นสี่เหลี่ยมแบนนูนครอบนิ้ว (ปลายหมัด y = 6, หน้า z = -2) */
    private static ModelPart create() {
        CubeListBuilder c = CubeListBuilder.create();
        box(c, -2.15F, 4.9F, -2.5F, 4.3F, 1.1F, 0.5F);
        box(c, -2.15F, 6.0F, -2.5F, 4.3F, 0.55F, 2.2F);
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("knuckle", c, PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32).bakeRoot();
    }

    private static void box(CubeListBuilder c, float x, float y, float z, float w, float h, float d) {
        c.texOffs(0, 0).addBox(x, y, z, w, h, d);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, AbstractClientPlayer player,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                       float netHeadYaw, float headPitch) {
        int type = Knuckle.get(player);
        if (type == Knuckle.NONE || player.isInvisible()) return;
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(type == Knuckle.GOLDEN ? GOLD : SILVER));
        boolean slim = "slim".equals(player.getModelName());
        draw(pose, vc, light, getParentModel().rightArm, slim ? -0.5F : -1F, slim);
        draw(pose, vc, light, getParentModel().leftArm, slim ? 0.5F : 1F, slim);
    }

    private void draw(PoseStack pose, VertexConsumer vc, int light, ModelPart arm, float center, boolean slim) {
        ModelPart lower = arm.getChild(FightPlayerModel.LOWER);
        pose.pushPose();
        arm.translateAndRotate(pose);
        lower.translateAndRotate(pose);
        // ไม่ให้สนับมือยืดตามแขน แต่เลื่อนไปอยู่ปลายหมัด
        float stretch = lower.yScale;
        pose.scale(1F, 1F / stretch, 1F);
        pose.translate(center / 16F, 6F * (stretch - 1F) / 16F, 0F);
        if (slim) pose.scale(0.8F, 1F, 1F);
        model.render(pose, vc, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
