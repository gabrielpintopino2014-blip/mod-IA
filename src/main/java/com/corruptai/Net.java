package com.corruptai;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

public class Net {
    public static final int SYNC = 0, SHAKE = 1, SKY = 2, GLITCH = 3, CRASH = 4;
    private static final String V = "1";
    public static final SimpleChannel CH = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CorruptAI.MODID, "main"), () -> V, V::equals, V::equals);

    public static void init() {
        CH.registerMessage(0, Pkt.class, Pkt::enc, Pkt::dec, Pkt::handle);
    }

    public static void send(ServerPlayer p, int level, int event, int duration) {
        CH.send(PacketDistributor.PLAYER.with(() -> p), new Pkt(level, event, duration));
    }

    public record Pkt(int level, int ev, int dur) {
        static void enc(Pkt p, FriendlyByteBuf b) { b.writeVarInt(p.level); b.writeVarInt(p.ev); b.writeVarInt(p.dur); }
        static Pkt dec(FriendlyByteBuf b) { return new Pkt(b.readVarInt(), b.readVarInt(), b.readVarInt()); }
        static void handle(Pkt p, Supplier<NetworkEvent.Context> c) {
            c.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientState.handle(p.level, p.ev, p.dur)));
            c.get().setPacketHandled(true);
        }
    }
}
