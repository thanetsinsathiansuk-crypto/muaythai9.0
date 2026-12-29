package com.muayfight;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.FlyingMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MuayFight.ID)
public class StunEvents {
    private static final String UNTIL = "muayfight_stun_until";
    private static final String PUSH_START = "muayfight_push_start";
    /** ค้างจากมอดเวอร์ชันเก่า */
    private static final String OLD_FROZEN = "muayfight_frozen";

    private static boolean stunned(Object o) {
        if (o instanceof Player p) return p.hasEffect(MuayFight.STUN.get());
        return o instanceof LivingEntity e && e.getPersistentData().getLong(UNTIL) > e.level().getGameTime();
    }

    /** ผู้เล่นใช้ effect, สิ่งมีชีวิตอื่นจับเวลาเอง เพราะตอนแช่แข็ง effect จะไม่นับถอยหลัง */
    static void stun(LivingEntity target, int ticks, Entity source) {
        target.stopUsingItem();
        // ใช้เวลาของ hit ล่าสุดเท่านั้น ไม่ทบ
        if (target instanceof Player) {
            target.removeEffect(MuayFight.STUN.get());
            target.addEffect(new MobEffectInstance(MuayFight.STUN.get(), ticks, 0, false, false, true), source);
        } else {
            target.getPersistentData().putLong(UNTIL, target.level().getGameTime() + ticks);
        }
    }

    /** ให้ตัวที่โดนผลักลอยไปก่อน แล้วค่อยค้าง */
    static void allowPush(LivingEntity target) {
        if (!(target instanceof Player)) {
            target.getPersistentData().putLong(PUSH_START, target.level().getGameTime());
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide || e instanceof Player) return;
        CompoundTag data = e.getPersistentData();
        if (data.getBoolean(OLD_FROZEN) && e instanceof Mob old) {
            old.setNoAi(false);
            data.remove(OLD_FROZEN);
        }
        long until = data.getLong(UNTIL);
        if (until == 0) return;
        long now = e.level().getGameTime();
        if (now >= until) {
            data.remove(UNTIL);
            data.remove(PUSH_START);
            return;
        }
        if (e instanceof Creeper creeper) creeper.setSwellDir(-1);
        if (e instanceof Mob mob) {
            mob.getNavigation().stop();
            mob.setXxa(0);
            mob.setZza(0);
            mob.setSpeed(0);
        }
        if (!e.isAlive()) return; // ให้ท่าตายเล่นตามปกติ
        if (data.contains(PUSH_START)) {
            long age = now - data.getLong(PUSH_START);
            boolean flying = e.isNoGravity() || e instanceof FlyingMob || e.isInWater();
            if (age < 5 || (!flying && !e.onGround() && age < 60)) return;
            data.remove(PUSH_START);
        }
        // ยกเลิก tick ทั้งตัว: ไม่ขยับ ไม่คิด ไม่โจมตี
        event.setCanceled(true);
        e.setDeltaMovement(0, 0, 0);
        if (e.invulnerableTime > 0) e.invulnerableTime--;
        if (e.hurtTime > 0) e.hurtTime--;
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Start event) {
        if (stunned(event.getExplosion().getExploder())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onMelee(LivingAttackEvent event) {
        if (stunned(event.getSource().getEntity())
                && event.getSource().getDirectEntity() == event.getSource().getEntity()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onProjectile(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && !event.loadedFromDisk()
                && event.getEntity() instanceof Projectile p && stunned(p.getOwner())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onTeleport(EntityTeleportEvent.EnderEntity event) {
        if (stunned(event.getEntityLiving())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onUse(LivingEntityUseItemEvent.Start event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onArrow(ArrowLooseEvent event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightItem(PlayerInteractEvent.RightClickItem event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onRightBlock(PlayerInteractEvent.RightClickBlock event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLeftBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (stunned(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityUse(PlayerInteractEvent.EntityInteract event) {
        // ห้ามจุดครีปเปอร์ที่ค้างอยู่
        if (stunned(event.getEntity()) || (event.getTarget() instanceof Creeper && stunned(event.getTarget()))) {
            event.setCanceled(true);
        }
    }
}
