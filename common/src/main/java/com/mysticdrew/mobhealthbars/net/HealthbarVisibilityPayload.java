package com.mysticdrew.mobhealthbars.net;

import com.mysticdrew.mobhealthbars.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/**
 * Server to client. Reports whether one entity's health bar is hidden.
 */
public record HealthbarVisibilityPayload(int entityId, boolean hidden) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<HealthbarVisibilityPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    Identifier.fromNamespaceAndPath(Constants.MOD_ID, "healthbar_visibility"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HealthbarVisibilityPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, HealthbarVisibilityPayload::entityId,
                    ByteBufCodecs.BOOL, HealthbarVisibilityPayload::hidden,
                    HealthbarVisibilityPayload::new);

    @Override
    public CustomPacketPayload.Type<HealthbarVisibilityPayload> type()
    {
        return TYPE;
    }
}
