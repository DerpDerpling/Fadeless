package derp.fadeless;

import derp.fadeless.command.FadelessCommands;
import derp.fadeless.config.FadelessConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Fadeless {
    public static final String MOD_ID = "fadeless";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public void onInitialize() {
        String loader = "Fabric";
        LOGGER.info("Loading Fadeless {}", loader);
        FadelessConfig.load();
        FadelessCommands.register();
    }
}
