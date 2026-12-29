package com.muayfight;

import net.minecraft.world.entity.player.Player;

public class Knuckle {
    public static final String KEY = "muayfight_knuckle";
    public static final int NONE = 0, GOLDEN = 1, SILVER = 2;

    public static int get(Player player) {
        return player.getPersistentData().getInt(KEY);
    }

    public static void set(Player player, int type) {
        player.getPersistentData().putInt(KEY, type);
    }
}
