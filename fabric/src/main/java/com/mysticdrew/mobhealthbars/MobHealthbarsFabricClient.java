package com.mysticdrew.mobhealthbars;

import com.mysticdrew.mobhealthbars.config.HealthbarConfig;
import com.mysticdrew.mobhealthbars.net.HealthbarVisibilityPayload;
import com.mysticdrew.mobhealthbars.net.HiddenEntityCache;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

public class MobHealthbarsFabricClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        HealthbarConfig.load(FabricLoader.getInstance().getConfigDir());
        ClientPlayNetworking.registerGlobalReceiver(HealthbarVisibilityPayload.TYPE,
                (payload, context) -> HiddenEntityCache.set(payload.entityId(), payload.hidden()));
        ClientPlayConnectionEvents.DISCONNECT.register(
                (handler, client) -> HiddenEntityCache.clear());
    }
}
