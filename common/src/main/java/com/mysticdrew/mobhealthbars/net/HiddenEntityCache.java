package com.mysticdrew.mobhealthbars.net;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Client-side store of which entities have their health bar hidden, keyed by
 * entity network id. Written by the network thread when a
 * HealthbarVisibilityPayload arrives, read by the render thread, cleared on
 * disconnect. Concurrent because of those two threads.
 */
public final class HiddenEntityCache
{
    private static final Map<Integer, Boolean> HIDDEN = new ConcurrentHashMap<>();

    private HiddenEntityCache()
    {
    }

    public static void set(int entityId, boolean hidden)
    {
        HIDDEN.put(entityId, hidden);
    }

    public static boolean isHidden(int entityId)
    {
        return Boolean.TRUE.equals(HIDDEN.get(entityId));
    }

    public static void clear()
    {
        HIDDEN.clear();
    }
}
