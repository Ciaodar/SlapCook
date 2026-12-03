package com.slapcook.neoforge.config;

import com.slapcook.config.ISlapCookConfigProxy;
import com.slapcook.config.SlapCookConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * NeoForge ModConfigSpec configuration proxy for SlapCook.
 */
public final class SlapCookNeoForgeConfig implements ISlapCookConfigProxy {

    public static final ModConfigSpec SPEC;
    public static final SlapCookNeoForgeConfig INSTANCE;

    public final ModConfigSpec.IntValue hitsRequired;

    private SlapCookNeoForgeConfig(ModConfigSpec.Builder builder) {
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
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        INSTANCE = new SlapCookNeoForgeConfig(builder);
        SPEC = builder.build();
    }
}
