package com.slapcook.neoforge;

import com.slapcook.SlapCookCommon;
import com.slapcook.config.SlapCookConfig;
import com.slapcook.neoforge.config.SlapCookNeoForgeConfig;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

/**
 * NeoForge entrypoint for SlapCook.
 */
@Mod(SlapCookCommon.MOD_ID)
public class SlapCookNeoForge {

    public SlapCookNeoForge(IEventBus modEventBus, ModContainer modContainer) {
        SlapCookConfig.setProxy(SlapCookNeoForgeConfig.INSTANCE);
        modContainer.registerConfig(ModConfig.Type.COMMON, SlapCookNeoForgeConfig.SPEC);
        SlapCookCommon.LOGGER.debug("SlapCook initialized");
    }
}
