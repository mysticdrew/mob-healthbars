package com.mysticdrew.mobhealthbars;

import com.mysticdrew.mobhealthbars.config.HealthbarConfig;
import com.mysticdrew.mobhealthbars.hide.HideMarkerReader;
import com.mysticdrew.mobhealthbars.net.HealthbarVisibilityPayload;
import com.mysticdrew.mobhealthbars.net.HiddenEntityCache;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(Constants.MOD_ID)
public class MobHealthbarsNeoForge
{
    public MobHealthbarsNeoForge(IEventBus eventBus)
    {
        MobHealthbars.init();
        eventBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::onStartTracking);
        if (FMLEnvironment.getDist() == Dist.CLIENT)
        {
            HealthbarConfig.load(FMLPaths.CONFIGDIR.get());
            NeoForge.EVENT_BUS.addListener(this::onClientLoggingOut);
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event)
    {
        // optional() so a client with this mod can still join a NeoForge server
        // that does not have it - the channel is not treated as required.
        PayloadRegistrar registrar = event.registrar("1").optional();
        registrar.playToClient(HealthbarVisibilityPayload.TYPE, HealthbarVisibilityPayload.STREAM_CODEC,
                (payload, context) -> HiddenEntityCache.set(payload.entityId(), payload.hidden()));
    }

    private void onStartTracking(PlayerEvent.StartTracking event)
    {
        if (event.getTarget() instanceof LivingEntity living
                && event.getEntity() instanceof ServerPlayer serverPlayer)
        {
            boolean hidden = HideMarkerReader.isHidden(living);
            PacketDistributor.sendToPlayer(serverPlayer,
                    new HealthbarVisibilityPayload(living.getId(), hidden));
        }
    }

    private void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event)
    {
        HiddenEntityCache.clear();
    }
}
