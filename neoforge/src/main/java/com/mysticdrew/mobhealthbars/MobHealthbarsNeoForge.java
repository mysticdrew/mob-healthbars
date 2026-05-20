package com.mysticdrew.mobhealthbars;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class MobHealthbarsNeoForge
{

    public MobHealthbarsNeoForge(IEventBus eventBus)
    {
        MobHealthbars.init();
    }
}
