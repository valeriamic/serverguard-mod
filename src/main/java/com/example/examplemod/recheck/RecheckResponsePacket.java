package com.example.examplemod.recheck;

import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class RecheckResponsePacket {

    private final List<String> modIds;
    private final List<String> resourcePackIds;

    public RecheckResponsePacket(List<String> modIds, List<String> resourcePackIds) {
        this.modIds = modIds;
        this.resourcePackIds = resourcePackIds;
    }

    public static void encode(RecheckResponsePacket msg, net.minecraft.network.FriendlyByteBuf buf) {
        buf.writeVarInt(msg.modIds.size());
        for (String id : msg.modIds) {
            buf.writeUtf(id, 256);
        }
        buf.writeVarInt(msg.resourcePackIds.size());
        for (String id : msg.resourcePackIds) {
            buf.writeUtf(id, 256);
        }
    }

    public static RecheckResponsePacket decode(net.minecraft.network.FriendlyByteBuf buf) {
        int modCount = buf.readVarInt();
        List<String> modIds = new ArrayList<>(modCount);
        for (int i = 0; i < modCount; i++) {
            modIds.add(buf.readUtf(256));
        }
        int packCount = buf.readVarInt();
        List<String> packIds = new ArrayList<>(packCount);
        for (int i = 0; i < packCount; i++) {
            packIds.add(buf.readUtf(256));
        }
        return new RecheckResponsePacket(modIds, packIds);
    }

    public static void handle(RecheckResponsePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        var player = ctx.getSender(); // ServerPlayer, null-safe check inside
        ctx.enqueueWork(() -> RecheckScheduler.onResponseReceived(player, msg.modIds, msg.resourcePackIds));
        ctx.setPacketHandled(true);
    }
}
