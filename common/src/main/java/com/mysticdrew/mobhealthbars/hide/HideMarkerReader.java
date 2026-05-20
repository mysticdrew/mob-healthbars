package com.mysticdrew.mobhealthbars.hide;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.CustomData;

/**
 * Server-side read of the hide marker from an entity's custom data NBT. The
 * marker is the boolean key "mobhealthbars:hidden" inside the entity's
 * CUSTOM_DATA compound. Datapacks, commands, and other mods set it; this mod
 * only reads it.
 */
public final class HideMarkerReader
{
    public static final String HIDE_KEY = "mobhealthbars:hidden";

    private HideMarkerReader()
    {
    }

    public static boolean isHidden(LivingEntity entity)
    {
        CustomData data = entity.get(DataComponents.CUSTOM_DATA);
        if (data == null || data.isEmpty())
        {
            return false;
        }
        CompoundTag tag = data.copyTag();
        return tag.getBooleanOr(HIDE_KEY, false);
    }
}
