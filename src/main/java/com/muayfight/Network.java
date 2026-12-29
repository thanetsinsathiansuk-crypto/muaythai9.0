package com.muayfight;

import com.muayfight.client.FightAnimator;
import com.muayfight.client.HealthHud;
import com.muayfight.client.SparkEffects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public class Network {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MuayFight.ID, "main"), () -> "6", "6"::equals, "6"::equals);

    public record Attack() {}

    public record Play(int entityId, int anim, int length) {}

    public record Bars(int bars) {}

    public record Size(int entityId, float height, int knuckle) {}

    public record Dash(int direction) {}

    public record Sparks(double x, double y, double z, int knuckle) {}

    static void register() {
        registerSize();
        registerBars();
        registerExtra();
        CHANNEL.registerMessage(0, Attack.class,
                (msg, buf) -> {},
                buf -> new Attack(),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer player = ctx.get().getSender();
                        if (player != null) ServerCombat.request(player);
                    });
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, Play.class,
                (msg, buf) -> {
                    buf.writeVarInt(msg.entityId());
                    buf.writeVarInt(msg.anim());
                    buf.writeVarInt(msg.length());
                },
                buf -> new Play(buf.readVarInt(), buf.readVarInt(), buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> FightAnimator.play(msg.entityId(), Anim.values()[msg.anim()], msg.length())));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private static void registerSize() {
        CHANNEL.registerMessage(2, Size.class,
                (msg, buf) -> {
                    buf.writeVarInt(msg.entityId());
                    buf.writeFloat(msg.height());
                    buf.writeVarInt(msg.knuckle());
                },
                buf -> new Size(buf.readVarInt(), buf.readFloat(), buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> FightAnimator.setLook(msg.entityId(), msg.height(), msg.knuckle())));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendHeight(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new Size(player.getId(), Height.get(player), Knuckle.get(player)));
    }

    public static void sendHeightTo(ServerPlayer watcher, ServerPlayer target) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> watcher),
                new Size(target.getId(), Height.get(target), Knuckle.get(target)));
    }

    private static void registerBars() {
        CHANNEL.registerMessage(3, Bars.class,
                (msg, buf) -> buf.writeVarInt(msg.bars()),
                buf -> new Bars(buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> HealthHud.set(msg.bars())));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendBars(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Bars(Stats.bars(player)));
    }

    private static void registerExtra() {
        CHANNEL.registerMessage(4, Dash.class,
                (msg, buf) -> buf.writeVarInt(msg.direction()),
                buf -> new Dash(buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> {
                        ServerPlayer player = ctx.get().getSender();
                        if (player != null) ServerCombat.dash(player, msg.direction());
                    });
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(5, Sparks.class,
                (msg, buf) -> {
                    buf.writeDouble(msg.x());
                    buf.writeDouble(msg.y());
                    buf.writeDouble(msg.z());
                    buf.writeVarInt(msg.knuckle());
                },
                buf -> new Sparks(buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt()),
                (msg, ctx) -> {
                    ctx.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> SparkEffects.spawn(msg.x(), msg.y(), msg.z(), msg.knuckle())));
                    ctx.get().setPacketHandled(true);
                },
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void sendDash(int direction) {
        CHANNEL.sendToServer(new Dash(direction));
    }

    /** ส่งให้คนอื่นเห็น (เจ้าตัวเล่นท่าเองแล้ว) */
    public static void sendDashAnim(ServerPlayer player, Anim anim) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player),
                new Play(player.getId(), anim.ordinal(), anim.baseLength));
    }

    public static void sendSparks(LivingEntity target, double y, int knuckle) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> target),
                new Sparks(target.getX(), y, target.getZ(), knuckle));
    }

    public static void sendAttack() {
        CHANNEL.sendToServer(new Attack());
    }

    public static void sendAnim(ServerPlayer player, Anim anim, int length) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> player),
                new Play(player.getId(), anim.ordinal(), length));
    }
}
