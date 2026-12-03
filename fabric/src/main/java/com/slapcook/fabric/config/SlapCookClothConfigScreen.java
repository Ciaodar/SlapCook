package com.slapcook.fabric.config;

import com.slapcook.config.SlapCookConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Client-only Cloth Config screen for SlapCook.
 */
public final class SlapCookClothConfigScreen {

    private SlapCookClothConfigScreen() {
    }

    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("title.slapcook.config"));

        builder.setSavingRunnable(SlapCookConfig::save);

        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("category.slapcook.general"));
        ConfigEntryBuilder entryBuilder = builder.entryBuilder();

        general.addEntry(entryBuilder.startIntField(Component.translatable("option.slapcook.hits_required"), SlapCookConfig.get().hitsRequired)
                .setDefaultValue(SlapCookConfig.DEFAULT_HITS_REQUIRED)
                .setMin(SlapCookConfig.MIN_HITS_REQUIRED)
                .setMax(SlapCookConfig.MAX_HITS_REQUIRED)
                .setTooltip(Component.translatable("option.slapcook.hits_required.tooltip"))
                .setSaveConsumer(val -> SlapCookConfig.get().hitsRequired = val)
                .build());

        return builder.build();
    }
}
