package com.slapcook.forge;

import com.slapcook.SlapCookCommon;
import net.minecraftforge.fml.common.Mod;

/**
 * Forge entrypoint for SlapCook.
 */
@Mod(SlapCookCommon.MOD_ID)
public class SlapCookForge {

    public SlapCookForge() {
        SlapCookCommon.LOGGER.debug("SlapCook initialized");
    }
}
