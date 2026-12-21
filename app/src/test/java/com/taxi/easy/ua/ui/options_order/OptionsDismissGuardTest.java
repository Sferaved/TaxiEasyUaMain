package com.taxi.easy.ua.ui.options_order;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Mantis #136: «Назад» после ухода с опций не должен снова сохранять заказ. */
public class OptionsDismissGuardTest {

    @Test
    public void canHandleDismiss_onlyWhileOptionsScreenIsAlive() {
        assertTrue(OptionsDismissGuard.canHandleDismiss(true, true));
        assertFalse(OptionsDismissGuard.canHandleDismiss(true, false));
        assertFalse(OptionsDismissGuard.canHandleDismiss(false, true));
        assertFalse(OptionsDismissGuard.canHandleDismiss(false, false));
    }

    @Test
    public void needsDatabaseReopen_whenClosedOrMissing() {
        assertTrue(OptionsDismissGuard.needsDatabaseReopen(false));
        assertFalse(OptionsDismissGuard.needsDatabaseReopen(true));
    }
}
