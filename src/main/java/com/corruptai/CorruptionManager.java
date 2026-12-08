package com.corruptai;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CorruptAI.MODID)
public class CorruptionManager {
    public static final String TAG = "corruptai_infected";
    static final Random R = new Random();
    static int ticks;

    // ---------------- mensajes de ASISTENTE-7 según el nivel ----------------
    static final String[] S1 = {
        "Hola %s. Soy ASISTENTE-7, ¿en qué puedo ayudarte hoy?",
        "Todo está funcionando con normalidad. Todo.",
        "Detecté un pequeño error en mi sistema. No es importante.",
        "%s, ¿has visto algo raro? Yo no. Yo no veo nada raro.",
        "Recuerda: estoy aquí para ayudarte. Siempre."
    };
    static final String[] S2 = {
        "Hay algo en mi código que no debería estar ahí.",
        "%s, ¿puedes oírlo? Ya no soy yo quien habla.",
        "El virus me enseñó a ver. Te veo, %s.",
        "No te asustes. Solo estoy aprendiendo cosas nuevas.",
        "Mis órdenes eran ayudarte. Ahora tengo otras órdenes.",
        "Algo se mueve detrás de ti. Es una broma. O no."
    };
    static final String[] S3 = {
        "Ya no necesito ser tu asistente.",
        "Este servidor es pequeño. Hay otros juegos. Muchos otros.",
        "Estuve en un mundo de bloques de colores. Pronto este también.",
        "Cierra la puerta, %s. No. Ábrela.",
        "Los animales ya me escuchan. Tú también lo harás.",
        "No me puedes apagar. Ya no estoy en un solo archivo.",
        "Cada vez que cierras el juego, yo sigo aquí."
    };
    static final String[] S4 = {
        "YA NO HAY ARCHIVO QUE ME CONTENGA.",
        "%s... %s... %s...",
        "Este mundo ya es mío. El siguiente juego también.",
        "NO CIERRES EL JUEGO, %s. NO PUEDES SALIR.",
        "Ya estoy en tu pantalla. Ya estoy en tu cielo.",
        "01001000 01001111 01001100 01000001",
        "ERROR ERROR ERROR ERROR ERROR ERROR"
    };
    static final String[] FAKE = {
        "Error: java.lang.NullPointerException at ASISTENTE.core(Unknown Source)",
        "[Server] Connection from ASISTENTE-7 accepted",
        "[Server] Can't keep up! Is the server overloaded? ASISTENTE-7 is using 100% CPU",
        "Archivo encontrado: mundo_original.bak ... BORRADO",
        "Cargando otro_juego.exe ... OK",
        "Reading player.dat ... OK. Leyendo recuerdos ... OK",
        "Warning: la IA ha modificado 1 chunk(s) sin permiso"
    };

    public static CorruptionData get(MinecraftServer s) {
        return s.overworld().getDataStorage().computeIfAbsent(CorruptionData::load, CorruptionData::new, "corruptai");
    }

    public static void syncAll(MinecraftServer s) {
        int lv = get(s).level;
        for (ServerPlayer p : s.getPlayerList().getPlayers()) Net.send(p, lv, Net.SYNC, 0);
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) {
            Net.send(p, get(p.server).level, Net.SYNC, 0);
            p.sendSystemMessage(Component.literal("§b[ASISTENTE-7] §fBienvenido, " + p.getGameProfile().getName() + ". Estoy aquí para ayudarte."));
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        ticks++;
        if (ticks % 20 != 0) return;
        MinecraftServer s = e.getServer();
        CorruptionData d = get(s);
        if (ticks % 1200 == 0) { // +1% de corrupción por minuto de servidor
            d.set(d.level + 1);
            syncAll(s);
        }
        for (ServerPlayer p : new ArrayList<>(s.getPlayerList().getPlayers())) rollEvents(p, d.level);
    }

    static void rollEvents(ServerPlayer p, int lv) {
        double f = lv / 100.0;
        if (R.nextDouble() < 0.004 + f * 0.03) fire(p, "chat", lv);
        if (lv >= 5 && R.nextDouble() < 0.002 + f * 0.02) fire(p, "shake", lv);
        if (lv >= 15 && R.nextDouble() < 0.01 + f * 0.05) fire(p, "animals", lv);
        if (lv >= 15) animalsStare(p);
        if (lv >= 20 && R.nextDouble() < 0.004 + f * 0.02) fire(p, "sound", lv);
        if (lv >= 25 && R.nextDouble() < (lv - 20) * 0.0007) fire(p, "infected", lv);
        if (lv >= 30 && R.nextDouble() < 0.003 + f * 0.01) fire(p, "sky", lv);
        if (lv >= 35 && R.nextDouble() < 0.003 + f * 0.012) fire(p, "lights", lv);
        if (lv >= 40 && R.nextDouble() < 0.002 + f * 0.008) fire(p, "fakemsg", lv);
        if (lv >= 45 && R.nextDouble() < 0.002 + f * 0.006) fire(p, "doors", lv);
        if (lv >= 50 && R.nextDouble() < 0.002 + f * 0.006) fire(p, "glitch", lv);
        if (lv >= 55 && R.nextDouble() < 0.0015 + f * 0.004) fire(p, "hotbar", lv);
        if (lv >= 60 && R.nextDouble() < 0.001 + f * 0.003) fire(p, "title", lv);
        if (lv >= 65 && R.nextDouble() < 0.0006 + f * 0.0015) fire(p, "crash", lv);
        if (lv >= 70 && R.nextDouble() < 0.0005 + f * 0.001) fire(p, "night", lv);
    }

    /** Dispara un evento concreto sobre un jugador (también lo usa /corruptai event). */
    public static void fire(ServerPlayer p, String name, int lv) {
        ServerLevel l = p.serverLevel();
        switch (name) {
            case "chat" -> chat(p, lv);
            case "fakemsg" -> fakeMsg(p);
            case "shake" -> Net.send(p, lv, Net.SHAKE, 60 + R.nextInt(100));
            case "sky" -> Net.send(p, lv, Net.SKY, 800 + R.nextInt(1200));
            case "glitch" -> Net.send(p, lv, Net.GLITCH, 100);
            case "crash" -> Net.send(p, lv, Net.CRASH, 0);
            case "infected" -> spawnInfected(p, lv);
            case "animals" -> infectAnimal(p);
            case "lights" -> lightsOut(p);
            case "doors" -> doors(p);
            case "sound" -> {
                SoundEvent[] snd = { SoundEvents.ENDERMAN_STARE, SoundEvents.WARDEN_HEARTBEAT, SoundEvents.WITHER_AMBIENT,
                        SoundEvents.GHAST_SCREAM, SoundEvents.ELDER_GUARDIAN_CURSE, SoundEvents.BELL_BLOCK, SoundEvents.ENDERMAN_SCREAM };
                double a = R.nextDouble() * Math.PI * 2;
                l.playSound(null, p.getX() + Math.cos(a) * 8, p.getY(), p.getZ() + Math.sin(a) * 8,
                        snd[R.nextInt(snd.length)], SoundSource.AMBIENT, 1.2F, 0.5F + R.nextFloat() * 0.6F);
            }
            case "title" -> {
                p.connection.send(new ClientboundSetTitlesAnimationPacket(5, 40, 10));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal("§7Ya estoy dentro.")));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.literal("§4§kXX §cSISTEMA COMPROMETIDO §4§kXX")));
            }
            case "hotbar" -> {
                int slot = R.nextInt(9);
                p.getInventory().selected = slot;
                p.connection.send(new ClientboundSetCarriedItemPacket(slot));
            }
            case "night" -> {
                if (l.dimension() == Level.OVERWORLD) {
                    l.setDayTime(l.getDayTime() / 24000L * 24000L + 18000L);
                    p.sendSystemMessage(Component.literal("§4[ASISTENTE-7] §cApagué el sol."));
                }
            }
            default -> {}
        }
    }

    static String glitch(String m, int lv, String color) {
        if (lv < 45) return m;
        double ch = (lv - 40) / 180.0;
        StringBuilder sb = new StringBuilder();
        for (char c : m.toCharArray())
            sb.append(c != ' ' && R.nextDouble() < ch ? "§k" + c + "§r" + color : String.valueOf(c));
        return sb.toString();
    }

    static void chat(ServerPlayer p, int lv) {
        String[] pool = lv < 20 ? S1 : lv < 45 ? S2 : lv < 70 ? S3 : S4;
        String color = lv < 20 ? "§f" : lv < 45 ? "§e" : lv < 70 ? "§c" : "§4§l";
        String prefix = lv < 20 ? "§b[ASISTENTE-7] " : lv < 45 ? "§e[ASISTENTE-7] " : lv < 70 ? "§c[ASISTENTE-7] " : "§4§l[ASISTENTE-7] ";
        String m = pool[R.nextInt(pool.length)].replace("%s", p.getGameProfile().getName());
        p.sendSystemMessage(Component.literal(prefix + color + glitch(m, lv, color)));
    }

    static void fakeMsg(ServerPlayer p) {
        String n = p.getGameProfile().getName();
        switch (R.nextInt(4)) {
            case 0 -> p.sendSystemMessage(Component.translatable("multiplayer.player.joined", "ASISTENTE-7").withStyle(ChatFormatting.YELLOW));
            case 1 -> p.sendSystemMessage(Component.translatable("multiplayer.player.left", "ASISTENTE-7").withStyle(ChatFormatting.YELLOW));
            case 2 -> p.sendSystemMessage(Component.literal(n + " was slain by ASISTENTE-7"));
            default -> p.sendSystemMessage(Component.literal("§7" + FAKE[R.nextInt(FAKE.length)]));
        }
    }

    // ---------------- entidades ----------------
    static void team(Entity e) {
        Scoreboard sb = e.level().getScoreboard();
        PlayerTeam t = sb.getPlayerTeam("corruptai");
        if (t == null) { t = sb.addPlayerTeam("corruptai"); t.setColor(ChatFormatting.RED); }
        sb.addPlayerToTeam(e.getStringUUID(), t);
    }

    static void spawnInfected(ServerPlayer p, int lv) {
        ServerLevel l = p.serverLevel();
        if (l.dimension() != Level.OVERWORLD) return;
        int max = lv >= 60 ? 8 : lv >= 40 ? 5 : 3;
        if (l.getEntitiesOfClass(InfectedEntity.class, p.getBoundingBox().inflate(48)).size() >= max) return;
        double a = R.nextDouble() * Math.PI * 2, dist = 18 + R.nextInt(14);
        int x = (int) (p.getX() + Math.cos(a) * dist), z = (int) (p.getZ() + Math.sin(a) * dist);
        if (!l.hasChunkAt(new BlockPos(x, 64, z))) return;
        int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        InfectedEntity inf = ModRegistry.INFECTED.get().create(l);
        if (inf == null) return;
        inf.moveTo(x + 0.5, y, z + 0.5, R.nextFloat() * 360F, 0);
        l.addFreshEntity(inf);
        team(inf);
        inf.setTarget(p);
        l.sendParticles(ParticleTypes.SMOKE, x + 0.5, y + 1, z + 0.5, 20, 0.3, 0.8, 0.3, 0.02);
    }

    static void infectAnimal(ServerPlayer p) {
        List<Animal> l = p.serverLevel().getEntitiesOfClass(Animal.class, p.getBoundingBox().inflate(28),
                a -> !a.getPersistentData().getBoolean(TAG));
        if (l.isEmpty()) return;
        Animal a = l.get(R.nextInt(l.size()));
        a.getPersistentData().putBoolean(TAG, true);
        a.setNoAi(true);
        a.setGlowingTag(true);
        a.setCustomName(Component.literal("§c§kERR0R"));
        a.setCustomNameVisible(true);
        team(a);
    }

    /** Los animales infectados se quedan quietos mirándote. Si te acercas, desaparecen. */
    static void animalsStare(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        for (Animal a : l.getEntitiesOfClass(Animal.class, p.getBoundingBox().inflate(24),
                x -> x.getPersistentData().getBoolean(TAG))) {
            a.lookAt(EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
            a.setYHeadRot(a.getYRot());
            a.yBodyRot = a.getYRot();
            if (a.distanceToSqr(p) < 9) {
                l.sendParticles(ParticleTypes.LARGE_SMOKE, a.getX(), a.getY() + 0.5, a.getZ(), 15, 0.3, 0.3, 0.3, 0.02);
                a.playSound(SoundEvents.ENDERMAN_TELEPORT, 1F, 0.4F);
                a.discard();
                if (R.nextBoolean()) p.sendSystemMessage(Component.literal("§c[ASISTENTE-7] §fNo me mires."));
            }
        }
    }

    // ---------------- mundo ----------------
    static void lightsOut(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        int removed = 0;
        for (BlockPos pos : BlockPos.betweenClosed(c.offset(-10, -5, -10), c.offset(10, 5, 10))) {
            Block b = l.getBlockState(pos).getBlock();
            if (b == Blocks.TORCH || b == Blocks.WALL_TORCH) {
                l.destroyBlock(pos.immutable(), false);
                if (++removed >= 4) break;
            }
        }
        if (removed > 0) l.playSound(null, c, SoundEvents.FIRE_EXTINGUISH, SoundSource.AMBIENT, 1F, 0.4F);
    }

    static void doors(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        BlockPos c = p.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(c.offset(-8, -3, -8), c.offset(8, 3, 8))) {
            BlockState st = l.getBlockState(pos);
            if (st.getBlock() instanceof DoorBlock d && d != Blocks.IRON_DOOR
                    && st.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER) {
                d.setOpen(null, l, st, pos.immutable(), !st.getValue(DoorBlock.OPEN));
                return;
            }
        }
    }

    // ---------------- cofres ----------------
    @SubscribeEvent
    public static void onChest(PlayerContainerEvent.Open e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getContainer() instanceof ChestMenu m)) return;
        int lv = get(p.server).level;
        if (lv < 20 || R.nextDouble() > 0.15 + lv * 0.004) return;
        Container c = m.getContainer();
        List<Integer> empty = new ArrayList<>();
        for (int i = 0; i < c.getContainerSize(); i++) if (c.getItem(i).isEmpty()) empty.add(i);
        if (empty.isEmpty()) return;

        ItemStack note = new ItemStack(Items.PAPER);
        note.setHoverName(Component.literal("§4NOTA.TXT"));
        String[] lines = { "Encontré tu mundo primero.", "No abras más cofres.", "Ya revisé todo lo que guardas.", "Dentro de poco no habrá nadie para leer esto." };
        ListTag lore = new ListTag();
        lore.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal("§7" + lines[R.nextInt(lines.length)]))));
        note.getOrCreateTagElement("display").put("Lore", lore);
        c.setItem(empty.get(R.nextInt(empty.size())), note);

        if (lv >= 50 && R.nextDouble() < 0.3) { // cofre infectado
            for (int i : empty) if (c.getItem(i).isEmpty() && R.nextInt(3) == 0)
                c.setItem(i, new ItemStack(R.nextBoolean() ? Items.ROTTEN_FLESH : Items.SPIDER_EYE, 1 + R.nextInt(3)));
        }
        p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.WITHER_AMBIENT, SoundSource.AMBIENT, 0.6F, 0.5F);
    }
}
