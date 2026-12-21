package com.taxi.easy.ua.ui.options_order;

/**
 * Mantis #136: сохранение опций и «Назад» допустимы только пока экран опций на месте.
 * Иначе закрытая база или уже ушедший экран дают падение на следующем шаге заказа.
 */
public final class OptionsDismissGuard {
    private OptionsDismissGuard() {
    }

    public static boolean canHandleDismiss(boolean fragmentAdded, boolean hasView) {
        return fragmentAdded && hasView;
    }

    public static boolean needsDatabaseReopen(boolean databaseOpen) {
        return !databaseOpen;
    }
}
