package com.ashfalls;

import com.ashfalls.platform.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Shared entry point. Each loader calls {@link #init} once, before registries are filled. */
public final class Ashfalls {
    public static final String ID = "ashfalls";
    public static final Logger LOG = LoggerFactory.getLogger("Ashfalls");

    private static Platform platform;

    private Ashfalls() {
    }

    public static void init(Platform loaderPlatform) {
        platform = loaderPlatform;
        AshConfig.load();
    }

    public static Platform platform() {
        return platform;
    }
}
