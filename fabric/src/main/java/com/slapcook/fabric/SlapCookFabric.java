package com.slapcook.fabric;

import com.slapcook.SlapCookCommon;
import com.slapcook.config.SlapCookConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Fabric entrypoint for SlapCook.
 */
public class SlapCookFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        SlapCookConfig.init(FabricLoader.getInstance().getConfigDir().toFile());
        SlapCookCommon.LOGGER.debug("SlapCook initialized");
    }
}
