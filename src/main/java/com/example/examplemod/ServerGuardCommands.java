package com.example.examplemod;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * /serverguard allowmod add|remove|list <id>
 * /serverguard allowpack add|remove|list <id>
 * /serverguard logonly <true|false>
 * /serverguard ban <true|false>
 * /serverguard reload
 *
 * Requires op permission level 3 (same as e.g. /op, /ban) — adjust
 * PERMISSION_LEVEL below if you want a different threshold.
 */
@Mod.EventBusSubscriber(modid = ServerGuardMod.MODID)
public class ServerGuardCommands {

    private static final int PERMISSION_LEVEL = 3;

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();

        dispatcher.register(Commands.literal("serverguard")
                .requires(src -> src.hasPermission(PERMISSION_LEVEL))

                .then(Commands.literal("allowmod")
                        .then(Commands.literal("add")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(ctx -> addToList(ctx.getSource(), Config.allowedModIds,
                                                StringArgumentType.getString(ctx, "id"), "allowedModIds"))))
                        .then(Commands.literal("addbulk")
                                .then(Commands.argument("ids", StringArgumentType.greedyString())
                                        .executes(ctx -> addBulkToList(ctx.getSource(), Config.allowedModIds,
                                                StringArgumentType.getString(ctx, "ids"), "allowedModIds"))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(ctx -> removeFromList(ctx.getSource(), Config.allowedModIds,
                                                StringArgumentType.getString(ctx, "id"), "allowedModIds"))))
                        .then(Commands.literal("removebulk")
                                .then(Commands.argument("ids", StringArgumentType.greedyString())
                                        .executes(ctx -> removeBulkFromList(ctx.getSource(), Config.allowedModIds,
                                                StringArgumentType.getString(ctx, "ids"), "allowedModIds"))))
                        .then(Commands.literal("list")
                                .executes(ctx -> listValues(ctx.getSource(), Config.allowedModIds, "allowed mods"))))

                .then(Commands.literal("allowpack")
                        .then(Commands.literal("add")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(ctx -> addToList(ctx.getSource(), Config.allowedResourcePackIds,
                                                StringArgumentType.getString(ctx, "id"), "allowedResourcePackIds"))))
                        .then(Commands.literal("addbulk")
                                .then(Commands.argument("ids", StringArgumentType.greedyString())
                                        .executes(ctx -> addBulkToList(ctx.getSource(), Config.allowedResourcePackIds,
                                                StringArgumentType.getString(ctx, "ids"), "allowedResourcePackIds"))))
                        .then(Commands.literal("remove")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .executes(ctx -> removeFromList(ctx.getSource(), Config.allowedResourcePackIds,
                                                StringArgumentType.getString(ctx, "id"), "allowedResourcePackIds"))))
                        .then(Commands.literal("removebulk")
                                .then(Commands.argument("ids", StringArgumentType.greedyString())
                                        .executes(ctx -> removeBulkFromList(ctx.getSource(), Config.allowedResourcePackIds,
                                                StringArgumentType.getString(ctx, "ids"), "allowedResourcePackIds"))))
                        .then(Commands.literal("list")
                                .executes(ctx -> listValues(ctx.getSource(), Config.allowedResourcePackIds, "allowed resource packs"))))

                .then(Commands.literal("logonly")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(ctx -> {
                                    boolean value = BoolArgumentType.getBool(ctx, "value");
                                    Config.logOnly.set(value);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "[ServerGuard] logOnly = " + value +
                                                    (value ? " (no automatic actions will run)" : " (actions are now LIVE)")), true);
                                    return 1;
                                })))

                .then(Commands.literal("ban")
                        .then(Commands.argument("value", BoolArgumentType.bool())
                                .executes(ctx -> {
                                    boolean value = BoolArgumentType.getBool(ctx, "value");
                                    Config.banOnViolation.set(value);
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            "[ServerGuard] banOnViolation = " + value), true);
                                    return 1;
                                })))

                .then(Commands.literal("reload")
                        .executes(ctx -> {
                            // ForgeConfigSpec-backed configs auto-reload on external file edits via
                            // NightConfig's file watcher, and every command above already persists
                            // immediately via .set(). This exists mainly as an explicit confirmation
                            // + a place to hook a forced re-read if you ever change that behaviour.
                            ctx.getSource().sendSuccess(() -> Component.literal(
                                    "[ServerGuard] Config is live — allowedModIds=" + Config.allowedModIds.get().size() +
                                            " entries, allowedResourcePackIds=" + Config.allowedResourcePackIds.get().size() +
                                            " entries, logOnly=" + Config.logOnly.get() +
                                            ", banOnViolation=" + Config.banOnViolation.get()), true);
                            return 1;
                        }))
        );
    }

    private static int addBulkToList(CommandSourceStack src, net.minecraftforge.common.ForgeConfigSpec.ConfigValue<List<? extends String>> configValue,
                                      String rawIds, String label) {
        List<String> current = new ArrayList<>(configValue.get());
        int added = 0, skipped = 0;
        for (String raw : rawIds.split(",")) {
            String id = raw.trim();
            if (id.isEmpty()) continue;
            if (current.contains(id)) {
                skipped++;
                continue;
            }
            current.add(id);
            added++;
        }
        configValue.set(current);
        int finalAdded = added, finalSkipped = skipped;
        src.sendSuccess(() -> Component.literal("[ServerGuard] Added " + finalAdded + " id(s) to " + label +
                (finalSkipped > 0 ? " (" + finalSkipped + " already present, skipped)" : "") +
                " — " + current.size() + " total"), true);
        return 1;
    }

    private static int removeBulkFromList(CommandSourceStack src, net.minecraftforge.common.ForgeConfigSpec.ConfigValue<List<? extends String>> configValue,
                                           String rawIds, String label) {
        List<String> current = new ArrayList<>(configValue.get());
        int removed = 0, notFound = 0;
        for (String raw : rawIds.split(",")) {
            String id = raw.trim();
            if (id.isEmpty()) continue;
            if (current.remove(id)) {
                removed++;
            } else {
                notFound++;
            }
        }
        configValue.set(current);
        int finalRemoved = removed, finalNotFound = notFound;
        src.sendSuccess(() -> Component.literal("[ServerGuard] Removed " + finalRemoved + " id(s) from " + label +
                (finalNotFound > 0 ? " (" + finalNotFound + " not found, skipped)" : "") +
                " — " + current.size() + " remaining"), true);
        return 1;
    }

    private static int addToList(CommandSourceStack src, net.minecraftforge.common.ForgeConfigSpec.ConfigValue<List<? extends String>> configValue,
                                  String id, String label) {
        List<String> current = new ArrayList<>(configValue.get());
        if (current.contains(id)) {
            src.sendFailure(Component.literal("[ServerGuard] '" + id + "' is already in " + label));
            return 0;
        }
        current.add(id);
        configValue.set(current);
        src.sendSuccess(() -> Component.literal("[ServerGuard] Added '" + id + "' to " + label + " (" + current.size() + " total)"), true);
        return 1;
    }

    private static int removeFromList(CommandSourceStack src, net.minecraftforge.common.ForgeConfigSpec.ConfigValue<List<? extends String>> configValue,
                                       String id, String label) {
        List<String> current = new ArrayList<>(configValue.get());
        if (!current.remove(id)) {
            src.sendFailure(Component.literal("[ServerGuard] '" + id + "' was not in " + label));
            return 0;
        }
        configValue.set(current);
        src.sendSuccess(() -> Component.literal("[ServerGuard] Removed '" + id + "' from " + label + " (" + current.size() + " remaining)"), true);
        return 1;
    }

    private static int listValues(CommandSourceStack src, net.minecraftforge.common.ForgeConfigSpec.ConfigValue<List<? extends String>> configValue,
                                   String label) {
        List<? extends String> values = configValue.get();
        String joined = values.isEmpty() ? "(empty)" : String.join(", ", values);
        src.sendSuccess(() -> Component.literal("[ServerGuard] " + label + ": " + joined), false);
        return 1;
    }
}
