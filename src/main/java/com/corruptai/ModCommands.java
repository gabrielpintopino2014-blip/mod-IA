package com.corruptai;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CorruptAI.MODID)
public class ModCommands {
    static final List<String> EVENTS = List.of("chat", "fakemsg", "shake", "sky", "glitch", "crash",
            "infected", "animals", "lights", "doors", "night", "sound", "title", "hotbar");

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("corruptai").requires(s -> s.hasPermission(2))
            .then(Commands.literal("level").then(Commands.argument("n", IntegerArgumentType.integer(0, 100))
                .executes(c -> setLevel(c.getSource(), IntegerArgumentType.getInteger(c, "n"), false))))
            .then(Commands.literal("add").then(Commands.argument("n", IntegerArgumentType.integer(-100, 100))
                .executes(c -> setLevel(c.getSource(), IntegerArgumentType.getInteger(c, "n"), true))))
            .then(Commands.literal("event").then(Commands.argument("name", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(EVENTS, b))
                .executes(ModCommands::event)))
            .then(Commands.literal("purge").executes(ModCommands::purge)));
    }

    static int setLevel(CommandSourceStack s, int n, boolean add) {
        CorruptionData d = CorruptionManager.get(s.getServer());
        d.set(add ? d.level + n : n);
        CorruptionManager.syncAll(s.getServer());
        int lv = d.level;
        s.sendSuccess(() -> Component.literal("Corrupción de ASISTENTE-7: " + lv + "%"), true);
        return lv;
    }

    static int event(CommandContext<CommandSourceStack> c) {
        String name = StringArgumentType.getString(c, "name");
        var server = c.getSource().getServer();
        int lv = CorruptionManager.get(server).level;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) CorruptionManager.fire(p, name, lv);
        return 1;
    }

    static int purge(CommandContext<CommandSourceStack> c) {
        var server = c.getSource().getServer();
        List<Entity> kill = new ArrayList<>();
        for (ServerLevel l : server.getAllLevels())
            for (Entity en : l.getAllEntities())
                if (en instanceof InfectedEntity || en.getPersistentData().getBoolean(CorruptionManager.TAG)) kill.add(en);
        kill.forEach(Entity::discard);
        CorruptionManager.get(server).set(0);
        CorruptionManager.syncAll(server);
        c.getSource().sendSuccess(() -> Component.literal("§aASISTENTE-7 purgado... por ahora."), true);
        return 1;
    }
}
