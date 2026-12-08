package com.corruptai;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.Random;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(modid = CorruptAI.MODID, value = Dist.CLIENT)
public class ClientEvents {
    static final Random R = new Random();

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (ClientState.shake > 0) ClientState.shake--;
        if (ClientState.sky > 0) ClientState.sky--;
        if (ClientState.glitch > 0) ClientState.glitch--;
    }

    @SubscribeEvent
    public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { ClientState.reset(); }

    /** Tiriteo de cámara. */
    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        float ev = ClientState.shake > 0 ? Math.min(1f, ClientState.shake / 20f) : 0f;
        float base = ClientState.level >= 40 ? (ClientState.level - 40) / 60f * 0.15f : 0f;
        float k = ev * 2.5f + base;
        if (k <= 0) return;
        e.setPitch(e.getPitch() + (R.nextFloat() - 0.5f) * k);
        e.setYaw(e.getYaw() + (R.nextFloat() - 0.5f) * k);
        e.setRoll(e.getRoll() + (R.nextFloat() - 0.5f) * k * 2f);
    }

    @SubscribeEvent
    public static void fogColor(ViewportEvent.ComputeFogColor e) {
        float f = ClientState.skyFactor();
        if (f <= 0) return;
        e.setRed(Mth.lerp(f, e.getRed(), 0.55f));
        e.setGreen(Mth.lerp(f, e.getGreen(), 0.02f));
        e.setBlue(Mth.lerp(f, e.getBlue(), 0.02f));
    }

    @SubscribeEvent
    public static void fogDistance(ViewportEvent.RenderFog e) {
        float f = ClientState.skyFactor();
        if (f <= 0.2f || e.getType() != FogType.NONE) return;
        e.setFarPlaneDistance(Mth.lerp(f, e.getFarPlaneDistance(), 56f));
        e.setNearPlaneDistance(0f);
        e.setCanceled(true);
    }

    /** Cielo rojo: una cúpula roja translúcida dibujada justo después del cielo. */
    @SubscribeEvent
    public static void redSky(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) return;
        float f = ClientState.skyFactor();
        if (f <= 0.01f) return;
        int a = (int) (f * 150);
        float s = 100f;
        Matrix4f m = e.getPoseStack().last().pose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float[][][] faces = {
            {{-s, s, -s}, {-s, s, s}, {s, s, s}, {s, s, -s}},
            {{-s, -s, -s}, {s, -s, -s}, {s, -s, s}, {-s, -s, s}},
            {{-s, -s, -s}, {-s, s, -s}, {s, s, -s}, {s, -s, -s}},
            {{-s, -s, s}, {s, -s, s}, {s, s, s}, {-s, s, s}},
            {{-s, -s, -s}, {-s, -s, s}, {-s, s, s}, {-s, s, -s}},
            {{s, -s, -s}, {s, s, -s}, {s, s, s}, {s, -s, s}}
        };
        for (float[][] face : faces)
            for (float[] v : face) b.vertex(m, v[0], v[1], v[2]).color(170, 0, 0, a).endVertex();
        Tesselator.getInstance().end();
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }
}
