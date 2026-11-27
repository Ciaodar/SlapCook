package com.slapcook.neoforge;

import com.slapcook.SlapCookCommon;
import net.neoforged.fml.common.Mod;

/**
 * NeoForge entrypoint for SlapCook.
 */
@Mod(SlapCookCommon.MOD_ID)
public class SlapCookNeoForge {

    public SlapCookNeoForge() {
        SlapCookCommon.LOGGER.debug("SlapCook initialized");
    }
}
