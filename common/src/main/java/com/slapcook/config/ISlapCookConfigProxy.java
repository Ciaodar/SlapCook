package com.slapcook.config;

/**
 * Platform-specific configuration proxy so loaders can supply native config values.
 */
public interface ISlapCookConfigProxy {
    int getHitsRequired();
}
