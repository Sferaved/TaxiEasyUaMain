package com.taxi.easy.ua.utils.worker.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.core.app.NotificationManagerCompat;
import androidx.fragment.app.FragmentActivity;

import com.taxi.easy.ua.R;
import com.taxi.easy.ua.androidx.startup.MyApplication;
import com.taxi.easy.ua.utils.bottom_sheet.MyBottomSheetErrorFragment;
import com.taxi.easy.ua.utils.log.Logger;
import com.taxi.easy.ua.utils.notify.NotificationPermissionPromptPolicy;
import com.taxi.easy.ua.utils.notify.NotificationPromptHostPolicy;

public class PushPermissionChecker {
    private static final String TAG = "PushPermissionChecker";
    private static final String PREFS_NAME = "push_permission_prefs";
    private static final String LAST_CHECK_KEY = "last_check_time";

    /**
     * Своё окно «разрешите уведомления» — не чаще раза в день и не в тот же день,
     * когда Android уже показал системный запрос (Android 13+).
     */
    public static void checkAndRequestPushPermission(Context context) {
        Logger.d(context, TAG, "Запуск проверки разрешений на push-уведомления");

        long now = System.currentTimeMillis();
        long lastCheck = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getLong(LAST_CHECK_KEY, 0);
        SharedPreferences appPrefs = context.getSharedPreferences(
                NotificationPermissionPromptPolicy.PREFS_NAME, Context.MODE_PRIVATE);

        if (!NotificationPermissionPromptPolicy.shouldShowAppSettingsSheet(
                Build.VERSION.SDK_INT,
                areNotificationsEnabled(context),
                appPrefs.getBoolean(NotificationPermissionPromptPolicy.KEY_REQUESTED, false),
                appPrefs.getLong(NotificationPermissionPromptPolicy.KEY_REQUESTED_AT, 0L),
                now,
                lastCheck,
                NotificationPermissionPromptPolicy.PROMPT_COOLDOWN_MS)) {
            Logger.d(context, TAG, "Окно приложения не показываем");
            return;
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putLong(LAST_CHECK_KEY, now)
                .apply();

        Logger.d(context, TAG, "Открытие окна уведомлений");
        openNotificationSettings(context);
    }

    /**
     * Проверка включены ли уведомления
     */
    public static boolean areNotificationsEnabled(Context context) {
        NotificationManagerCompat managerCompat = NotificationManagerCompat.from(context);
        boolean enabled = managerCompat.areNotificationsEnabled();
        Logger.d(context, TAG, "Статус уведомлений: " + (enabled ? "включены" : "выключены"));
        return enabled;
    }

    /**
     * Открывает окно с BottomSheet или запускает DialogHostActivity, если контекст не Activity
     */
    public static void openNotificationSettings(Context context) {
        Logger.d(context, TAG, "Попытка открытия окна уведомлений (только BottomSheet)");

        Activity current = MyApplication.getCurrentActivity();
        boolean foregroundUsable = current instanceof FragmentActivity
                && NotificationPromptHostPolicy.isUsableForeground(
                        true, current.isFinishing(), current.isDestroyed());
        NotificationPromptHostPolicy.Host host = NotificationPromptHostPolicy.choose(
                context instanceof FragmentActivity, foregroundUsable);

        if (host == NotificationPromptHostPolicy.Host.CONTEXT_ACTIVITY) {
            showSheetOn((FragmentActivity) context);
        } else if (host == NotificationPromptHostPolicy.Host.FOREGROUND_ACTIVITY) {
            Logger.d(context, TAG, "Показываем запрос на текущем экране приложения");
            showSheetOn((FragmentActivity) current);
        } else if (areNotificationsEnabled(context)) {
            Logger.d(context, TAG, "Уведомления уже включены — окно не показываем");
        } else {
            Logger.d(context, TAG, "Открытого экрана нет, запускаем прозрачное окно запроса");
            Intent intent = new Intent(context, DialogHostActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
    }

    private static void showSheetOn(FragmentActivity activity) {
        new Handler(Looper.getMainLooper()).post(() -> {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }
            if (areNotificationsEnabled(activity)) {
                Logger.d(activity, TAG, "Уведомления уже включены — окно не показываем");
                return;
            }
            String sentNotifyMessage = activity.getString(R.string.sentNotifyMessage);
            MyBottomSheetErrorFragment bottomSheetDialogFragment =
                    new MyBottomSheetErrorFragment(sentNotifyMessage);
            bottomSheetDialogFragment.show(
                    activity.getSupportFragmentManager(),
                    "PushPermissionSheet"
            );
            Logger.d(activity, TAG, "BottomSheetErrorFragment показан");
        });
    }
}
