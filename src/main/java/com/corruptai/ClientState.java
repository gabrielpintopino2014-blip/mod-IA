package com.corruptai;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class ClientState {
    public static int level, shake, sky, glitch;

    public static void handle(int lv, int ev, int dur) {
        level = lv;
        switch (ev) {
            case Net.SHAKE -> shake = dur;
            case Net.SKY -> sky = dur;
            case Net.GLITCH -> glitch = dur;
            case Net.CRASH -> Minecraft.getInstance().setScreen(new FakeCrashScreen());
            default -> {}
        }
    }

    public static void reset() { level = 0; shake = 0; sky = 0; glitch = 0; }

    /** 0 = cielo normal, 1 = rojo total. Crece con el nivel y sube de golpe con el evento "sky". */
    public static float skyFactor() {
        float base = Mth.clamp((level - 30) / 70f, 0f, 1f) * 0.55f;
        float ev = Math.min(1f, sky / 60f);
        return Math.max(base, ev);
    }
}
