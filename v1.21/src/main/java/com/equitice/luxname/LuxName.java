package com.equitice.luxname;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LuxName implements ClientModInitializer {
    public static final String MOD_ID = "luxname";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        RenameStorage.load();
        RenameStorage.registerTickListener();
        RenameCommand.register();
        LOGGER.info("LuxName loaded.");
    }
}
