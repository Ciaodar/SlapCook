package com.slapcook.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.slapcook.SlapCookCommon;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Shared configuration for SlapCook with GSON persistence and platform proxy support.
 */
public final class SlapCookConfig {

    public static final int DEFAULT_HITS_REQUIRED = 3;
    public static final int MIN_HITS_REQUIRED = 1;
    public static final int MAX_HITS_REQUIRED = 64;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static volatile ISlapCookConfigProxy proxy;
    private static File configFile;
    private static SlapCookConfig instance = new SlapCookConfig();

    public int hitsRequired = DEFAULT_HITS_REQUIRED;

    /**
     * Registers a platform-specific config proxy.
     */
    public static void setProxy(ISlapCookConfigProxy configProxy) {
        proxy = configProxy;
    }

    /**
     * Initializes the GSON config file location inside {@code configDir} and loads values.
     */
    public static void init(File configDir) {
        configFile = new File(configDir, "slapcook.json");
        load();
    }

    /**
     * Returns the active GSON-backed config instance.
     */
    public static SlapCookConfig get() {
        return instance;
    }

    /**
     * Returns the configured hits required, clamped to {@code [MIN_HITS_REQUIRED, MAX_HITS_REQUIRED]}.
     */
    public static int getHitsRequired() {
        int raw = proxy != null ? proxy.getHitsRequired() : instance.hitsRequired;
        return clampHitsRequired(raw);
    }

    /**
     * Loads config values from {@code slapcook.json}, writing defaults if the file does not exist.
     */
    public static void load() {
        if (configFile == null) {
            return;
        }
        if (!configFile.exists()) {
            instance.hitsRequired = clampHitsRequired(instance.hitsRequired);
            save();
            return;
        }
        try (FileReader reader = new FileReader(configFile, StandardCharsets.UTF_8)) {
            SlapCookConfig loaded = GSON.fromJson(reader, SlapCookConfig.class);
            if (loaded != null) {
                instance = loaded;
            }
            instance.hitsRequired = clampHitsRequired(instance.hitsRequired);
        } catch (IOException | JsonParseException e) {
            SlapCookCommon.LOGGER.warn("Failed to load SlapCook config from {}", configFile, e);
            instance.hitsRequired = clampHitsRequired(instance.hitsRequired);
        }
    }

    /**
     * Saves the current config values to {@code slapcook.json}.
     */
    public static void save() {
        if (configFile == null) {
            return;
        }
        instance.hitsRequired = clampHitsRequired(instance.hitsRequired);
        File parent = configFile.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            SlapCookCommon.LOGGER.warn("Failed to create config directory {}", parent);
            return;
        }
        try (FileWriter writer = new FileWriter(configFile, StandardCharsets.UTF_8)) {
            GSON.toJson(instance, writer);
        } catch (IOException e) {
            SlapCookCommon.LOGGER.warn("Failed to save SlapCook config to {}", configFile, e);
        }
    }

    private static int clampHitsRequired(int value) {
        return Math.max(MIN_HITS_REQUIRED, Math.min(MAX_HITS_REQUIRED, value));
    }
}
