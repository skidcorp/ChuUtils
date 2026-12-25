package dev.chustatsu;

/** Keeps TAB open after two quick presses, until two more. */
final class TabLock {
    private static final long NEVER = Long.MIN_VALUE;
    private boolean locked;
    private long lastPress = NEVER;

    void press(long nowMs, int windowMs) {
        if (lastPress != NEVER && nowMs - lastPress <= windowMs) {
            locked = !locked;
            // A third quick press starts a new pair instead of undoing this one.
            lastPress = NEVER;
        } else {
            lastPress = nowMs;
        }
    }

    boolean locked() {
        return locked;
    }

    void reset() {
        locked = false;
        lastPress = NEVER;
    }
}
