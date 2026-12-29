package com.muayfight;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = MuayFight.ID)
public class ServerCombat {
    private static final int RESET_TICKS = 20;
    private static final UUID SLOW_ID = UUID.fromString("6f1c2b7a-9d34-4c1e-8a52-3f0b7d9e4a11");

    private static final class State {
        Item item;
        Style style;
        int step;
        boolean busy, queued, hitDone;
        long start, idleSince;
        Anim anim;
        int length, hitAt;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    static void request(ServerPlayer player) {
        if (!(player.getMainHandItem().getItem() instanceof FightItem item)) return;
        if (!player.isAlive() || player.isSpectator() || player.hasEffect(MuayFight.STUN.get())) return;
        if (player.getCooldowns().isOnCooldown(item)) return;

        State s = STATES.get(player.getUUID());
        if (s == null || s.item != item) {
            s = new State();
            s.item = item;
            s.style = item.style;
            STATES.put(player.getUUID(), s);
        }
        if (s.busy) {
            if (s.step < s.style.combo.length) s.queued = true;
            return;
        }
        start(player, s);
    }

    private static void start(ServerPlayer player, State s) {
        s.anim = s.style.combo[s.step++];
        s.length = s.anim.length(Stats.speedFactor(player));
        s.hitAt = s.anim.hit(s.length);
        s.busy = true;
        s.queued = false;
        s.hitDone = false;
        s.start = player.serverLevel().getServer().getTickCount();
        slow(player, true);
        Network.sendAnim(player, s.anim, s.length);
    }

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        State s = STATES.get(player.getUUID());
        if (s == null) return;
        long now = player.serverLevel().getServer().getTickCount();

        if (!player.isAlive() || player.hasEffect(MuayFight.STUN.get())
                || player.getMainHandItem().getItem() != s.item) {
            if (s.step >= s.style.combo.length) player.getCooldowns().addCooldown(s.item, s.style.cooldown);
            end(player);
            return;
        }
        if (s.busy) {
            long elapsed = now - s.start;
            player.setSprinting(false);
            if (!s.hitDone && elapsed >= s.hitAt) {
                s.hitDone = true;
                hit(player, s);
            }
            // +1 tick = คูลดาวน์ 0.05 วินาทีระหว่างท่า
            if (elapsed >= s.length + 1) {
                s.busy = false;
                if (s.step >= s.style.combo.length) {
                    player.getCooldowns().addCooldown(s.item, s.style.cooldown);
                    end(player);
                } else if (s.queued) {
                    start(player, s);
                } else {
                    slow(player, false);
                    s.idleSince = now;
                }
            }
        } else if (now - s.idleSince >= RESET_TICKS) {
            end(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) end(player);
    }

    private static void end(ServerPlayer player) {
        slow(player, false);
        STATES.remove(player.getUUID());
    }

    private static void slow(ServerPlayer player, boolean on) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (speed.getModifier(SLOW_ID) != null) speed.removeModifier(SLOW_ID);
        if (on) {
            speed.addTransientModifier(new AttributeModifier(SLOW_ID, "muayfight_slow", -0.8,
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    private static LivingEntity findTarget(ServerPlayer player) {
        Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        double range = Height.reach(player);
        AABB area = player.getBoundingBox().inflate(range + 1);
        for (LivingEntity e : player.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (e == player || !e.isAlive() || e.isSpectator()) continue;
            AABB box = e.getBoundingBox();
            if (box.maxY < player.getY() - 0.5 || box.minY > player.getY() + player.getBbHeight() + 0.4) continue;
            double dx = Math.max(box.minX, Math.min(player.getX(), box.maxX)) - player.getX();
            double dz = Math.max(box.minZ, Math.min(player.getZ(), box.maxZ)) - player.getZ();
            double edge = Math.sqrt(dx * dx + dz * dz);
            if (edge > range) continue;
            Vec3 to = new Vec3(e.getX() - player.getX(), 0, e.getZ() - player.getZ());
            if (edge > 0.8 && to.normalize().dot(look) < 0.5) continue;
            if (!player.hasLineOfSight(e)) continue;
            if (to.lengthSqr() < bestDist) {
                bestDist = to.lengthSqr();
                best = e;
            }
        }
        return best;
    }

    private static void hit(ServerPlayer player, State s) {
        LivingEntity target = findTarget(player);
        if (target == null) return;

        target.invulnerableTime = 0;
        if (!target.hurt(player.damageSources().playerAttack(player), s.style.damage)) return;

        Vec3 dir = Vec3.directionFromRotation(0, player.getYRot());
        boolean gazelle = s.style == Style.GAZELLE;
        boolean knockback = gazelle || s.anim == Anim.TAIL_R || s.anim == Anim.KURE4 || s.anim == Anim.TKD4;
        if (s.style.stun > 0) StunEvents.stun(target, s.style.stun, player);
        if (knockback) {
            StunEvents.allowPush(target);
            push(target, dir, gazelle ? 1.8 : 1.3, gazelle ? 0.5 : 0.45);
        } else {
            target.setDeltaMovement(0, 0, 0);
            target.hurtMarked = true;
        }
        impact(player.serverLevel(), target);
        knuckleImpact(player, target);
    }

    private static void knuckleImpact(ServerPlayer player, LivingEntity target) {
        int knuckle = Knuckle.get(player);
        if (knuckle == Knuckle.NONE) return;
        ServerLevel level = player.serverLevel();
        level.playSound(null, target.getX(), target.getY() + 1, target.getZ(), SoundEvents.ANVIL_PLACE,
                SoundSource.PLAYERS, 0.45F, knuckle == Knuckle.GOLDEN ? 1.5F : 1.85F);
        level.playSound(null, target.getX(), target.getY() + 1, target.getZ(), SoundEvents.SHIELD_BLOCK,
                SoundSource.PLAYERS, 0.8F, 1.3F);
        Network.sendSparks(target, target.getY() + target.getBbHeight() * 0.65, knuckle);
    }

    /** แดชได้เมื่อถือไอเทมของมอด ไม่สตัน ไม่ได้กำลังโจมตี และครบคูลดาวน์ 1 วินาที */
    static void dash(ServerPlayer player, int direction) {
        if (direction < 0 || direction > 3) return;
        if (!(player.getMainHandItem().getItem() instanceof FightItem) || player.hasEffect(MuayFight.STUN.get())) return;
        State s = STATES.get(player.getUUID());
        if (s != null && s.busy) return;
        long now = player.level().getGameTime();
        long last = player.getPersistentData().getLong("muayfight_dash_at");
        if (now - last >= 0 && now - last < 18) return; // เผื่อแลคเล็กน้อย
        player.getPersistentData().putLong("muayfight_dash_at", now);
        Network.sendDashAnim(player, Anim.values()[Anim.DASH_F.ordinal() + direction]);
    }

    private static void push(LivingEntity target, Vec3 dir, double power, double up) {
        double resist = Math.max(0, 1 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        target.setDeltaMovement(dir.x * power * resist, up * resist, dir.z * power * resist);
        target.hurtMarked = true;
    }

    private static void impact(ServerLevel level, LivingEntity target) {
        double x = target.getX();
        double y = target.getY() + target.getBbHeight() * 0.55;
        double z = target.getZ();
        // count = 0 ทำให้ค่าสามตัวหลังเป็นความเร็ว -> อนุภาคพุ่งขึ้น
        for (int i = 0; i < 14; i++) {
            double a = i * Math.PI * 2 / 14;
            level.sendParticles(ParticleTypes.CRIT, x, y, z, 0, Math.cos(a) * 0.35, 0.8, Math.sin(a) * 0.35, 1.0);
            level.sendParticles(ParticleTypes.END_ROD, x, y, z, 0, Math.cos(a) * 0.08, 0.25, Math.sin(a) * 0.08, 1.0);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, x, y, z, 1, 0, 0, 0, 0);
        level.playSound(null, x, y, z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.PLAYERS, 1.0F, 0.9F);
    }
}
