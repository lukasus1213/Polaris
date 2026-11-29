package dev.fakebombs.client;

import java.util.UUID;

/**
 * Client-only state. The marker is visual only: it never sends packets,
 * damages entities, changes blocks, or creates an in-world explosive.
 */
public final class FakeBombsState {
    private static UUID markedPlayer;
    private static long expiresAtMillis;

    private FakeBombsState() {}

    public static void activate(UUID playerId) {
        markedPlayer = playerId;
        expiresAtMillis = System.currentTimeMillis() + 60_000L;
    }

    public static void clear() {
        markedPlayer = null;
        expiresAtMillis = 0L;
    }

    public static void tick() {
        if (markedPlayer != null && remainingMillis() <= 0L) {
            clear();
        }
    }

    public static boolean isActive() {
        return markedPlayer != null && remainingMillis() > 0L;
    }

    public static UUID markedPlayer() {
        return isActive() ? markedPlayer : null;
    }

    public static int remainingSeconds() {
        return (int) Math.max(0L, (remainingMillis() + 999L) / 1000L);
    }

    private static long remainingMillis() {
        return expiresAtMillis - System.currentTimeMillis();
    }
}
