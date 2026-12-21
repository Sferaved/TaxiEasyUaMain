package com.taxi.easy.ua.utils.notify;

/**
 * Запрос уведомлений должен открываться поверх текущего экрана.
 * Отдельное непрозрачное окно закрывает заказ чёрным фоном.
 */
public final class NotificationPromptHostPolicy {

    public enum Host {
        CONTEXT_ACTIVITY,
        FOREGROUND_ACTIVITY,
        DIALOG_HOST
    }

    private NotificationPromptHostPolicy() {
    }

    public static Host choose(boolean contextIsFragmentActivity, boolean foregroundActivityUsable) {
        if (contextIsFragmentActivity) {
            return Host.CONTEXT_ACTIVITY;
        }
        if (foregroundActivityUsable) {
            return Host.FOREGROUND_ACTIVITY;
        }
        return Host.DIALOG_HOST;
    }

    public static boolean isUsableForeground(
            boolean isFragmentActivity,
            boolean finishing,
            boolean destroyed) {
        return isFragmentActivity && !finishing && !destroyed;
    }
}
