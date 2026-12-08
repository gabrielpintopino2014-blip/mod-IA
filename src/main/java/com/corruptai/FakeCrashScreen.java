package com.corruptai;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Falso pantallazo de error que se cierra solo. */
public class FakeCrashScreen extends Screen {
    private static final String[] LINES = {
        "ERROR FATAL: ASISTENTE-7.core ha dejado de responder",
        "java.lang.IllegalStateException: la IA ya no obedece",
        "    at net.minecraft.client.Minecraft.run(Minecraft.java)",
        "    at com.asistente.virus.Invade.otherGames(Unknown Source)",
        "Escribiendo reporte de fallo...",
        "Reporte guardado... mentira.",
        "No cierres el juego.",
        "Ya estoy dentro."
    };
    private int t;

    public FakeCrashScreen() { super(Component.literal("")); }

    @Override public void tick() { if (++t > 75) onClose(); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        g.fill(0, 0, width, height, 0xFF000000);
        int shown = Math.min(LINES.length, t / 8 + 1);
        for (int i = 0; i < shown; i++)
            g.drawString(font, LINES[i], 20, 20 + i * 12, i >= 5 ? 0xFFFF2222 : 0xFFCC3333, false);
    }
}
