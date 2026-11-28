package dev.applelauncher.client;

import dev.applelauncher.client.core.AppleClient;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Fabric client entrypoint for Apple Client.
 *
 * <p>Deliberately thin: all real work happens inside {@link AppleClient#boot()},
 * which is fully crash-guarded. If the kernel fails to boot, the game keeps
 * running as vanilla and the failure is logged.</p>
 */
public final class AppleLauncherClient implements ClientModInitializer {

    public static final String MOD_ID = "applelauncherclient";
    public static final String MOD_NAME = "Apple Client";

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

    @Override
    public void onInitializeClient() {
        try {
            AppleClient.boot();
        } catch (Throwable t) {
            // Never let a client-framework failure take down the game.
            LOGGER.error("[AppleClient] Kernel failed to boot — running without Apple Client.", t);
        }
    }
}
