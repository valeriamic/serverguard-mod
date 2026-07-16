package com.example.examplemod.recheck;

import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class RecheckRequestPacket {

    public RecheckRequestPacket() {
    }

    public static void encode(RecheckRequestPacket msg, net.minecraft.network.FriendlyByteBuf buf) {
        // no payload
    }

    public static RecheckRequestPacket decode(net.minecraft.network.FriendlyByteBuf buf) {
        return new RecheckRequestPacket();
    }

    public static void handle(RecheckRequestPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(ClientRecheckHandler::respondWithCurrentModList);
        ctx.setPacketHandled(true);
    }
}
