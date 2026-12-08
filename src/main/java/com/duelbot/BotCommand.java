package com.duelbot;

import java.util.Arrays;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class BotCommand {
    private BotCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("duelbot")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("spawn")
                        .executes(ctx -> spawn(ctx.getSource(), "iron", "normal", 1))
                        .then(Commands.argument("kit", StringArgumentType.word())
                                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(Kits.names(), b))
                                .executes(ctx -> spawn(ctx.getSource(), StringArgumentType.getString(ctx, "kit"), "normal", 1))
                                .then(Commands.argument("difficulty", StringArgumentType.word())
                                        .suggests((ctx, b) -> SharedSuggestionProvider.suggest(
                                                Arrays.stream(Skill.values()).map(Skill::id), b))
                                        .executes(ctx -> spawn(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "kit"),
                                                StringArgumentType.getString(ctx, "difficulty"), 1))
                                        .then(Commands.argument("count", IntegerArgumentType.integer(1, 20))
                                                .executes(ctx -> spawn(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "kit"),
                                                        StringArgumentType.getString(ctx, "difficulty"),
                                                        IntegerArgumentType.getInteger(ctx, "count")))))))
                .then(Commands.literal("clear").executes(ctx -> clear(ctx.getSource())))
                .then(Commands.literal("kits").executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "Kits: " + String.join(", ", Kits.names())
                                    + " | Difficulties: easy, normal, hard"), false);
                    return 1;
                })));
    }

    private static int spawn(CommandSourceStack src, String kit, String difficulty, int count) throws CommandSyntaxException {
        Skill skill = Skill.byName(difficulty);
        if (skill == null) {
            src.sendFailure(Component.literal("Unknown difficulty '" + difficulty + "'. Use easy, normal or hard."));
            return 0;
        }
        if (!Kits.names().contains(kit.toLowerCase())) {
            src.sendFailure(Component.literal("Unknown kit '" + kit + "'. Use /duelbot kits to list them."));
            return 0;
        }

        ServerPlayer player = src.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        Vec3 forward = Vec3.atLowerCornerOf(player.getDirection().getNormal()).scale(5.0);
        Vec3 side = Vec3.atLowerCornerOf(player.getDirection().getClockWise().getNormal());

        int spawned = 0;
        for (int i = 0; i < count; i++) {
            BotEntity bot = ModEntities.BOT.get().create(level);
            if (bot == null) continue;
            double offset = (i - (count - 1) / 2.0) * 1.5;
            Vec3 pos = player.position().add(forward).add(side.scale(offset));
            bot.moveTo(pos.x, pos.y, pos.z, player.getYRot() + 180.0F, 0.0F);
            Kits.apply(bot, kit);
            bot.setSkill(skill);
            level.addFreshEntity(bot);
            spawned++;
        }

        final int n = spawned;
        src.sendSuccess(() -> Component.literal("Spawned " + n + " bot(s) [" + kit + ", " + skill.id() + "]"), true);
        return spawned;
    }

    private static int clear(CommandSourceStack src) {
        int removed = 0;
        for (ServerLevel level : src.getServer().getAllLevels()) {
            for (BotEntity bot : level.getEntities(ModEntities.BOT.get(), e -> true)) {
                bot.discard();
                removed++;
            }
        }
        final int n = removed;
        src.sendSuccess(() -> Component.literal("Removed " + n + " bot(s)"), true);
        return removed;
    }
}
