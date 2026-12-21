package com.taxi.easy.ua.utils.ui;

/**
 * Окно выбора времени и даты всегда белое.
 * В тёмной теме системный цвет цифр светлый и на белом фоне их не видно.
 */
public final class PickerDialogContrast {

    public static final int DIALOG_BACKGROUND = 0xFFFFFFFF;
    public static final int WHEEL_TEXT = 0xFF212121;
    public static final int NIGHT_THEME_TEXT = 0xFFD9D9D9;

    private PickerDialogContrast() {
    }

    public static int wheelTextColor() {
        return WHEEL_TEXT;
    }

    public static int fadeColor() {
        return DIALOG_BACKGROUND;
    }

    public static boolean isReadableOnWhiteDialog(int textColor) {
        return contrastRatio(textColor, DIALOG_BACKGROUND) >= 4.5;
    }

    static double contrastRatio(int foreground, int background) {
        double lighter = Math.max(relativeLuminance(foreground), relativeLuminance(background));
        double darker = Math.min(relativeLuminance(foreground), relativeLuminance(background));
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double relativeLuminance(int color) {
        return 0.2126 * channel((color >> 16) & 0xFF)
                + 0.7152 * channel((color >> 8) & 0xFF)
                + 0.0722 * channel(color & 0xFF);
    }

    private static double channel(int value) {
        double scaled = value / 255.0;
        if (scaled <= 0.03928) {
            return scaled / 12.92;
        }
        return Math.pow((scaled + 0.055) / 1.055, 2.4);
    }
}
