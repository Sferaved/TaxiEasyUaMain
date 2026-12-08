package com.taxi.easy.ua.utils.notify;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class NotificationPermissionPromptPolicyTest {

    private static final long COOLDOWN = NotificationPermissionPromptPolicy.PROMPT_COOLDOWN_MS;
    private static final int ANDROID_13 = NotificationPermissionPromptPolicy.RUNTIME_NOTIFICATION_PERMISSION_SDK;
    private static final long NOW = 1_700_000_000_000L;

    @Test
    public void skipsSheetWhenNotificationsAlreadyEnabled() {
        assertFalse(show(ANDROID_13, true, false, 0, 0));
    }

    @Test
    public void onAndroid13DoesNotStackAppSheetBeforeSystemDialog() {
        assertFalse(show(ANDROID_13, false, false, 0, 0));
    }

    @Test
    public void onAndroid13DoesNotStackAppSheetRightAfterSystemDialog() {
        assertFalse(show(ANDROID_13, false, true, NOW - 60_000L, 0));
    }

    @Test
    public void onAndroid13ShowsSheetOnlyAfterCooldownWhenStillDenied() {
        assertTrue(show(ANDROID_13, false, true, NOW - COOLDOWN - 1, 0));
    }

    @Test
    public void dailyCooldownStillBlocksTheSheet() {
        assertFalse(show(ANDROID_13, false, true, NOW - COOLDOWN - 1, NOW - 60_000L));
    }

    @Test
    public void beforeAndroid13SheetIsTheOnlyPrompt() {
        assertTrue(show(32, false, false, 0, 0));
    }

    @Test
    public void beforeAndroid13RespectsDailyCooldown() {
        assertFalse(show(32, false, false, 0, NOW - 60_000L));
    }

    @Test
    public void legacyFlagWithoutTimestampCanShowTheSheetLater() {
        assertTrue(show(ANDROID_13, false, true, 0, 0));
    }

    private static boolean show(
            int sdk,
            boolean enabled,
            boolean requested,
            long requestedAt,
            long lastSheetAt) {
        return NotificationPermissionPromptPolicy.shouldShowAppSettingsSheet(
                sdk, enabled, requested, requestedAt, NOW, lastSheetAt, COOLDOWN);
    }
}
