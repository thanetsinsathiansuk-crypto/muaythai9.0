package com.muayfight.client;

import net.minecraft.client.Camera;

import java.lang.reflect.Method;

/** เรียก Camera#move (protected) โดยหาจากพฤติกรรม จึงไม่ขึ้นกับชื่อที่ถูก obfuscate */
final class CameraMover {
    private static Method move;
    private static boolean searched;

    static void back(Camera camera, double distance) {
        if (!searched) {
            searched = true;
            move = find();
        }
        if (move == null) return;
        try {
            move.invoke(camera, -distance, 0.0, 0.0);
        } catch (ReflectiveOperationException e) {
            move = null;
        }
    }

    private static Method find() {
        for (Method m : Camera.class.getDeclaredMethods()) {
            Class<?>[] types = m.getParameterTypes();
            if (types.length != 3 || types[0] != double.class || types[1] != double.class
                    || types[2] != double.class || m.getReturnType() != void.class) continue;
            try {
                m.setAccessible(true);
                Camera probe = new Camera();
                m.invoke(probe, 1.0, 0.0, 0.0);
                // move(1,0,0) ของกล้องใหม่ไปทางแกน Z ส่วน setPosition จะไปทางแกน X
                if (Math.abs(probe.getPosition().z - 1.0) < 1.0E-4) return m;
            } catch (ReflectiveOperationException e) {
                return null;
            }
        }
        return null;
    }
}
