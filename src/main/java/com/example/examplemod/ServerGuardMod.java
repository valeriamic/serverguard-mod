package com.example.examplemod;

import com.example.examplemod.recheck.NetworkHandler;
import com.example.examplemod.recheck.RecheckScheduler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(ServerGuardMod.MODID)
public class ServerGuardMod {

    public static final String MODID = "serverguard";

    public ServerGuardMod() {
        net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get()
                .getModEventBus().addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(new RecheckScheduler());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        Config.register();
        NetworkHandler.register();
    }
}
