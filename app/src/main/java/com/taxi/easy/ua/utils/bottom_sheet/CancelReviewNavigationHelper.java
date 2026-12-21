package com.taxi.easy.ua.utils.bottom_sheet;

/**
 * Переход со шторки «Заказы в работе» на список заказов.
 * popUpTo inclusive к экрану заказа допустим только если этот экран ещё в стеке:
 * иначе Navigation вызывает subList(-1) и приложение падает.
 */
public final class CancelReviewNavigationHelper {

    private CancelReviewNavigationHelper() {
    }

    public static boolean shouldNavigate(boolean hasNavController, int currentDestId, int targetDestId) {
        return hasNavController && currentDestId != targetDestId;
    }

    public static boolean shouldPopUpToAnchor(boolean anchorOnBackStack) {
        return anchorOnBackStack;
    }
}
