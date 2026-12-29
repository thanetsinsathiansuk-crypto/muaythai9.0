package com.muayfight;

import net.minecraft.world.entity.player.Player;

/** ความสูงกำหนดเอง (บล็อก) เก็บใน persistent data, 0 = ปกติ */
public class Height {
    public static final String KEY = "muayfight_height";
    public static final float NORMAL = 1.8F;
    /** ความกว้างเริ่มต้น และอัตราบวมตามความสูง (ยิ่งน้อยยิ่งลีบ) */
    private static final float BASE_WIDTH = 0.85F;
    private static final float WIDEN = 0.3F;

    public static float get(Player player) {
        return player.getPersistentData().getFloat(KEY);
    }

    public static float yScale(Player player) {
        float h = get(player);
        return h > 0 ? h / NORMAL : 1F;
    }

    public static float widthScale(Player player) {
        return get(player) > 0 ? Math.max(0.6F, BASE_WIDTH + (yScale(player) - 1F) * WIDEN) : 1F;
    }

    /** ระยะโจมตี: ปกติ 3, ใช้คำสั่งความสูง = สูง x 2 */
    public static double reach(Player player) {
        float h = get(player);
        return h > 0 ? h * 2.0 : 3.0;
    }

    public static void set(Player player, float height) {
        if (height > 0) player.getPersistentData().putFloat(KEY, height);
        else player.getPersistentData().remove(KEY);
        player.refreshDimensions();
    }
}
