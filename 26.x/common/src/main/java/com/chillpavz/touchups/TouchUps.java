package com.chillpavz.touchups;

import com.chillpavz.touchups.config.TouchUpsConfig;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Loader-independent entry point. Each loader calls {@link #init()} once, before registration. */
public final class TouchUps {
    public static final String MOD_ID = "touchups";
    public static final String MOD_NAME = "Touch Ups";
    public static final Logger LOG = LoggerFactory.getLogger(MOD_NAME);

    private TouchUps() {
    }

    public static void init() {
        TouchUpsConfig.load();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
