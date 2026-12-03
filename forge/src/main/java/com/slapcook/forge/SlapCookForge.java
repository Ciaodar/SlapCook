package com.slapcook.forge;

import com.slapcook.SlapCookCommon;
import com.slapcook.config.SlapCookConfig;
import com.slapcook.forge.config.SlapCookForgeConfig;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

/**
 * Forge entrypoint for SlapCook.
 */
@Mod(SlapCookCommon.MOD_ID)
public class SlapCookForge {

    public SlapCookForge() {
        SlapCookConfig.setProxy(SlapCookForgeConfig.INSTANCE);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, SlapCookForgeConfig.SPEC);
        SlapCookCommon.LOGGER.debug("SlapCook initialized");
    }
}
