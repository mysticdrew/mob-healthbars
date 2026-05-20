package com.mysticdrew.mobhealthbars;

import net.fabricmc.api.ModInitializer;

public class MobHealthbarsFabric implements ModInitializer
{

    @Override
    public void onInitialize()
    {
        MobHealthbars.init();
    }
}
