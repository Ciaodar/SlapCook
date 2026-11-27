package com.slapcook.fabric;

import com.slapcook.SlapCookCommon;
import net.fabricmc.api.ModInitializer;

/**
 * Fabric entrypoint for SlapCook.
 */
public class SlapCookFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        SlapCookCommon.LOGGER.debug("SlapCook initialized");
    }
}
