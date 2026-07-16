package com.example.examplemod.recheck;

import com.example.examplemod.Config;
import com.example.examplemod.Violations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RecheckScheduler {

    private static final Map<UUID, Long> nextCheckAtTick = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> pendingSince = new ConcurrentHashMap<>();
    private static long tickCounter = 0;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        tickCounter++;

        for (ServerPlayer player : allOnlinePlayers()) {
            UUID id = player.getUUID();

            Long pendingAt = pendingSince.get(id);
            if (pendingAt != null) {
                long elapsedTicks = tickCounter - pendingAt;
                if (elapsedTicks > Config.responseTimeoutSeconds.get() * 20L) {
                    Violations.report(player, "recheck-timeout",
                            "did not respond to mod-list recheck within " + Config.responseTimeoutSeconds.get() + "s");
                    pendingSince.remove(id);
                    scheduleNext(id);
                }
                continue;
            }

            Long dueAt = nextCheckAtTick.get(id);
            if (dueAt == null) {
                scheduleFirstCheck(id);
                continue;
            }

            if (tickCounter >= dueAt) {
                NetworkHandler.CHANNEL.send(
                        net.minecraftforge.network.PacketDistributor.PLAYER.with(() -> player),
                        new RecheckRequestPacket());
                pendingSince.put(id, tickCounter);
            }
        }

        Set<UUID> online = new HashSet<>();
        for (ServerPlayer p : allOnlinePlayers()) online.add(p.getUUID());
        nextCheckAtTick.keySet().retainAll(online);
        pendingSince.keySet().retainAll(online);
    }

    private static void scheduleNext(UUID playerId) {
        int minSec = Config.minIntervalSeconds.get();
        int maxSec = Config.maxIntervalSeconds.get();
        int delaySec = minSec + (int) (Math.random() * Math.max(1, (maxSec - minSec)));
        nextCheckAtTick.put(playerId, tickCounter + (delaySec * 20L));
    }

    private static void scheduleFirstCheck(UUID playerId) {
        int delaySec = 3 + (int) (Math.random() * 3);
        nextCheckAtTick.put(playerId, tickCounter + (delaySec * 20L));
    }

    public static void onResponseReceived(@Nullable ServerPlayer player, List<String> reportedModIds, List<String> reportedResourcePackIds) {
        if (player == null) return;
        pendingSince.remove(player.getUUID());
        scheduleNext(player.getUUID());

        List<? extends String> allowedMods = Config.allowedModIds.get();
        for (String modId : reportedModIds) {
            if (!allowedMods.contains(modId)) {
                Violations.report(player, "recheck-mod-not-whitelisted",
                        "reported mod not in whitelist: " + modId);
            }
        }

        List<? extends String> allowedPacks = Config.allowedResourcePackIds.get();
        for (String packId : reportedResourcePackIds) {
            if (!allowedPacks.contains(packId)) {
                Violations.report(player, "recheck-resourcepack-not-whitelisted",
                        "reported resource pack not in whitelist: " + packId);
            }
        }
    }

    private static Iterable<ServerPlayer> allOnlinePlayers() {
        var server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
        if (server == null) return List.of();
        return server.getPlayerList().getPlayers();
    }
}
