package com.slapcook.neoforge.client;

import com.slapcook.SlapCookCommon;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/**
 * Client-only NeoForge entrypoint for SlapCook config screen registration.
 */
@Mod(value = SlapCookCommon.MOD_ID, dist = Dist.CLIENT)
public class SlapCookNeoForgeClient {

    public SlapCookNeoForgeClient(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
