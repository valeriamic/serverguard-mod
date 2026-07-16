package com.example.examplemod;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;

public class Violations {

    private static final Logger LOGGER = LogUtils.getLogger();

    public static void report(Player player, String checkName, String detail) {
        String line = String.format("[ServerGuard] %s | check=%s | %s", player.getName().getString(), checkName, detail);
        LOGGER.warn(line);

        if (Config.logOnly.get()) {
            return;
        }

        MinecraftServer server = player.getServer();
        if (server == null) return;

        String playerName = player.getName().getString();
        String alert = Config.alertCommand.get()
                .replace("%player%", playerName)
                .replace("%reason%", detail);
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), alert);

        if (Config.banOnViolation.get()) {
            String ban = Config.banCommand.get()
                    .replace("%player%", playerName)
                    .replace("%reason%", detail);
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), ban);
        }
    }
}
