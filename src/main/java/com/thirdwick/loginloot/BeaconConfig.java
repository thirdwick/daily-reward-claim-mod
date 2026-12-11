package com.thirdwick.loginloot;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;

public class BeaconConfig extends Config {
    @Switch(name = "Open reward picker when a link arrives", category = "Daily Beacon")
    public static boolean openPickerOnLink = true;

    @Switch(name = "Open reward page in browser if loading fails", category = "Daily Beacon")
    public static boolean browserFallback = false;

    public BeaconConfig() {
        super(new Mod(BeaconRewardsMod.NAME, ModType.UTIL_QOL), "loginloot.json");
        initialize();
    }
}
