package com.muayfight.client;

import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** โมเดลผู้เล่นแบบมีข้อต่อ: ศอก เข่า เอว (แต่ละส่วนแบ่งเป็นบน + ลูกชื่อ "lower") */
public class FightPlayerModel extends PlayerModel<AbstractClientPlayer> {
    static final String LOWER = "lower";

    public FightPlayerModel(boolean slim) {
        super(createRoot(slim), slim);
    }

    private static ModelPart createRoot(boolean slim) {
        MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, slim);
        PartDefinition root = mesh.getRoot();
        float w = slim ? 3 : 4;
        float armY = slim ? 2.5F : 2F;
        float rx = slim ? -2 : -3;

        split(root, "body", PartPose.offset(0, 0, 0), -4, 0, 8, 6, 6, 16, 16, 0);
        split(root, "jacket", PartPose.offset(0, 0, 0), -4, 0, 8, 6, 6, 16, 32, 0.25F);
        split(root, "right_arm", PartPose.offset(-5, armY, 0), rx, -2, w, 6, 6, 40, 16, 0);
        split(root, "right_sleeve", PartPose.offset(-5, armY, 0), rx, -2, w, 6, 6, 40, 32, 0.25F);
        split(root, "left_arm", PartPose.offset(5, armY, 0), -1, -2, w, 6, 6, 32, 48, 0);
        split(root, "left_sleeve", PartPose.offset(5, armY, 0), -1, -2, w, 6, 6, 48, 48, 0.25F);
        split(root, "right_leg", PartPose.offset(-1.9F, 12, 0), -2, 0, 4, 6, 6, 0, 16, 0);
        split(root, "right_pants", PartPose.offset(-1.9F, 12, 0), -2, 0, 4, 6, 6, 0, 32, 0.25F);
        split(root, "left_leg", PartPose.offset(1.9F, 12, 0), -2, 0, 4, 6, 6, 16, 48, 0);
        split(root, "left_pants", PartPose.offset(1.9F, 12, 0), -2, 0, 4, 6, 6, 0, 48, 0.25F);
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    /** ท่อนบนสูง upper, ท่อนล่างสูง lower โดยใช้สกินส่วนล่าง (v + upper) */
    private static void split(PartDefinition root, String name, PartPose pose, float x, float top, float width,
                              int upper, int lower, int u, int v, float inflate) {
        PartDefinition part = root.addOrReplaceChild(name, CubeListBuilder.create().texOffs(u, v)
                .addBox(x, top, -2, width, upper, 4, new CubeDeformation(inflate)), pose);
        part.addOrReplaceChild(LOWER, CubeListBuilder.create().texOffs(u, v + upper)
                .addBox(x, -0.5F, -2, width, lower + 0.5F, 4, new CubeDeformation(inflate + 0.01F)),
                PartPose.offset(0, top + upper, 0));
    }

    @Override
    public void setupAnim(AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                          float ageInTicks, float netHeadYaw, float headPitch) {
        // โมเดลใช้ร่วมกันทุกคน จึงต้องรีเซ็ตค่าที่ vanilla ไม่รีเซ็ตเอง
        rightLeg.x = -1.9F;
        leftLeg.x = 1.9F;
        rightLeg.zRot = 0;
        leftLeg.zRot = 0;
        body.zRot = 0;
        ModelPart waist = body.getChild(LOWER);
        ModelPart rElbow = rightArm.getChild(LOWER), lElbow = leftArm.getChild(LOWER);
        ModelPart rKnee = rightLeg.getChild(LOWER), lKnee = leftLeg.getChild(LOWER);
        for (ModelPart joint : new ModelPart[]{waist, rElbow, lElbow, rKnee, lKnee}) {
            joint.xRot = 0;
            joint.yRot = 0;
            joint.zRot = 0;
            joint.yScale = 1;
        }
        super.setupAnim(player, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

        FightAnimator.Sample s = ageInTicks <= 0 ? null : FightAnimator.sample(player, ageInTicks - player.tickCount);
        if (s != null) apply(s, limbSwing, limbSwingAmount, waist, rElbow, lElbow, rKnee, lKnee);

        hat.copyFrom(head);
        jacket.copyFrom(body);
        rightSleeve.copyFrom(rightArm);
        leftSleeve.copyFrom(leftArm);
        rightPants.copyFrom(rightLeg);
        leftPants.copyFrom(leftLeg);
        jacket.getChild(LOWER).copyFrom(waist);
        rightSleeve.getChild(LOWER).copyFrom(rElbow);
        leftSleeve.getChild(LOWER).copyFrom(lElbow);
        rightPants.getChild(LOWER).copyFrom(rKnee);
        leftPants.getChild(LOWER).copyFrom(lKnee);
        jacket.getChild(LOWER).yScale = waist.yScale;
        rightSleeve.getChild(LOWER).yScale = rElbow.yScale;
        leftSleeve.getChild(LOWER).yScale = lElbow.yScale;
        rightPants.getChild(LOWER).yScale = rKnee.yScale;
        leftPants.getChild(LOWER).yScale = lKnee.yScale;
    }

    private void apply(FightAnimator.Sample s, float swing, float amount, ModelPart waist,
                       ModelPart rElbow, ModelPart lElbow, ModelPart rKnee, ModelPart lKnee) {
        float[] p = s.pose();
        float w = s.weight();
        float lw = s.legs();
        float rad = Mth.DEG_TO_RAD;

        head.yRot += p[Poses.HY] * rad * w;
        body.xRot = Mth.lerp(w, body.xRot, p[Poses.LEAN] * rad);
        body.yRot = Mth.lerp(w, body.yRot, p[Poses.BY] * rad);
        // สะโพกบิดตามอกแค่ครึ่งเดียว ทำให้เอวดูมีข้อต่อ
        waist.yRot = -0.5F * p[Poses.BY] * rad * w;
        waist.xRot = p[Poses.BEND] * rad * w;

        mix(rightArm, p, Poses.RAX, w);
        mix(leftArm, p, Poses.LAX, w);
        rElbow.xRot = -p[Poses.RE] * rad * w;
        lElbow.xRot = -p[Poses.LE] * rad * w;
        rElbow.zRot = p[Poses.REZ] * rad * w;
        lElbow.zRot = p[Poses.LEZ] * rad * w;

        mix(rightLeg, p, Poses.RLX, lw);
        mix(leftLeg, p, Poses.LLX, lw);
        // ตอนเดินให้เข่างอตามจังหวะก้าว
        float step = Math.min(1F, amount) * (w - lw);
        rKnee.xRot = p[Poses.RK] * rad * lw + Math.max(0, Mth.sin(swing * 0.6662F)) * step;
        lKnee.xRot = p[Poses.LK] * rad * lw + Math.max(0, -Mth.sin(swing * 0.6662F)) * step;

        float yaw = body.yRot;
        rightArm.x = -Mth.cos(yaw) * 5;
        rightArm.z = Mth.sin(yaw) * 5;
        leftArm.x = Mth.cos(yaw) * 5;
        leftArm.z = -Mth.sin(yaw) * 5;

        // ไหล่ขยับตามอกที่โน้มไปข้างหน้า
        float shoulder = 2 * Mth.sin(p[Poses.LEAN] * rad) * w;
        rightArm.z += shoulder;
        leftArm.z += shoulder;

        // หาตำแหน่งสะโพกจากอก + เอว แล้วย้ายขาไปต่อตรงนั้น
        Quaternionf chest = new Quaternionf().rotationZYX(body.zRot, body.yRot, body.xRot);
        Quaternionf hips = new Quaternionf(chest)
                .mul(new Quaternionf().rotationZYX(waist.zRot, waist.yRot, waist.xRot));
        Vector3f center = new Vector3f(0, 6, 0).rotate(chest)
                .add(new Vector3f(0, 6, 0).rotate(hips))
                .add(body.x, body.y, body.z);
        Vector3f side = new Vector3f(1.9F, 0, 0).rotate(hips);
        place(rightLeg, center.x - side.x, center.y - side.y, center.z - side.z, w);
        place(leftLeg, center.x + side.x, center.y + side.y, center.z + side.z, w);

        // ยืดท่อนล่าง และดันไหล่/สะโพกไปข้างหน้า
        rElbow.yScale = 1 + 0.9F * p[Poses.SRA] * w;
        lElbow.yScale = 1 + 0.9F * p[Poses.SLA] * w;
        rKnee.yScale = 1 + 0.75F * p[Poses.SRL] * w;
        lKnee.yScale = 1 + 0.75F * p[Poses.SLL] * w;
        rightArm.z -= 2.5F * p[Poses.SRA] * w;
        leftArm.z -= 2.5F * p[Poses.SLA] * w;
        rightLeg.z -= 1.5F * p[Poses.SRL] * w;
        leftLeg.z -= 1.5F * p[Poses.SLL] * w;
    }

    private static void place(ModelPart leg, float x, float y, float z, float w) {
        leg.x = Mth.lerp(w, leg.x, x);
        leg.y = Mth.lerp(w, leg.y, y);
        leg.z = Mth.lerp(w, leg.z, z);
    }

    private static void mix(ModelPart part, float[] p, int i, float w) {
        part.xRot = Mth.lerp(w, part.xRot, p[i] * Mth.DEG_TO_RAD);
        part.yRot = Mth.lerp(w, part.yRot, p[i + 1] * Mth.DEG_TO_RAD);
        part.zRot = Mth.lerp(w, part.zRot, p[i + 2] * Mth.DEG_TO_RAD);
    }
}
