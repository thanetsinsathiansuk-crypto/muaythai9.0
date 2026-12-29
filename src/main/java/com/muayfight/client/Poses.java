package com.muayfight.client;

import com.muayfight.Anim;
import net.minecraft.util.Mth;

import java.util.EnumMap;
import java.util.Map;

/**
 * คีย์เฟรมทั้งหมด (องศา) - แก้ท่าได้ที่นี่
 * RE/LE = งอศอก, REZ/LEZ = งอศอกแนวนอน, RK/LK = งอเข่า, BEND = งอเอว
 */
final class Poses {
    static final int HY = 0, BY = 1, BEND = 2,
            RAX = 3, RAY = 4, RAZ = 5, LAX = 6, LAY = 7, LAZ = 8,
            RE = 9, REZ = 10, LE = 11, LEZ = 12,
            RLX = 13, RLY = 14, RLZ = 15, RK = 16,
            LLX = 17, LLY = 18, LLZ = 19, LK = 20,
            YAW = 21, PITCH = 22, ROLL = 23, DOWN = 24, FWD = 25,
            SRA = 26, SLA = 27, SRL = 28, SLL = 29,
            LEAN = 30, SIZE = 31;

    private record Key(float t, float[] v) {}

    private static final Map<Anim, Key[]> ANIMS = new EnumMap<>(Anim.class);

    /** ท่าตั้งการ์ดมวยไทย: สองมืออยู่ข้างหัว ศอกงอ เท้าซ้ายนำ */
    private static float[] base() {
        float[] v = new float[SIZE];
        v[BY] = 12; v[BEND] = 6;
        v[RAX] = -70; v[RAY] = -6; v[RAZ] = 2; v[RE] = 102;
        v[LAX] = -74; v[LAY] = 6; v[LAZ] = -2; v[LE] = 100;
        v[RLX] = 10; v[RLZ] = 5; v[RK] = 16;
        v[LLX] = -18; v[LLZ] = -5; v[LK] = 20;
        v[DOWN] = 0.035F;
        return v;
    }

    static float[] guard(float age) {
        float[] v = base();
        float breathe = Mth.sin(age * 0.13F);
        v[DOWN] += 0.012F * (1 + breathe);
        v[RE] += 3 * breathe;
        v[LE] -= 3 * breathe;
        v[RK] += 3 * breathe;
        v[LK] += 3 * breathe;
        v[BEND] += 1.5F * breathe;
        return v;
    }

    private static Key k(float t, float... pairs) {
        float[] v = base();
        for (int i = 0; i < pairs.length; i += 2) v[(int) pairs[i]] = pairs[i + 1];
        return new Key(t, v);
    }

    static {
        ANIMS.put(Anim.HOOK_L, new Key[]{
                k(0),
                k(2, LAX, -88, LAY, -52, LAZ, 0, LE, 0, LEZ, 85, BY, -36, HY, 10, BEND, 12, DOWN, 0.08F, ROLL, -6, LK, 30),
                k(3, LAX, -93, LAY, -30, LAZ, 0, LE, 0, LEZ, 78, BY, 2, FWD, 0.15F),
                k(4, LAX, -94, LAY, -4, LAZ, 0, LE, 0, LEZ, 80, BY, 34, FWD, 0.24F, ROLL, 7, LLX, -26, LK, 28, RK, 30),
                k(6, LAX, -90, LAY, 30, LAZ, 0, LE, 0, LEZ, 82, BY, 48, FWD, 0.18F, ROLL, 10),
                k(9)});
        ANIMS.put(Anim.BODY_R, new Key[]{
                k(0),
                k(2, RAX, -30, RAY, 45, RAZ, 20, RE, 30, REZ, -70, BY, 40, BEND, 20, DOWN, 0.14F, ROLL, 9, RK, 42, LK, 38),
                k(3, RAX, -52, RAY, 22, RE, 12, REZ, -74, BY, 5, DOWN, 0.13F),
                k(4, RAX, -62, RAY, -6, RAZ, 0, RE, 8, REZ, -68, BY, -36, BEND, 18, FWD, 0.24F, DOWN, 0.11F, PITCH, 9, ROLL, -7, RK, 34),
                k(6, RAX, -58, RAY, -34, RAZ, 0, RE, 15, REZ, -76, BY, -48, FWD, 0.15F, ROLL, -10),
                k(9)});
        ANIMS.put(Anim.KICK_L, new Key[]{
                k(0),
                k(2, LLX, -52, LLY, -62, LLZ, -18, LK, 115, BY, -22, ROLL, 9, RLX, 0, RK, 24),
                k(4, LLX, -92, LLY, -30, LLZ, 0, LK, 65, BY, 8, ROLL, 19, PITCH, -10, RLX, 0),
                k(5, LLX, -108, LLY, 2, LLZ, 0, LK, 6, BY, 32, ROLL, 25, PITCH, -17, RLX, 0, RK, 12,
                        LAX, 25, LAY, 0, LAZ, -38, LE, 20, RAX, -88, RE, 80, FWD, 0.18F, BEND, -4),
                k(7, LLX, -98, LLY, 36, LLZ, 0, LK, 30, BY, 42, ROLL, 20, PITCH, -10, LAX, 18, LAZ, -26, LE, 35, RK, 14),
                k(9, LLX, -48, LLY, 5, LK, 80, BY, 20, ROLL, 8),
                k(11)});
        ANIMS.put(Anim.TAIL_R, new Key[]{
                k(0),
                k(3, YAW, 55, BY, 36, HY, 28, DOWN, 0.12F, BEND, 18, RK, 40, LK, 42, RE, 70, LE, 70, RAZ, 30, LAZ, -30),
                k(6, YAW, 150, RLX, -12, RLZ, 52, RK, 75, LK, 24, ROLL, -16, PITCH, 8, RAX, -20, RAZ, 70, RE, 45, LAX, -40, LAZ, -58, LE, 50),
                k(9, YAW, 232, RLX, -8, RLZ, 100, RK, 30, LK, 14, ROLL, -29, RAX, -10, RAZ, 88, RE, 20, LAX, -60, LAZ, -40, LE, 70),
                k(11, YAW, 285, RLX, -14, RLZ, 110, RK, 4, LK, 12, ROLL, -33, BY, -20, RAX, 10, RAZ, 70, RE, 15),
                k(13.5F, YAW, 335, RLX, -12, RLZ, 55, RK, 70, ROLL, -14, BY, -12, LK, 26),
                k(16, YAW, 360)});
        ANIMS.put(Anim.JAB, new Key[]{
                k(0),
                k(1, LAX, -68, LAY, 12, LE, 118, BY, -8, BEND, 10),
                k(2, LAX, -88, LAY, 9, LAZ, -3, LE, 45, BY, 18, FWD, 0.15F),
                k(3, LAX, -93, LAY, 8, LAZ, 0, LE, 0, BY, 30, FWD, 0.27F, PITCH, 8, BEND, 9, LLX, -28, LK, 30, RLX, 20, RK, 12),
                k(4, LAX, -86, LAY, 8, LE, 35, BY, 22, FWD, 0.18F, PITCH, 5),
                k(6)});
        ANIMS.put(Anim.ROUND_R, new Key[]{
                k(0),
                k(3, RLX, -55, RLY, 62, RLZ, 20, RK, 118, BY, 24, ROLL, -10, LLX, 0, LLY, -20, LK, 26),
                k(5, RLX, -94, RLY, 28, RLZ, 0, RK, 65, BY, -8, ROLL, -20, PITCH, -11, LLX, 0, LLY, -34),
                k(6, RLX, -110, RLY, -4, RLZ, 0, RK, 5, BY, -32, ROLL, -25, PITCH, -18, LLX, 0, LLY, -42, LK, 10,
                        RAX, 28, RAY, 0, RAZ, 42, RE, 18, LAX, -92, LE, 85, FWD, 0.18F, BEND, -4),
                k(8, RLX, -98, RLY, -38, RLZ, 0, RK, 32, BY, -44, ROLL, -19, PITCH, -10, LLY, -40, LK, 14, RAX, 18, RAZ, 28, RE, 35),
                k(10, RLX, -48, RLY, -8, RK, 82, BY, -16, ROLL, -8, LLY, -14),
                k(12)});
        ANIMS.put(Anim.GAZELLE, new Key[]{
                k(0),
                k(5, LAX, -25, LAY, -48, LAZ, -28, LE, 70, LEZ, 25, BY, -38, BEND, 22, PITCH, -10, FWD, -0.18F, DOWN, 0.16F, RLX, 8, RK, 55, LLX, -42, LK, 62),
                k(9, LAX, -10, LAY, -70, LAZ, -34, LE, 75, LEZ, 35, BY, -52, BEND, 28, PITCH, -14, FWD, -0.24F, DOWN, 0.23F, RLX, 6, RK, 68, LLX, -50, LK, 74),
                k(11, LAX, -102, LAY, -8, LAZ, 0, LE, 4, LEZ, 72, BY, 42, BEND, 2, PITCH, 20, FWD, 0.30F, DOWN, 0.03F, RLX, 40, RK, 8, LLX, -40, LK, 28),
                k(12, LAX, -104, LAY, 16, LAZ, 0, LE, 0, LEZ, 78, BY, 52, BEND, 0, PITCH, 23, FWD, 0.33F, RLX, 42, RK, 6, LLX, -40, LK, 30),
                k(14, LAX, -96, LAY, 45, LAZ, 0, LE, 0, LEZ, 82, BY, 60, PITCH, 17, FWD, 0.24F, RLX, 32, LLX, -32),
                k(18)});
    }

    static {
        // 1: ฮุกขวา
        ANIMS.put(Anim.KURE1, new Key[]{
                k(0),
                k(2, RAX, -82, RAY, 62, RAZ, 0, RE, 0, REZ, -85, BY, 36, LEAN, 9, LAX, -60, LAY, 20, LAZ, -10, LE, 100, LEZ, 0),
                k(4, RAX, -94, RAY, 2, RAZ, 0, RE, 0, REZ, -78, BY, -32, LEAN, 6, FWD, 0.2F, ROLL, -7, LAX, -60, LAY, 20, LAZ, -10, LE, 105, LEZ, 0),
                k(6, RAX, -90, RAY, -36, RAZ, 0, RE, 0, REZ, -84, BY, -46, LEAN, 6, FWD, 0.16F, ROLL, -9, LAX, -62, LAY, 20, LAZ, -10, LE, 105, LEZ, 0),
                k(9, RAX, -40, RAZ, 25, REZ, -55, BY, -20, LEAN, 12)});
        // 2: ฮุกซ้าย เอื้อมไกลกว่าฮุกขวา
        ANIMS.put(Anim.KURE2, new Key[]{
                k(0, BY, -30, LEAN, 8),
                k(2, LAX, -84, LAY, -62, LAZ, 0, LE, 0, LEZ, 70, BY, -40, LEAN, 8, RAX, -60, RAY, -20, RAZ, 10, RE, 100, REZ, 0),
                k(5, LAX, -95, LAY, -4, LAZ, 0, LE, 0, LEZ, 48, BY, 40, LEAN, 8, FWD, 0.42F, ROLL, 8, LLX, -40, LK, 45, RLX, 8, RK, 20, RAX, -60, RAY, -20, RAZ, 10, RE, 105, REZ, 0),
                k(7, LAX, -92, LAY, 34, LAZ, 0, LE, 0, LEZ, 55, BY, 52, LEAN, 8, FWD, 0.38F, ROLL, 10, LLX, -40, LK, 45, RLX, 8, RK, 20, RAX, -62, RAY, -20, RAZ, 10, RE, 105, REZ, 0),
                k(10, LAX, -40, LAZ, -25, LEZ, 50, BY, 22, LEAN, 10)});
        // 3: เตะขวาเข้าข้างลำตัว จบโดยขายังยกอยู่
        ANIMS.put(Anim.KURE3, new Key[]{
                k(0, LEAN, 10, BY, 24),
                k(3, RLX, -58, RLY, 64, RLZ, 20, RK, 115, BY, 22, ROLL, -10, LLX, 0, LLY, -22, LK, 24),
                k(6, RLX, -108, RLY, -2, RLZ, 0, RK, 5, BY, -30, ROLL, -25, PITCH, -17, LLX, 0, LLY, -42, LK, 10,
                        RAX, 28, RAY, 0, RAZ, 42, RE, 18, LAX, -88, LE, 90, FWD, 0.12F),
                k(9, RLX, -100, RLY, -24, RLZ, 0, RK, 30, BY, -38, ROLL, -20, PITCH, -12, LLX, 0, LLY, -38, LK, 14, RAX, 10, RAZ, 34, RE, 45),
                k(12, RLX, -92, RLY, -10, RK, 70, BY, -20, ROLL, -12, PITCH, -6, LLY, -20, LK, 18)});
        // 4: บิดตัวไปทางซ้ายทั้งที่ขายังยก งอเข่า แล้ว side kick ขวาออกไปตรง ๆ
        ANIMS.put(Anim.KURE4, new Key[]{
                k(0, RLX, -92, RLY, -10, RK, 70, BY, -8, ROLL, -12, PITCH, -6, LLY, -20, LK, 18),
                k(4, YAW, -50, BY, 0, BEND, 0, HY, 45, RLX, -55, RLY, 0, RLZ, 35, RK, 105, LLX, -6, LLZ, -8, LK, 20, ROLL, -10, DOWN, 0F,
                        RAX, -55, RAZ, 25, RE, 95, LAX, -65, LAZ, -20, LE, 105),
                k(7, YAW, -78, BY, 0, BEND, 0, HY, 75, RLX, -45, RLZ, 52, RK, 112, LLX, 0, LLZ, -8, LK, 12, ROLL, -18, DOWN, 0F,
                        RAX, -50, RAZ, 25, RE, 95, LAX, -65, LAZ, -20, LE, 110),
                k(10, YAW, -82, BY, 0, BEND, 0, HY, 82, RLX, 0, RLZ, 64, RK, 0, LLX, 0, LLZ, -8, LK, 5, ROLL, -32, DOWN, 0F,
                        RAX, 5, RAZ, 55, RE, 22, LAX, -65, LAZ, -20, LE, 110),
                k(12, YAW, -82, BY, 0, BEND, 0, HY, 82, RLX, 0, RLZ, 63, RK, 2, LLX, 0, LLZ, -8, LK, 6, ROLL, -31, DOWN, 0F,
                        RAX, 3, RAZ, 52, RE, 25, LAX, -65, LAZ, -20, LE, 110),
                k(16)});
        // jawbreaker: บิดตัวลงซ้าย ง้างแขนซ้าย แล้วเสยคาง
        ANIMS.put(Anim.JAW, new Key[]{
                k(0),
                k(4, BY, -42, LEAN, 24, ROLL, -18, DOWN, 0.19F, LAX, 14, LAY, -12, LAZ, -14, LE, 68, LLX, -44, LK, 70, RLX, 0, RK, 55),
                k(6, BY, -50, LEAN, 28, ROLL, -21, DOWN, 0.23F, LAX, 26, LAY, -14, LAZ, -16, LE, 72, LLX, -48, LK, 78, RLX, 2, RK, 62),
                k(8, BY, 26, LEAN, 2, ROLL, 4, PITCH, -7, DOWN, 0.02F, FWD, 0.28F, LAX, -108, LAY, 14, LAZ, 0, LE, 56, LLX, -28, LK, 22, RLX, 16, RK, 10),
                k(10, BY, 40, LEAN, -4, ROLL, 9, PITCH, -13, DOWN, 0F, FWD, 0.24F, LAX, -152, LAY, 16, LAZ, 0, LE, 36, LLX, -24, LK, 16),
                k(14)});
        // เทควันโด 1: เตะขวาเข้าข้างลำตัว
        ANIMS.put(Anim.TKD1, new Key[]{
                k(0),
                k(2, RLX, -55, RLY, 66, RLZ, 20, RK, 115, BY, 24, ROLL, -10, LLX, 0, LLY, -22, LK, 22),
                k(5, RLX, -106, RLY, -4, RLZ, 0, RK, 4, BY, -32, ROLL, -25, PITCH, -17, LLX, 0, LLY, -42, LK, 8,
                        RAX, 28, RAY, 0, RAZ, 42, RE, 18, LAX, -88, LE, 90, FWD, 0.14F),
                k(9, RLX, -70, RLY, 30, RK, 105, BY, -4, ROLL, -14, PITCH, -8, LLX, 0, LLY, -24)});
        // เทควันโด 2: เตะขวาซ้ำทันที สูงกว่าเดิม
        ANIMS.put(Anim.TKD2, new Key[]{
                k(0, RLX, -70, RLY, 30, RK, 105, BY, -4, ROLL, -14, PITCH, -8, LLX, 0, LLY, -24),
                k(2, RLX, -96, RLY, 58, RLZ, 18, RK, 112, BY, 20, ROLL, -20, PITCH, -12, LLX, 0, LLY, -28),
                k(4, RLX, -126, RLY, -2, RLZ, 0, RK, 3, BY, -34, ROLL, -33, PITCH, -23, LLX, 0, LLY, -46, LK, 6,
                        RAX, 32, RAY, 0, RAZ, 46, RE, 16, LAX, -88, LE, 90, FWD, 0.14F),
                k(6, RLX, -112, RLY, -34, RLZ, 0, RK, 28, BY, -44, ROLL, -25, PITCH, -15, LLX, 0, LLY, -40),
                k(9)});
        // เทควันโด 3: หมุนตัวทางซ้าย แล้ว side kick ซ้ายตรงไปข้างหน้า (ตัวตะแคง หน้ามองตรง)
        ANIMS.put(Anim.TKD3, new Key[]{
                k(0),
                k(3, YAW, -90, BY, -20, HY, -20, DOWN, 0.1F, BEND, 10, LK, 45, RK, 35),
                k(6, YAW, -180, BY, 0, HY, 0, LLX, -45, LLZ, -20, LK, 95, RLX, 0, RK, 18),
                k(9, YAW, -265, BY, 0, BEND, 0, HY, -75, LLX, -45, LLZ, -52, LK, 110, RLX, 0, RLZ, 8, RK, 12, ROLL, 18, DOWN, 0F,
                        LAX, -50, LAZ, -25, LE, 95),
                k(11, YAW, -280, BY, 0, BEND, 0, HY, -80, LLX, 0, LLZ, -66, LK, 0, RLX, 0, RLZ, 8, RK, 6, ROLL, 30, DOWN, 0F,
                        RAX, -65, RAZ, 20, RE, 110, LAX, -5, LAZ, -55, LE, 25),
                k(14, YAW, -280, BY, 0, BEND, 0, HY, -80, LLX, -10, LLZ, -62, LK, 30, RLX, 0, RLZ, 8, RK, 10, ROLL, 27, DOWN, 0F,
                        RAX, -65, RAZ, 20, RE, 110, LAX, -12, LAZ, -48, LE, 40)});
        // เทควันโด 4: งอขากลับนิดหนึ่ง แล้ว side kick ซ้ำ ไกลกว่าเดิม
        ANIMS.put(Anim.TKD4, new Key[]{
                k(0, YAW, 80, BY, 0, BEND, 0, HY, -80, LLX, -10, LLZ, -62, LK, 30, RLX, 0, RLZ, 8, RK, 10, ROLL, 27, DOWN, 0F,
                        RAX, -65, RAZ, 20, RE, 110, LAX, -12, LAZ, -48, LE, 40),
                k(3, YAW, 80, BY, 0, BEND, 0, HY, -80, LLX, -36, LLZ, -56, LK, 85, RLX, 0, RLZ, 8, RK, 16, ROLL, 20, DOWN, 0F,
                        RAX, -65, RAZ, 20, RE, 110, LAX, -45, LAZ, -30, LE, 85),
                k(5, YAW, 82, BY, 0, BEND, 0, HY, -82, LLX, 0, LLZ, -62, LK, 0, RLX, 0, RLZ, 10, RK, 4, ROLL, 36, DOWN, 0F,
                        RAX, -60, RAZ, 26, RE, 105, LAX, 5, LAZ, -60, LE, 15),
                k(7, YAW, 82, BY, 0, BEND, 0, HY, -82, LLX, 0, LLZ, -61, LK, 2, RLX, 0, RLZ, 10, RK, 4, ROLL, 34, DOWN, 0F,
                        RAX, -60, RAZ, 26, RE, 105, LAX, 3, LAZ, -58, LE, 18),
                k(11)});
        // แดช 4 ทิศ
        ANIMS.put(Anim.DASH_F, new Key[]{
                k(0),
                k(2, PITCH, 34, BEND, 20, RAX, 35, RAZ, 20, RE, 30, LAX, 25, LAZ, -20, LE, 45, LLX, -55, LK, 45, RLX, 38, RK, 30, DOWN, 0.14F),
                k(5, PITCH, 28, BEND, 14, RAX, 25, RAZ, 18, RE, 45, LAX, 0, LE, 70, LLX, -45, LK, 40, RLX, 30, RK, 45, DOWN, 0.1F),
                k(8)});
        ANIMS.put(Anim.DASH_B, new Key[]{
                k(0),
                k(2, PITCH, -24, BEND, -8, RAX, -95, RE, 55, LAX, -100, LE, 50, LLX, -48, LK, 30, RLX, -5, RK, 62, DOWN, 0.14F),
                k(5, PITCH, -16, RAX, -85, RE, 70, LAX, -90, LE, 70, LLX, -35, LK, 45, RLX, 10, RK, 55, DOWN, 0.1F),
                k(8)});
        ANIMS.put(Anim.DASH_L, new Key[]{
                k(0),
                k(2, ROLL, -30, BY, -15, LLZ, -34, LK, 20, RLZ, -12, RK, 45, LAZ, -50, RAZ, 20, DOWN, 0.13F),
                k(5, ROLL, -22, LLZ, -22, LK, 35, RLZ, -5, RK, 40, LAZ, -30, DOWN, 0.1F),
                k(8)});
        ANIMS.put(Anim.DASH_R, new Key[]{
                k(0),
                k(2, ROLL, 30, BY, 25, RLZ, 34, RK, 20, LLZ, 12, LK, 45, RAZ, 50, LAZ, -20, DOWN, 0.13F),
                k(5, ROLL, 22, RLZ, 22, RK, 35, LLZ, 5, LK, 40, RAZ, 30, DOWN, 0.1F),
                k(8)});
    }

    /** Catmull-Rom ทำให้การขยับไหลต่อเนื่อง */
    static float[] sample(Anim anim, float t, int length) {
        Key[] keys = ANIMS.get(anim);
        int n = keys.length;
        t *= keys[n - 1].t / length;
        if (t <= 0) return keys[0].v.clone();
        if (t >= keys[n - 1].t) return keys[n - 1].v.clone();
        int i = 0;
        while (t > keys[i + 1].t) i++;
        float u = (t - keys[i].t) / (keys[i + 1].t - keys[i].t);
        float u2 = u * u, u3 = u2 * u;
        float[] p0 = keys[Math.max(0, i - 1)].v, p1 = keys[i].v;
        float[] p2 = keys[i + 1].v, p3 = keys[Math.min(n - 1, i + 2)].v;
        float[] out = new float[SIZE];
        for (int c = 0; c < SIZE; c++) {
            out[c] = 0.5F * (2 * p1[c] + (p2[c] - p0[c]) * u
                    + (2 * p0[c] - 5 * p1[c] + 4 * p2[c] - p3[c]) * u2
                    + (3 * p1[c] - p0[c] - 3 * p2[c] + p3[c]) * u3);
        }
        // ศอกและเข่าไม่งอกลับด้าน
        out[RE] = Math.max(0, out[RE]);
        out[LE] = Math.max(0, out[LE]);
        out[RK] = Math.max(0, out[RK]);
        out[LK] = Math.max(0, out[LK]);
        stretch(anim, t, out);
        return out;
    }

    /** ยืดแขน/ขาข้างที่โจมตีในจังหวะโดน (0 = ปกติ, 1 = ยืดสุด) */
    private static void stretch(Anim anim, float t, float[] out) {
        switch (anim) {
            case HOOK_L -> out[SLA] = pulse(t, 4F, 2F);
            case BODY_R -> out[SRA] = pulse(t, 4F, 2F);
            case KICK_L -> out[SLL] = pulse(t, 5F, 2F);
            case TAIL_R -> out[SRL] = pulse(t, 10.5F, 3.5F);
            case JAB -> out[SLA] = pulse(t, 3F, 1.5F);
            case ROUND_R -> out[SRL] = pulse(t, 6F, 2.5F);
            case GAZELLE -> out[SLA] = pulse(t, 12F, 3F);
            case KURE1 -> out[SRA] = 0.5F * pulse(t, 4F, 2F);
            case KURE2 -> out[SLA] = pulse(t, 5F, 2.5F);
            case KURE3 -> out[SRL] = pulse(t, 6F, 2.5F);
            case KURE4 -> out[SRL] = pulse(t, 11F, 3F);
            case TKD1 -> out[SRL] = pulse(t, 5F, 2F);
            case TKD2 -> out[SRL] = pulse(t, 4F, 2F);
            case TKD3 -> out[SLL] = pulse(t, 11F, 2.5F);
            case TKD4 -> out[SLL] = 1.3F * pulse(t, 6F, 2.5F);
            case JAW -> out[SLA] = 0.8F * pulse(t, 8.5F, 3F);
            default -> { }
        }
    }

    private static float pulse(float t, float peak, float width) {
        float x = Mth.clamp(1.4F - Math.abs(t - peak) / width * 1.4F, 0F, 1F);
        return x * x * (3 - 2 * x);
    }
}
