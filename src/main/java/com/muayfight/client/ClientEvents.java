package com.muayfight.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.muayfight.FightItem;
import com.muayfight.Height;
import com.muayfight.MuayFight;
import com.muayfight.Network;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = MuayFight.ID, value = Dist.CLIENT)
public class ClientEvents {
    private static boolean attackHeld;
    private static final Set<UUID> PUSHED = new HashSet<>();

    private static boolean stunned() {
        LocalPlayer p = Minecraft.getInstance().player;
        return p != null && p.hasEffect(MuayFight.STUN.get());
    }

    @SubscribeEvent
    public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;
        boolean fighting = event.isAttack() && player.getMainHandItem().getItem() instanceof FightItem;
        if (!fighting && !stunned()) return;
        event.setSwingHand(false);
        event.setCanceled(true);
        if (fighting && !stunned() && !attackHeld) {
            attackHeld = true;
            Network.sendAttack();
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase == TickEvent.Phase.START) {
            if (stunned()) {
                KeyMapping.releaseAll();
                if (mc.screen instanceof AbstractContainerScreen<?>) mc.player.closeContainer();
            }
            return;
        }
        if (!mc.options.keyAttack.isDown()) attackHeld = false;
        if (!mc.isPaused()) {
            FightAnimator.tick();
            SonicBoom.tick();
            SparkEffects.tick();
        }
    }

    @SubscribeEvent
    public static void onMove(MovementInputUpdateEvent event) {
        if (!event.getEntity().hasEffect(MuayFight.STUN.get())) return;
        Input in = event.getInput();
        in.forwardImpulse = 0;
        in.leftImpulse = 0;
        in.up = in.down = in.left = in.right = false;
        in.jumping = false;
        in.shiftKeyDown = false;
    }

    /** ไม่ให้จอซูมตอนเดินช้าลง */
    @SubscribeEvent
    public static void onFov(ComputeFovModifierEvent event) {
        Player p = event.getPlayer();
        if (FightAnimator.isAttacking(p) || p.hasEffect(MuayFight.STUN.get())) event.setNewFovModifier(1.0F);
    }

    /** หมุนตัว / เอนตัว ทั้งโมเดล และยืดความสูง */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderPre(RenderPlayerEvent.Pre event) {
        Player player = event.getEntity();
        FightAnimator.Sample s = FightAnimator.sample(player, event.getPartialTick());
        float height = Height.yScale(player);
        float width = Height.widthScale(player);
        Minecraft mc = Minecraft.getInstance();
        if (player == mc.player && mc.screen instanceof AbstractContainerScreen<?>) height = width = 1F;
        if (s == null && Height.get(player) <= 0) return;
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        PUSHED.add(player.getUUID());
        if (s != null) {
            float[] p = s.pose();
            float w = s.weight();
            float bodyYaw = Mth.rotLerp(event.getPartialTick(), player.yBodyRotO, player.yBodyRot);
            pose.mulPose(Axis.YP.rotationDegrees(-bodyYaw - p[Poses.YAW] * w));
            // ชดเชยสะโพกที่ถอยและยกขึ้นตอนหลังงอ ให้เท้าอยู่ที่พื้น (ลำตัว 12 พิกเซล = 0.7 บล็อก)
            float lean = p[Poses.LEAN] * w * Mth.DEG_TO_RAD;
            double sink = p[Poses.DOWN] * s.legs() + 0.7 * (1 - Mth.cos(lean));
            double forward = p[Poses.FWD] * w + 0.7 * Mth.sin(lean) * 0.85;
            pose.translate(0, 0.75 * height - sink * height, forward * width);
            pose.mulPose(Axis.XP.rotationDegrees(p[Poses.PITCH] * w));
            pose.mulPose(Axis.ZP.rotationDegrees(p[Poses.ROLL] * w));
            pose.translate(0, -0.75 * height, 0);
            pose.mulPose(Axis.YP.rotationDegrees(bodyYaw));
        }
        pose.scale(width, height, width);
    }

    /** ซ่อนป้ายชื่อของตัวที่ปรับความสูง ไม่ให้ตัวอักษรยืด */
    @SubscribeEvent
    public static void onNameTag(RenderNameTagEvent event) {
        if (event.getEntity() instanceof Player p && Height.get(p) > 0) event.setResult(Event.Result.DENY);
    }

    /** ถอยกล้อง F5 ออกตามความสูง */
    @SubscribeEvent
    public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.getInstance();
        Camera camera = event.getCamera();
        if (mc.level == null || mc.options.getCameraType().isFirstPerson()
                || !(camera.getEntity() instanceof Player player)) return;
        float height = Height.yScale(player);
        if (height <= 1F) return;
        double extra = 4.0 * (height - 1);
        Vec3 start = camera.getPosition();
        Vec3 end = start.subtract(new Vec3(camera.getLookVector()).scale(extra));
        BlockHitResult hit = mc.level.clip(new ClipContext(start, end,
                ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (hit.getType() != HitResult.Type.MISS) extra = Math.max(0, hit.getLocation().distanceTo(start) - 0.3);
        CameraMover.back(camera, extra);
    }

    @SubscribeEvent
    public static void onRenderPost(RenderPlayerEvent.Post event) {
        if (PUSHED.remove(event.getEntity().getUUID())) event.getPoseStack().popPose();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        FightAnimator.clear();
        SonicBoom.clear();
        SparkEffects.clear();
        PUSHED.clear();
    }
}
