package com.example.examplemod.recheck;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModList;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ClientRecheckHandler {

    public static void respondWithCurrentModList() {
        List<String> modIds = ModList.get().getMods().stream()
                .map(info -> info.getModId())
                .collect(Collectors.toList());

        List<String> resourcePackIds = new ArrayList<>();
        try {
            resourcePackIds.addAll(Minecraft.getInstance().getResourcePackRepository().getSelectedIds());
        } catch (Exception ignored) {
            // Client not fully initialised (shouldn't normally happen once in-game), send empty list rather than crash.
        }

        NetworkHandler.CHANNEL.sendToServer(new RecheckResponsePacket(modIds, resourcePackIds));
    }
}
