package com.muayfight;

import net.minecraft.world.entity.player.Player;

/** ความเร็วต่อย/เตะ และจำนวนหลอดเลือดของผู้เล่น */
public class Stats {
    public static final String SPEED = "muayfight_speed";
    public static final String BARS_MAX = "muayfight_bars_max";
    public static final String BARS = "muayfight_bars";

    /** ความเร็วเมื่อยังไม่ใช้คำสั่ง */
    private static final float DEFAULT_SPEED = 2F;

    /** ระดับ 1 = x1, 2 = x2, 3 = x4 (ทุกขั้นคูณสอง) */
    public static float speedFactor(Player player) {
        float level = player.getPersistentData().getFloat(SPEED);
        if (level <= 0) level = DEFAULT_SPEED;
        return (float) Math.pow(2, level - 1);
    }

    /** 0 = ยังไม่ได้ตั้ง */
    public static int maxBars(Player player) {
        return player.getPersistentData().getInt(BARS_MAX);
    }

    public static int bars(Player player) {
        return player.getPersistentData().getInt(BARS);
    }

    public static void setBars(Player player, int bars) {
        player.getPersistentData().putInt(BARS, bars);
    }
}
