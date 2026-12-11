package com.thirdwick.loginloot;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

@Mod(modid = BeaconRewardsMod.MOD_ID, name = BeaconRewardsMod.NAME, version = BeaconRewardsMod.VERSION)
public class BeaconRewardsMod {
    public static final String MOD_ID = "loginloot";
    public static final String NAME = "Daily Beacon";
    public static final String VERSION = "1.0.0";
    public static BeaconConfig config;
    public static RewardFlow rewardFlow;

    @Mod.EventHandler
    public void initialize(FMLInitializationEvent event) {
        config = new BeaconConfig();
        rewardFlow = new RewardFlow();
        MinecraftForge.EVENT_BUS.register(rewardFlow);
        ClientCommandHandler.instance.registerCommand(new BeaconCommand());
    }
}
