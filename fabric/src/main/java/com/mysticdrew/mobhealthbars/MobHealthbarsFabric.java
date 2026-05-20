package com.mysticdrew.mobhealthbars;

import com.mysticdrew.mobhealthbars.hide.HideMarkerReader;
import com.mysticdrew.mobhealthbars.net.HealthbarVisibilityPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.world.entity.LivingEntity;

public class MobHealthbarsFabric implements ModInitializer
{
    @Override
    public void onInitialize()
    {
        MobHealthbars.init();
        PayloadTypeRegistry.clientboundPlay().register(
                HealthbarVisibilityPayload.TYPE, HealthbarVisibilityPayload.STREAM_CODEC);
        EntityTrackingEvents.START_TRACKING.register((trackedEntity, player) ->
        {
            if (trackedEntity instanceof LivingEntity living)
            {
                boolean hidden = HideMarkerReader.isHidden(living);
                ServerPlayNetworking.send(player,
                        new HealthbarVisibilityPayload(living.getId(), hidden));
            }
        });
    }
}
