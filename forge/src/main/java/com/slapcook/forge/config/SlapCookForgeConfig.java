package com.slapcook.forge.config;

import com.slapcook.config.ISlapCookConfigProxy;
import com.slapcook.config.SlapCookConfig;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Forge ForgeConfigSpec configuration proxy for SlapCook.
 */
public final class SlapCookForgeConfig implements ISlapCookConfigProxy {

    public static final ForgeConfigSpec SPEC;
    public static final SlapCookForgeConfig INSTANCE;

    public final ForgeConfigSpec.IntValue hitsRequired;

    private SlapCookForgeConfig(ForgeConfigSpec.Builder builder) {
        builder.push("general");
        this.hitsRequired = builder
                .comment("Number of fire extinguishes or lava slaps required to cook 1 food item.")
                .defineInRange(
                        "hitsRequired",
                        SlapCookConfig.DEFAULT_HITS_REQUIRED,
                        SlapCookConfig.MIN_HITS_REQUIRED,
                        SlapCookConfig.MAX_HITS_REQUIRED
                );
        builder.pop();
    }

    @Override
    public int getHitsRequired() {
        return this.hitsRequired.get();
    }

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        INSTANCE = new SlapCookForgeConfig(builder);
        SPEC = builder.build();
    }
}
