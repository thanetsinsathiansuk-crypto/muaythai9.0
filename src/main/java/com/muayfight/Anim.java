package com.muayfight;

/** เวลาที่ความเร็ว 1 (tick): baseLength = ความยาวท่า, baseHit = จังหวะโดน (20 tick = 1 วินาที) */
public enum Anim {
    HOOK_L(9, 4),
    BODY_R(9, 4),
    KICK_L(11, 5),
    TAIL_R(16, 11),
    JAB(6, 3),
    ROUND_R(12, 6),
    GAZELLE(18, 12),
    KURE1(9, 4),
    KURE2(10, 5),
    KURE3(12, 6),
    KURE4(16, 10),
    DASH_F(8, 1),
    DASH_B(8, 1),
    DASH_L(8, 1),
    DASH_R(8, 1),
    JAW(14, 8),
    TKD1(9, 5),
    TKD2(9, 4),
    TKD3(14, 11),
    TKD4(11, 5);

    public final int baseLength;
    public final int baseHit;

    Anim(int baseLength, int baseHit) {
        this.baseLength = baseLength;
        this.baseHit = baseHit;
    }

    public int length(float factor) {
        return Math.max(2, Math.round(baseLength / factor));
    }

    public int hit(int length) {
        int hit = Math.max(1, Math.min(length, Math.round(baseHit * (float) length / baseLength)));
        // gazelle ต้องโดนหลังพุ่งเสร็จ
        if (this == GAZELLE) hit = Math.max(hit, dashStart(length) + dashTicks(length));
        return hit;
    }

    public static int dashStart(int length) {
        return length / 2;
    }

    public static int dashTicks(int length) {
        return Math.max(1, Math.round(length / 6F));
    }
}
