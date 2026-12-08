package com.corruptai;

import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CorruptAI.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {
    static final Random R = new Random();

    @SubscribeEvent
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModRegistry.INFECTED.get(), InfectedRenderer::new);
    }

    @SubscribeEvent
    public static void overlays(RegisterGuiOverlaysEvent e) {
        e.registerAboveAll("corruptai_overlay", (gui, g, pt, w, h) -> {
            int lv = ClientState.level;
            // viñeta roja que crece con la corrupción
            int a = lv >= 30 ? (int) ((lv - 30) / 70f * 55) : 0;
            if (ClientState.sky > 0) a = Math.max(a, 40);
            if (a > 0) g.fill(0, 0, w, h, (a << 24) | 0x660000);
            // glitch: barras de estática y texto corrupto
            if (ClientState.glitch > 0) {
                for (int i = 0; i < 8; i++) {
                    int y = R.nextInt(h);
                    int col = R.nextInt(3) == 0 ? 0x90FFFFFF : R.nextBoolean() ? 0x90FF0000 : 0x90000000;
                    g.fill(0, y, w, y + 1 + R.nextInt(6), col);
                }
                if (R.nextInt(4) == 0)
                    g.drawCenteredString(gui.getFont(), "§k#####§r §cERROR §k#####", w / 2 + R.nextInt(20) - 10, h / 2 + R.nextInt(40) - 20, 0xFFFF0000);
            }
        });
    }
}
