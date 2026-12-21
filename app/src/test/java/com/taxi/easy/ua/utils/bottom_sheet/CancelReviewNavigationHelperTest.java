package com.taxi.easy.ua.utils.bottom_sheet;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Mantis #135: «Перейти к просмотру» не должен делать popUpTo, если якоря нет в стеке. */
public class CancelReviewNavigationHelperTest {

    private static final int NAV_CANCEL = 10;
    private static final int NAV_VISICOM = 20;
    private static final int NAV_MAP = 30;

    @Test
    public void shouldNavigate_whenControllerReadyAndNotAlreadyOnCancel() {
        assertTrue(CancelReviewNavigationHelper.shouldNavigate(true, NAV_VISICOM, NAV_CANCEL));
        assertTrue(CancelReviewNavigationHelper.shouldNavigate(true, NAV_MAP, NAV_CANCEL));
        assertTrue(CancelReviewNavigationHelper.shouldNavigate(true, 0, NAV_CANCEL));
    }

    @Test
    public void shouldNavigate_skipsWhenAlreadyOnCancelOrNoController() {
        assertFalse(CancelReviewNavigationHelper.shouldNavigate(true, NAV_CANCEL, NAV_CANCEL));
        assertFalse(CancelReviewNavigationHelper.shouldNavigate(false, NAV_VISICOM, NAV_CANCEL));
        assertFalse(CancelReviewNavigationHelper.shouldNavigate(false, 0, NAV_CANCEL));
    }

    @Test
    public void shouldPopUpToAnchor_onlyWhenVisicomStillOnBackStack() {
        assertTrue(CancelReviewNavigationHelper.shouldPopUpToAnchor(true));
        assertFalse(CancelReviewNavigationHelper.shouldPopUpToAnchor(false));
    }
}
