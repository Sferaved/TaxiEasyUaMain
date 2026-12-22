package com.taxi.easy.ua.ui.options_order;

/**
 * Ряд «Подача» на узком экране должен помещать время и дату целиком.
 * Старые поля с шириной в 10 символов выталкивали дату за край.
 */
public final class OptionsScreenFitPolicy {

    public static final int SMALL_PHONE_WIDTH_DP = 320;
    public static final int HORIZONTAL_INSET_DP = 16;
    public static final int LABEL_START_DP = 8;
    public static final int LABEL_WIDTH_DP = 72;
    public static final int LABEL_GAP_DP = 8;
    public static final int ROW_END_MARGIN_DP = 8;
    public static final int TIME_MIN_DP = 72;
    public static final int DATE_MIN_DP = 96;
    public static final int FIELD_GAP_DP = 8;
    public static final int OLD_TIME_WIDTH_DP = 180;
    public static final int OLD_DATE_WIDTH_DP = 148;

    private OptionsScreenFitPolicy() {
    }

    public static int contentWidthDp(int screenWidthDp) {
        return screenWidthDp - HORIZONTAL_INSET_DP * 2;
    }

    public static int pickupFieldsAvailableDp(int screenWidthDp) {
        return contentWidthDp(screenWidthDp)
                - LABEL_START_DP
                - LABEL_WIDTH_DP
                - LABEL_GAP_DP
                - ROW_END_MARGIN_DP;
    }

    public static boolean pickupFieldsFit(int screenWidthDp, int timeWidthDp, int dateWidthDp) {
        return timeWidthDp + FIELD_GAP_DP + dateWidthDp <= pickupFieldsAvailableDp(screenWidthDp);
    }

    public static boolean oldFixedFieldsFit(int screenWidthDp) {
        return pickupFieldsFit(screenWidthDp, OLD_TIME_WIDTH_DP, OLD_DATE_WIDTH_DP);
    }

    public static boolean flexibleFieldsFit(int screenWidthDp) {
        return pickupFieldsFit(screenWidthDp, TIME_MIN_DP, DATE_MIN_DP);
    }
}
