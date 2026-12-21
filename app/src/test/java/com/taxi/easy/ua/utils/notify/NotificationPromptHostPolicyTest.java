package com.taxi.easy.ua.utils.notify;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Запрос уведомлений не должен открывать отдельный чёрный экран, пока приложение на виду. */
public class NotificationPromptHostPolicyTest {

    @Test
    public void showsOnCallerWhenCallerIsTheScreen() {
        assertEquals(
                NotificationPromptHostPolicy.Host.CONTEXT_ACTIVITY,
                NotificationPromptHostPolicy.choose(true, true));
        assertEquals(
                NotificationPromptHostPolicy.Host.CONTEXT_ACTIVITY,
                NotificationPromptHostPolicy.choose(true, false));
    }

    @Test
    public void showsOnVisibleScreenWhenCheckRunsInBackground() {
        assertEquals(
                NotificationPromptHostPolicy.Host.FOREGROUND_ACTIVITY,
                NotificationPromptHostPolicy.choose(false, true));
    }

    @Test
    public void usesHostWindowOnlyWhenNoScreenIsOpen() {
        assertEquals(
                NotificationPromptHostPolicy.Host.DIALOG_HOST,
                NotificationPromptHostPolicy.choose(false, false));
    }

    @Test
    public void foregroundScreenMustBeAlive() {
        assertTrue(NotificationPromptHostPolicy.isUsableForeground(true, false, false));
        assertFalse(NotificationPromptHostPolicy.isUsableForeground(false, false, false));
        assertFalse(NotificationPromptHostPolicy.isUsableForeground(true, true, false));
        assertFalse(NotificationPromptHostPolicy.isUsableForeground(true, false, true));
    }
}
