package com.taxi.easy.ua.utils.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** В тёмной теме цифры выбора времени не должны сливаться с белым окном. */
public class PickerDialogContrastTest {

    @Test
    public void wheelTextIsDarkAndReadableOnWhiteDialog() {
        assertEquals(PickerDialogContrast.WHEEL_TEXT, PickerDialogContrast.wheelTextColor());
        assertTrue(PickerDialogContrast.isReadableOnWhiteDialog(PickerDialogContrast.wheelTextColor()));
    }

    @Test
    public void nightThemeTextIsNotReadableOnWhiteDialog() {
        assertFalse(PickerDialogContrast.isReadableOnWhiteDialog(PickerDialogContrast.NIGHT_THEME_TEXT));
    }

    @Test
    public void fadeMatchesWhiteDialog() {
        assertEquals(PickerDialogContrast.DIALOG_BACKGROUND, PickerDialogContrast.fadeColor());
    }
}
