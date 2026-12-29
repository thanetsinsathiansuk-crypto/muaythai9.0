package com.muayfight;

/** ปรับค่าดาเมจ / สตัน / คูลดาวน์ได้ที่นี่ (หน่วยเวลาเป็น tick) */
public enum Style {
    MUAYTHAI(1.0F, 30, 40, Anim.HOOK_L, Anim.BODY_R, Anim.KICK_L, Anim.TAIL_R),
    JABS(0.5F, 30, 40, Anim.JAB, Anim.JAB, Anim.JAB, Anim.JAB, Anim.JAB),
    ROUNDHOUSE(2.0F, 50, 60, Anim.ROUND_R, Anim.ROUND_R, Anim.ROUND_R, Anim.ROUND_R),
    GAZELLE(6.0F, 0, 60, Anim.GAZELLE),
    KURE(1.0F, 30, 40, Anim.KURE1, Anim.KURE2, Anim.KURE3, Anim.KURE4),
    JAW(3.0F, 40, 60, Anim.JAW),
    TAEKWONDO(1.0F, 30, 40, Anim.TKD1, Anim.TKD2, Anim.TKD3, Anim.TKD4);

    public final float damage;
    public final int stun;
    public final int cooldown;
    public final Anim[] combo;

    Style(float damage, int stun, int cooldown, Anim... combo) {
        this.damage = damage;
        this.stun = stun;
        this.cooldown = cooldown;
        this.combo = combo;
    }
}
