package dev.chustatsu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TabLockTest {
    private final TabLock lock = new TabLock();

    @Test
    public void twoQuickPressesToggle() {
        lock.press(1000, 300);
        assertFalse(lock.locked());
        lock.press(1200, 300);
        assertTrue(lock.locked());
        lock.press(5000, 300);
        assertTrue(lock.locked(), "One press keeps the lock");
        lock.press(5300, 300);
        assertFalse(lock.locked());
    }

    @Test
    public void slowPressesDoNothing() {
        lock.press(1000, 300);
        lock.press(1301, 300);
        assertFalse(lock.locked());
        lock.press(1500, 300);
        assertTrue(lock.locked(), "The second press can start a new pair");
    }

    @Test
    public void thirdQuickPressDoesNotUndoTheLock() {
        lock.press(1000, 300);
        lock.press(1100, 300);
        lock.press(1200, 300);
        assertTrue(lock.locked());
    }

    @Test
    public void resetForgetsLockAndPendingPress() {
        lock.press(1000, 300);
        lock.press(1100, 300);
        lock.press(1200, 300);
        lock.reset();
        assertFalse(lock.locked());
        lock.press(1300, 300);
        assertFalse(lock.locked());
    }
}
