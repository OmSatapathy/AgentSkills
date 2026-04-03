package com.lambdatest.saucedemo.config;

import org.aeonbits.owner.ConfigCache;

/**
 * Singleton accessor for FrameworkConfig.
 * Use ConfigManager.get() throughout the framework to read properties.
 */
public final class ConfigManager {

    private ConfigManager() {}

    public static FrameworkConfig get() {
        return ConfigCache.getOrCreate(FrameworkConfig.class);
    }
}
