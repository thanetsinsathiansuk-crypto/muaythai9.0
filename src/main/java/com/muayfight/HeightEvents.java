package com.muayfight;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MuayFight.ID)
public class HeightEvents {
    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("muaythai")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("height")
                        .then(Commands.argument("player", EntityArgument.players())
                                .then(Commands.argument("number", FloatArgumentType.floatArg(1F, 20F))
                                        .executes(HeightEvents::run))))
                .then(Commands.literal("strikespeed")
                        .then(Commands.argument("player", EntityArgument.players())
                                .then(Commands.argument("number", FloatArgumentType.floatArg(1F, 5F))
                                        .executes(HeightEvents::speed))))
                .then(Commands.literal("durability")
                        .then(Commands.argument("player", EntityArgument.players())
                                .then(Commands.argument("number", IntegerArgumentType.integer(1, 100))
                                        .executes(HeightEvents::durability))))
                .then(Commands.literal("knuckle")
                        .then(knuckleArg("golden", Knuckle.GOLDEN))
                        .then(knuckleArg("silver", Knuckle.SILVER))
                        .then(knuckleArg("none", Knuckle.NONE))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> knuckleArg(String name, int type) {
        return Commands.literal(name).then(Commands.argument("player", EntityArgument.players())
                .executes(ctx -> {
                    int count = 0;
                    for (ServerPlayer player : EntityArgument.getPlayers(ctx, "player")) {
                        Knuckle.set(player, type);
                        Network.sendHeight(player);
                        count++;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("Knuckle = " + name), true);
                    return count;
                }));
    }

    private static int run(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        float number = FloatArgumentType.getFloat(ctx, "number");
        // 1.8 = กลับเป็นตัวปกติ
        float height = Math.abs(number - Height.NORMAL) < 0.01F ? 0F : number;
        int count = 0;
        for (ServerPlayer player : EntityArgument.getPlayers(ctx, "player")) {
            Height.set(player, height);
            Network.sendHeight(player);
            count++;
        }
        final int total = count;
        ctx.getSource().sendSuccess(() -> Component.literal("Height = " + number + " blocks (" + total + " player)"), true);
        return count;
    }

    private static int speed(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        float number = FloatArgumentType.getFloat(ctx, "number");
        int count = 0;
        for (ServerPlayer player : EntityArgument.getPlayers(ctx, "player")) {
            player.getPersistentData().putFloat(Stats.SPEED, number);
            count++;
        }
        ctx.getSource().sendSuccess(() -> Component.literal("Strike speed = " + number), true);
        return count;
    }

    private static int durability(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        int number = IntegerArgumentType.getInteger(ctx, "number");
        int count = 0;
        for (ServerPlayer player : EntityArgument.getPlayers(ctx, "player")) {
            player.getPersistentData().putInt(Stats.BARS_MAX, number);
            Stats.setBars(player, number);
            player.setHealth(player.getMaxHealth());
            Network.sendBars(player);
            count++;
        }
        ctx.getSource().sendSuccess(() -> Component.literal("Durability = x" + number), true);
        return count;
    }

    @SubscribeEvent
    public static void onSize(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player player) || Height.get(player) <= 0) return;
        EntityDimensions size = event.getNewSize();
        float eye = event.getNewEyeHeight();
        float y = Height.yScale(player);
        event.setNewSize(EntityDimensions.scalable(size.width * Height.widthScale(player), size.height * y));
        event.setNewEyeHeight(eye * y);
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Knuckle.set(event.getEntity(), Knuckle.get(event.getOriginal()));
        float height = Height.get(event.getOriginal());
        if (height > 0) event.getEntity().getPersistentData().putFloat(Height.KEY, height);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        resync(event.getEntity());
    }

    @SubscribeEvent
    public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        resync(event.getEntity());
    }

    @SubscribeEvent
    public static void onDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        resync(event.getEntity());
    }

    @SubscribeEvent
    public static void onTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer watcher && event.getTarget() instanceof ServerPlayer target) {
            Network.sendHeightTo(watcher, target);
        }
    }

    private static void resync(Player player) {
        if (player instanceof ServerPlayer server) {
            server.refreshDimensions();
            Network.sendHeight(server);
        }
    }
}
