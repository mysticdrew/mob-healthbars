package com.mysticdrew.mobhealthbars;

/**
 * Shared client entry point. Called once from each loader module.
 */
public final class MobHealthbars
{
    private MobHealthbars()
    {
    }

    public static void init()
    {
        Constants.LOG.info("{} initializing", Constants.MOD_NAME);
    }
}
