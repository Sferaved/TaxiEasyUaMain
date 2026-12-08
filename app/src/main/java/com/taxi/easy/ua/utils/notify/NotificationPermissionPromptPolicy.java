package com.taxi.easy.ua.utils.notify;

/**
 * На Android 13+ системный диалог POST_NOTIFICATIONS — единственный запрос
 * в день установки. Своё окно приложения не показывается поверх него.
 */
public final class NotificationPermissionPromptPolicy {

    public static final String PREFS_NAME = "my_prefs";
    public static final String KEY_REQUESTED = "notification_permission_requested";
    public static final String KEY_REQUESTED_AT = "notification_permission_requested_at";
    /** Android 13 (Tiramisu): с этой версии разрешение на уведомления запрашивает система. */
    public static final int RUNTIME_NOTIFICATION_PERMISSION_SDK = 33;
    public static final long PROMPT_COOLDOWN_MS = 24L * 60 * 60 * 1000;

    private NotificationPermissionPromptPolicy() {
    }

    /**
     * @param runtimePermissionRequestedAtMillis 0, если время системного запроса ещё не записывали
     */
    public static boolean shouldShowAppSettingsSheet(
            int sdkInt,
            boolean notificationsEnabled,
            boolean runtimePermissionAlreadyRequested,
            long runtimePermissionRequestedAtMillis,
            long nowMillis,
            long lastSheetAtMillis,
            long sheetCooldownMillis) {
        if (notificationsEnabled) {
            return false;
        }
        if (nowMillis - lastSheetAtMillis < sheetCooldownMillis) {
            return false;
        }
        if (sdkInt >= RUNTIME_NOTIFICATION_PERMISSION_SDK) {
            if (!runtimePermissionAlreadyRequested) {
                return false;
            }
            if (runtimePermissionRequestedAtMillis > 0
                    && nowMillis - runtimePermissionRequestedAtMillis < sheetCooldownMillis) {
                return false;
            }
        }
        return true;
    }
}
