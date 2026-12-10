package dev.turbobee202.advancementweather;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class AdvancementWeatherClient implements ClientModInitializer {
    public static final String MOD_ID = "advancement_weather_tracker";
    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(MOD_ID, "controls")
    );

    public static KeyMapping DISMISS_ALERT_KEY;

    @Override
    public void onInitializeClient() {
        AdvancementWeatherConfig.load();

        DISMISS_ALERT_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.advancement_weather_tracker.dismiss_thunder_alert",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_H,
                KEY_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            AdvancementWeatherState.tick(client);
            while (DISMISS_ALERT_KEY.consumeClick()) {
                AdvancementWeatherState.dismissAlert();
            }
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> AdvancementWeatherState.reset());

        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(MOD_ID, "weather_hud"),
                AdvancementWeatherRenderer::render
        );
    }
}
