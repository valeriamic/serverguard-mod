package com.example.examplemod.recheck;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkHandler {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("serverguard", "recheck"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    private static int id = 0;

    public static void register() {
        CHANNEL.registerMessage(id++, RecheckRequestPacket.class,
                RecheckRequestPacket::encode, RecheckRequestPacket::decode, RecheckRequestPacket::handle);

        CHANNEL.registerMessage(id++, RecheckResponsePacket.class,
                RecheckResponsePacket::encode, RecheckResponsePacket::decode, RecheckResponsePacket::handle);
    }
}
