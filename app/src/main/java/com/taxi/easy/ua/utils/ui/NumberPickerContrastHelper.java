package com.taxi.easy.ua.utils.ui;

import android.annotation.SuppressLint;
import android.graphics.Paint;
import android.os.Build;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.NumberPicker;

import java.lang.reflect.Field;

/** Цифры барабана должны оставаться тёмными на белом окне выбора. */
public final class NumberPickerContrastHelper {

    private NumberPickerContrastHelper() {
    }

    public static void applyReadableOnWhiteDialog(NumberPicker picker, float textSizeSp) {
        if (picker == null) {
            return;
        }
        picker.setBackgroundColor(PickerDialogContrast.fadeColor());
        applyNow(picker, textSizeSp);
        picker.post(() -> applyNow(picker, textSizeSp));
    }

    private static void applyNow(NumberPicker picker, float textSizeSp) {
        int color = PickerDialogContrast.wheelTextColor();
        float textSizePx = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP,
                textSizeSp,
                picker.getResources().getDisplayMetrics());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            picker.setTextColor(color);
            picker.setTextSize(textSizePx);
        } else {
            applyWheelPaint(picker, color, textSizePx);
        }

        for (int i = 0; i < picker.getChildCount(); i++) {
            View child = picker.getChildAt(i);
            if (child instanceof EditText) {
                EditText input = (EditText) child;
                input.setTextColor(color);
                input.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
            }
        }
        picker.invalidate();
    }

    @SuppressLint("SoonBlockedPrivateApi")
    private static void applyWheelPaint(NumberPicker picker, int color, float textSizePx) {
        try {
            Field paintField = NumberPicker.class.getDeclaredField("mSelectorWheelPaint");
            paintField.setAccessible(true);
            Paint paint = (Paint) paintField.get(picker);
            if (paint != null) {
                paint.setColor(color);
                paint.setTextSize(textSizePx);
            }
        } catch (NoSuchFieldException | IllegalAccessException ignored) {
        }
    }
}
