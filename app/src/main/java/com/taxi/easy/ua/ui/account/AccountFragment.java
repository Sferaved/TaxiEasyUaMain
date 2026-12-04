package com.taxi.easy.ua.ui.account;

import static android.content.Context.MODE_PRIVATE;
import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static com.taxi.easy.ua.MainActivity.button1;
import static com.taxi.easy.ua.R.string.format_phone;
import static com.taxi.easy.ua.androidx.startup.MyApplication.sharedPreferencesHelperMain;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.NavOptions;

import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract;
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.redmadrobot.inputmask.MaskedTextChangedListener;
import com.taxi.easy.ua.MainActivity;
import com.taxi.easy.ua.R;
import com.taxi.easy.ua.utils.city.BaseUrlHelper;
import com.taxi.easy.ua.databinding.FragmentAccountBinding;
import com.taxi.easy.ua.ui.exit.ExitActivity;
import com.taxi.easy.ua.ui.finish.ApiClient;
import com.taxi.easy.ua.ui.finish.RouteResponseCancel;
import com.taxi.easy.ua.ui.keyboard.KeyboardUtils;
import com.taxi.easy.ua.ui.visicom.VisicomFragment;
import com.taxi.easy.ua.utils.auth.FirebaseConsentManager;
import com.taxi.easy.ua.utils.auth.SignInLaunchGuard;
import com.taxi.easy.ua.utils.bottom_sheet.MyBottomSheetErrorFragment;
import com.taxi.easy.ua.utils.connect.NetworkUtils;
import com.taxi.easy.ua.utils.db.DatabaseHelper;
import com.taxi.easy.ua.utils.db.DatabaseHelperUid;
import com.taxi.easy.ua.utils.dialog.UklonAlertDialog;
import com.taxi.easy.ua.utils.log.Logger;
import com.taxi.easy.ua.utils.orders.OrderCreatedAtDisplayHelper;
import com.taxi.easy.ua.utils.orders.OrderHistoryStatusHelper;
import com.taxi.easy.ua.utils.phone.PhoneNumberHelper;
import com.taxi.easy.ua.utils.phone_state.PhoneCallHelper;
import com.taxi.easy.ua.utils.sanitizer.InputSanitizerHelper;
import com.taxi.easy.ua.utils.ui.ScreenInsetsHelper;
import com.taxi.easy.ua.utils.user.save_firebase.FirebaseUserManager;
import com.taxi.easy.ua.utils.inclusive.InclusiveTransportPromptCoordinator;
import com.taxi.easy.ua.utils.user.user_verify.VerifyUserTask;
import com.uxcam.UXCam;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.taxi.easy.ua.utils.db.CursorReadHelper;

public class AccountFragment extends Fragment {

    private static final String TAG = "AccountFragment";
    private FragmentAccountBinding binding;
    private FirebaseUserManager userManager;
    EditText phoneNumber;
    EditText userName;
    TextView email;
    TextView text_model;
    TextView text_androidVersion;

    ProgressBar progressBar;
    AppCompatButton upd_but;
    AppCompatButton del_but;
    AppCompatButton out_but;
    AppCompatButton in_but;
    AppCompatButton btnCallAdmin;
    AppCompatButton btnOrder;
    View root;

    String userEmail;
    DatabaseHelper dbH;
    DatabaseHelperUid dbHUid;
    private String[] array;
    private Context context;
    private List<RouteResponseCancel> routeList;
    private FirebaseConsentManager consentManager;
    private AppCompatButton btnRestartApp;

    @SuppressLint("SourceLockedOrientationActivity")
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        UXCam.tagScreenName(TAG);
        if(button1 != null) {
            button1.setVisibility(View.VISIBLE);
        }
        binding = FragmentAccountBinding.inflate(inflater, container, false);
        ScreenInsetsHelper.applyScrollableScreenPadding(binding.accountScroll);

        root = binding.getRoot();
        context = requireActivity();
        userManager = new FirebaseUserManager();

        upd_but = binding.updBut;
        del_but = binding.delBut;
        del_but.setVisibility(GONE);
        btnCallAdmin = binding.btnCallAdmin;

        String model = Build.MODEL;
        text_model = binding.textModel;
        text_model.setText(model);

        String androidVersion = Build.VERSION.RELEASE;
        text_androidVersion = binding.textAndroidVersion;
        text_androidVersion.setText(androidVersion);

        userName = binding.userName;
        phoneNumber = binding.phoneNumber;
        email = binding.email;
        progressBar = binding.progressBar;

        out_but = binding.outBut;
        consentManager = new FirebaseConsentManager(requireActivity());
        out_but.setOnClickListener(v -> {
            // Hide/clear immediately so stale profile data does not flash during sign-out.
            clearUserFields();
            showGuestAccountUi();
            VerifyUserTask.stopListener();
            consentManager.revokeTokenAndSignOut();
            Toast.makeText(context, R.string.out_account, Toast.LENGTH_SHORT).show();
            NavController navController = MainActivity.navController;
            navController.navigate(R.id.nav_visicom, null, new NavOptions.Builder()
                    .setPopUpTo(R.id.nav_visicom, true)
                    .build());
        });

        in_but = binding.btnInAccount;
        in_but.setOnClickListener(v -> {
            startFireBase();
        });

        btnOrder = binding.btnOrder;
        btnOrder.setOnClickListener(v -> {
            sharedPreferencesHelperMain.saveValue("gps_upd", true);
            MainActivity.navController.navigate(R.id.nav_visicom, null, new NavOptions.Builder()
                    .setPopUpTo(R.id.nav_visicom, true)
                    .build());
        });

        // Must be before showAuthPendingUi / googleVerifyAccount(): callbacks use btnRestartApp.
        btnRestartApp = binding.btnRestartApp;
        btnRestartApp.setOnClickListener(v -> {
            restartApplication();
        });

        out_but.setVisibility(GONE);
        del_but.setVisibility(GONE);
        // Keep profile fields hidden until Firebase consent is resolved (avoids data flash).
        showAuthPendingUi();

        setupSanitizedTextWatcher(userName, InputSanitizerHelper.InputType.USERNAME, upd_but);
        setupSanitizedTextWatcher(phoneNumber, InputSanitizerHelper.InputType.PHONE, upd_but);

        email.setOnClickListener(v -> {
            KeyboardUtils.hideKeyboard(requireActivity(), root);
            Toast.makeText(getActivity(), R.string.email_upd, Toast.LENGTH_SHORT).show();
        });

        upd_but.setOnClickListener(v -> {
            accountSet();
        });

        del_but.setOnClickListener(v -> {
            Logger.d(context, TAG, "Delete button clicked");
            startActivity(new Intent(getActivity(), ExitActivity.class));
        });

        btnCallAdmin.setOnClickListener(v -> {
            PhoneCallHelper.callWithFallback(() -> {
                List<String> stringListPhone = logCursor(MainActivity.CITY_INFO);
                return stringListPhone.size() > 3 ? stringListPhone.get(3) : "";
            });
//            Intent intent = new Intent(Intent.ACTION_DIAL);
//            String phone = logCursor(MainActivity.CITY_INFO).get(3);
//            intent.setData(Uri.parse(phone));
//            startActivity(intent);
        });

        googleVerifyAccount();

        PhoneNumberHelper.setupPhoneInput(phoneNumber);

        if (!NetworkUtils.isNetworkAvailable(requireActivity())) {
            Toast.makeText(requireActivity(), R.string.network_no_internet, Toast.LENGTH_LONG).show();
            Logger.w(context, TAG, "NO INTERNET - Showing toast message");
        }

        return root;
    }
    private void setupSanitizedTextWatcher(EditText editText, InputSanitizerHelper.InputType inputType, View updateButton) {
        editText.addTextChangedListener(new TextWatcher() {
            private boolean isSanitizing = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (updateButton != null) {
                    updateButton.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
                if (isSanitizing) return;

                String original = s.toString();
                String sanitized = InputSanitizerHelper.sanitize(original, inputType);

                if (InputSanitizerHelper.containsSqlInjectionPatterns(original)) {
                    sanitized = "";
                    Toast.makeText(requireActivity(), R.string.invalid_input_detected, Toast.LENGTH_SHORT).show();
                }

                if (!sanitized.equals(original)) {
                    isSanitizing = true;
                    s.replace(0, s.length(), sanitized);
                    isSanitizing = false;
                }
            }
        });
    }

    private void googleVerifyAccount() {
        FirebaseConsentManager consentManager = new FirebaseConsentManager(requireActivity());

        consentManager.checkUserConsent(new FirebaseConsentManager.ConsentCallback() {
            @Override
            public void onConsentValid() {
                if (!isAdded() || binding == null) {
                    return;
                }
                Logger.d(context, TAG, "Согласие пользователя действительное.");
                bindUserFieldsFromDb();
                visibility(View.VISIBLE);
                fetchRoutesCancel();
            }

            @Override
            public void onConsentInvalid() {
                if (!isAdded() || binding == null) {
                    return;
                }
                Logger.d(context, TAG, "Согласие пользователя НЕ действительное.");
                clearUserFields();
                visibility(View.GONE);
            }
        });
    }

    /** Hide profile + login until consent check finishes (no stale data flash). */
    private void showAuthPendingUi() {
        setProfileFieldsVisible(GONE);
        in_but.setVisibility(GONE);
        out_but.setVisibility(GONE);
        del_but.setVisibility(GONE);
        btnRestartApp.setVisibility(GONE);
        if (progressBar != null) {
            progressBar.setVisibility(VISIBLE);
        }
    }

    private void showGuestAccountUi() {
        setProfileFieldsVisible(GONE);
        out_but.setVisibility(GONE);
        del_but.setVisibility(GONE);
        if (progressBar != null) {
            progressBar.setVisibility(GONE);
        }
        // Always show login for guest when fragment is shown; restart is extra if offline.
        if (AccountAuthButtonsHelper.shouldShowLoginForGuest(
                NetworkUtils.isNetworkAvailable(requireContext()))) {
            in_but.setVisibility(VISIBLE);
        }
        if (!NetworkUtils.isNetworkAvailable(requireContext()) && isAdded()) {
            btnRestartApp.setVisibility(VISIBLE);
            Logger.w(context, TAG, "NO INTERNET - Showing restart button (login still visible)");
        } else {
            btnRestartApp.setVisibility(GONE);
        }
    }

    private void bindUserFieldsFromDb() {
        List<String> stringList = logCursor(MainActivity.TABLE_USER_INFO);
        userEmail = stringList.get(3);
        userName.setText(stringList.get(4));
        phoneNumber.setText(formatPhoneNumber(stringList.get(2)));
        email.setText(userEmail);
    }

    private void clearUserFields() {
        userEmail = "";
        if (userName != null) {
            userName.setText("");
        }
        if (phoneNumber != null) {
            phoneNumber.setText("");
        }
        if (email != null) {
            email.setText("");
        }
    }

    private void setProfileFieldsVisible(int visible) {
        phoneNumber.setVisibility(visible);
        userName.setVisibility(visible);
        email.setVisibility(visible);
        upd_but.setVisibility(visible);
        btnOrder.setVisibility(visible);
        root.findViewById(R.id.text_name).setVisibility(visible);
        root.findViewById(R.id.text_phone).setVisibility(visible);
        root.findViewById(R.id.text_email).setVisibility(visible);
    }

    private void visibility(int visible) {
        if (progressBar != null) {
            progressBar.setVisibility(GONE);
        }
        if (visible == View.GONE) {
            showGuestAccountUi();
            return;
        }
        // Logged in: logout must be visible even if cancel-routes API is slow/fails (Wi‑Fi/4G).
        in_but.setVisibility(GONE);
        btnRestartApp.setVisibility(GONE);
        if (AccountAuthButtonsHelper.shouldShowLogoutWhenLoggedIn()) {
            out_but.setVisibility(VISIBLE);
        }
        setProfileFieldsVisible(VISIBLE);
    }

    /** Logout/delete when account is free or cancel-routes API empty/failed. */
    private void applyLogoutButtonsAfterCancelCheck(boolean requestFailedOrEmpty, boolean accountFreeAsterisk) {
        if (!isAdded() || binding == null) {
            return;
        }
        if (AccountAuthButtonsHelper.shouldShowLogoutAfterCancelRoutes(requestFailedOrEmpty, accountFreeAsterisk)) {
            out_but.setVisibility(VISIBLE);
            del_but.setVisibility(VISIBLE);
        }
    }

    private void restartApplication() {
        try {
            Logger.d(context, TAG, "Restarting application...");
            Toast.makeText(context, getString(R.string.restarting_app), Toast.LENGTH_SHORT).show();

            new android.os.Handler().postDelayed(() -> {
                Intent intent = new Intent(context, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                intent.putExtra("restart_app", true);
                context.startActivity(intent);

                if (context instanceof Activity) {
                    ((Activity) context).finishAffinity();
                }
            }, 500);

        } catch (Exception e) {
            Logger.e(context, TAG, "Error restarting app: " + e.getMessage());
            FirebaseCrashlytics.getInstance().recordException(e);
            showManualRestartDialog();
        }
    }

    private void scheduleRestart() {
        android.app.AlarmManager alarmManager = (android.app.AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        android.app.PendingIntent pendingIntent = android.app.PendingIntent.getActivity(
                context, 0, intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );

        long triggerTime = System.currentTimeMillis() + 1000;
        alarmManager.set(android.app.AlarmManager.RTC, triggerTime, pendingIntent);
        System.exit(0);
    }

    private void showManualRestartDialog() {
        new UklonAlertDialog(context)
                .setIcon(R.drawable.ic_error)
                .setIconTint(R.color.error_red)
                .setTitle(getString(R.string.restart_title))
                .setMessage(getString(R.string.restart_error) + "\n\n" + getString(R.string.restart_manual))
                .setPositiveButton(getString(R.string.close_app), dialog -> {
                    if (context instanceof Activity) {
                        ((Activity) context).finishAffinity();
                    }
                    System.exit(0);
                })
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }

    private void checkInternetAndShowRestartButton() {
        if (!NetworkUtils.isNetworkAvailable(requireContext())) {
            btnRestartApp.setVisibility(VISIBLE);
            // Do not hide login — guest must still be able to sign in after network returns.
            Toast.makeText(context, getString(R.string.no_internet_restart), Toast.LENGTH_LONG).show();
        } else {
            btnRestartApp.setVisibility(GONE);
            in_but.setVisibility(VISIBLE);
        }
    }

    private String formatPhoneNumber(String phoneNumber) {
        String input = phoneNumber.replaceAll("[^+\\d]", "");

        StringBuilder formattedNumber = new StringBuilder();
        if (input.length() == 13) {
            formattedNumber.append(input.substring(0, 3)).append(" ");
            formattedNumber.append(input.substring(3, 6)).append(" ");
            formattedNumber.append(input.substring(6, 9)).append(" ");
            formattedNumber.append(input.substring(9, 11)).append(" ");
            formattedNumber.append(input.substring(11, 13));
            return formattedNumber.toString();
        } else {
            return input;
        }
    }

    private void fetchRoutesCancel() {
        dbH = new DatabaseHelper(getContext());
        dbHUid = new DatabaseHelperUid(getContext());

        dbH.clearTableCancel();
        dbHUid.clearTableCancel();

        routeList = new ArrayList<>();

        String baseUrl = BaseUrlHelper.fromPrefs(sharedPreferencesHelperMain);
        if (baseUrl == null || baseUrl.isEmpty()) {
            Logger.w(context, TAG, "fetchRoutesCancel: baseUrl empty — keep logout visible");
            applyLogoutButtonsAfterCancelCheck(true, false);
            progressBar.setVisibility(GONE);
            return;
        }

        List<String> stringList = logCursor(MainActivity.CITY_INFO);
        String city = stringList.get(1);

        String url = baseUrl + "/android/UIDStatusShowEmailCancelApp/" + userEmail + "/" + city + "/" + context.getString(R.string.application);
        Call<List<RouteResponseCancel>> call = ApiClient.getApiService().getRoutesCancel(url);
        Logger.d(context, TAG, "fetchRoutesCancel: " + url);

        call.enqueue(new Callback<List<RouteResponseCancel>>() {
            @Override
            public void onResponse(@NonNull Call<List<RouteResponseCancel>> call, @NonNull Response<List<RouteResponseCancel>> response) {
                if (!isAdded() || binding == null) {
                    return;
                }
                progressBar.setVisibility(GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<RouteResponseCancel> routes = response.body();
                    Logger.d(context, TAG, "onResponse: " + routes);
                    if (routes == null || routes.isEmpty()) {
                        applyLogoutButtonsAfterCancelCheck(true, false);
                        return;
                    }
                    if (routes.size() == 1) {
                        RouteResponseCancel route = routes.get(0);
                        Logger.d(context, TAG, "Checking route: " + route);
                        if ("*".equals(route.getRouteFrom())) {
                            Logger.d(context, TAG, "Route with asterisk found, performing delete actions");
                            Logger.d(context, TAG, "processRouteList: Array is empty, showing delete button");
                            applyLogoutButtonsAfterCancelCheck(false, true);
                        } else {
                            routeList.addAll(routes);
                            processCancelList();
                        }
                    } else {
                        boolean hasRouteWithAsterisk = false;
                        for (RouteResponseCancel route : routes) {
                            if ("*".equals(route.getRouteFrom())) {
                                hasRouteWithAsterisk = true;
                                break;
                            }
                        }
                        if (!hasRouteWithAsterisk) {
                            routeList.addAll(routes);
                            processCancelList();
                        } else {
                            applyLogoutButtonsAfterCancelCheck(false, true);
                        }
                    }
                } else {
                    applyLogoutButtonsAfterCancelCheck(true, false);
                    Toast.makeText(requireActivity(), R.string.network_no_internet, Toast.LENGTH_LONG).show();
                    Logger.w(context, TAG, "NO INTERNET - Showing toast message");
                }
            }

            public void onFailure(@NonNull Call<List<RouteResponseCancel>> call, @NonNull Throwable t) {
                FirebaseCrashlytics.getInstance().recordException(t);
                if (!isAdded() || binding == null) {
                    return;
                }
                progressBar.setVisibility(GONE);
                // Keep logout available when cancel-routes API fails (Wi‑Fi/4G glitches).
                applyLogoutButtonsAfterCancelCheck(true, false);
                Logger.e(context, TAG, "fetchRoutesCancel failed: " + t.getMessage());
            }
        });
    }

    private void processCancelList() {
        array = new String[routeList.size()];

        for (int i = 0; i < routeList.size(); i++) {
            RouteResponseCancel route = routeList.get(i);
            String uid = route.getUid();
            String routeFrom = route.getRouteFrom();
            String routefromnumber = route.getRouteFromNumber();
            String routeTo = route.getRouteTo();
            String routeTonumber = route.getRouteToNumber();
            String webCost = route.getWebCost();
            String createdAt = OrderCreatedAtDisplayHelper.formatForDisplay(route.getCreatedAt());
            String closeReason = route.getCloseReason();
            String auto = route.getAuto();
            String dispatchingOrderUidDouble = route.getDispatchingOrderUidDouble();
            String pay_method = route.getPay_method();
            String required_time = route.getRequired_time();
            String flexible_tariff_name = route.getFlexible_tariff_name();
            String comment_info = route.getComment_info();
            String extra_charge_codes = route.getExtra_charge_codes();

            String closeReasonText = OrderHistoryStatusHelper.resolveStatusText(
                    context,
                    closeReason,
                    route.getExecution_status(),
                    required_time,
                    uid
            );

            if (routeFrom.equals("Місце відправлення")) {
                routeFrom = context.getString(R.string.start_point_text);
            }

            if (routeTo.equals("Точка на карте")) {
                routeTo = context.getString(R.string.end_point_marker);
            }
            if (routeTo.contains("по городу")) {
                routeTo = context.getString(R.string.on_city);
            }
            if (routeTo.contains("по місту")) {
                routeTo = context.getString(R.string.on_city);
            }
            String routeInfo = "";

            if (auto == null) {
                auto = "??";
            }
            if (required_time != null && !required_time.contains("1970-01-01")) {
                required_time = " " + getString(R.string.time_order) + required_time;
            } else {
                required_time = "";
            }

            if (routeFrom.equals(routeTo)) {
                routeInfo = routeFrom + " " + routefromnumber
                        + context.getString(R.string.close_resone_to)
                        + context.getString(R.string.on_city)
                        + required_time
                        + context.getString(R.string.close_resone_cost) + webCost + " " + context.getString(R.string.UAH)
                        + context.getString(R.string.auto_info) + " " + auto + " "
                        + context.getString(R.string.close_resone_time)
                        + createdAt + context.getString(R.string.close_resone_text) + closeReasonText;
            } else {
                routeInfo = routeFrom + " " + routefromnumber
                        + context.getString(R.string.close_resone_to) + routeTo + " " + routeTonumber + "."
                        + required_time
                        + context.getString(R.string.close_resone_cost) + webCost + " " + context.getString(R.string.UAH)
                        + context.getString(R.string.auto_info) + " " + auto + " "
                        + context.getString(R.string.close_resone_time)
                        + createdAt + context.getString(R.string.close_resone_text) + closeReasonText;
            }

            dbH.addRouteCancel(uid, routeInfo);
            List<String> settings = new ArrayList<>();

            settings.add(uid);
            settings.add(webCost);
            settings.add(routeFrom);
            settings.add(routefromnumber);
            settings.add(routeTo);
            settings.add(routeTonumber);
            settings.add(dispatchingOrderUidDouble);
            settings.add(pay_method);
            settings.add(required_time);
            settings.add(flexible_tariff_name);
            settings.add(comment_info);
            settings.add(extra_charge_codes);

            Logger.d(context, TAG, settings.toString());
            dbHUid.addCancelInfoUid(settings);
        }

        array = dbH.readRouteCancel();
        Logger.d(context, TAG, "processRouteList: array " + Arrays.toString(array));

        if (array != null && array.length > 0) {
            out_but.setVisibility(GONE);
            del_but.setVisibility(GONE);
            MyBottomSheetErrorFragment.showScheduledTripsNotice(getChildFragmentManager(), requireContext());
        } else {
            dbH.clearTableCancel();
            dbHUid.clearTableCancel();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void accountSet() {
        Logger.d(requireActivity(), TAG, "phoneNumber.getText().toString() " + phoneNumber.getText().toString());
        String rawPhone = phoneNumber.getText().toString();
        String normalized = PhoneNumberHelper.normalizeAndFormat(rawPhone);
        String safePhone = InputSanitizerHelper.sanitize(normalized, InputSanitizerHelper.InputType.PHONE);

        if (!PhoneNumberHelper.isValid(safePhone)) {
            Toast.makeText(requireActivity(), getString(format_phone), Toast.LENGTH_SHORT).show();
            Logger.d(requireActivity(), TAG, "accountSet invalid: " + rawPhone);
            return;
        }

        String safeName = InputSanitizerHelper.sanitize(userName.getText().toString(), InputSanitizerHelper.InputType.USERNAME);
        if (safeName.trim().isEmpty()) {
            safeName = "No_name";
        }
        if (InputSanitizerHelper.containsSqlInjectionPatterns(safeName)
                || InputSanitizerHelper.containsSqlInjectionPatterns(safePhone)) {
            Toast.makeText(requireActivity(), R.string.invalid_input_detected, Toast.LENGTH_SHORT).show();
            return;
        }

        final String nameToSave = safeName;
        PhoneNumberHelper.showConfirmDialog(requireContext(), safePhone,
                confirmedPhone -> saveAccountData(confirmedPhone, nameToSave),
                () -> {
                    phoneNumber.setText(safePhone);
                    phoneNumber.requestFocus();
                    phoneNumber.setSelection(phoneNumber.getText().length());
                });
    }

    private void saveAccountData(String safePhone, String safeName) {
        phoneNumber.setText(safePhone);
        updateRecordsUser("phone_number", safePhone);
        userManager.saveUserPhone(safePhone);
        updateRecordsUser("username", safeName);
    }

    private void updateRecordsUser(String field, String result) {
        ContentValues cv = new ContentValues();
        cv.put(field, result);

        SQLiteDatabase database = requireActivity().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        database.update(MainActivity.TABLE_USER_INFO, cv, "id = ?", new String[]{"1"});
        database.close();

        KeyboardUtils.hideKeyboard(requireActivity(), root);
        Toast.makeText(getActivity(), R.string.info_upd, Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("Range")
    public List<String> logCursor(String table) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = requireActivity().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        @SuppressLint("Recycle") Cursor c = db.query(table, null, null, null, null, null, null);
        if (c != null) {
            if (c.moveToFirst()) {
                String str;
                do {
                    str = "";
                    for (String cn : c.getColumnNames()) {
                        str = str.concat(cn + " = " + CursorReadHelper.getString(c, cn) + "; ");
                        list.add(CursorReadHelper.getString(c, cn));
                    }
                } while (c.moveToNext());
            }
        }
        db.close();
        return list;
    }

    private void resetUserInfo() {
        SQLiteDatabase database = requireActivity().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        database.beginTransaction();

        try {
            String updateSql = "UPDATE " + MainActivity.TABLE_USER_INFO
                    + " SET verifyOrder = ?," +
                    " phone_number = ?," +
                    " email = ?," +
                    " username = ?," +
                    " bonus = ?," +
                    " card_pay = ?, " +
                    "bonus_pay = ? " +
                    "WHERE rowid = (SELECT rowid FROM " + MainActivity.TABLE_USER_INFO + " LIMIT 1);";
            SQLiteStatement updateStatement = database.compileStatement(updateSql);

            updateStatement.clearBindings();
            updateStatement.bindString(1, "0");
            updateStatement.bindString(2, "+38");
            updateStatement.bindString(3, "email");
            updateStatement.bindString(4, "username");
            updateStatement.bindString(5, "0");
            updateStatement.bindString(6, "1");
            updateStatement.bindString(7, "1");

            updateStatement.execute();
            database.setTransactionSuccessful();
        } finally {
            database.endTransaction();
        }
        database.close();
    }

    private boolean canLaunchSignIn() {
        Activity activity = getActivity();
        boolean finishing = activity != null && activity.isFinishing();
        boolean destroyed = activity != null && activity.isDestroyed();
        return SignInLaunchGuard.canLaunch(
                getLifecycle().getCurrentState(), finishing, destroyed, isAdded());
    }

    private void startFireBase() {
        if (!canLaunchSignIn()) {
            Logger.w(context, TAG, "Sign-in skipped: screen is not started");
            return;
        }
        Toast.makeText(context, R.string.account_verify, Toast.LENGTH_SHORT).show();
        startSignIn();
    }

    private void startSignIn() {
        if (!canLaunchSignIn()) {
            Logger.w(context, TAG, "Sign-in skipped: screen is not started");
            return;
        }
        try {
            Logger.d(context, TAG, "run: ");
            List<AuthUI.IdpConfig> providers = Collections.singletonList(
                    new AuthUI.IdpConfig.GoogleBuilder().build());

            Intent signInIntent = AuthUI.getInstance()
                    .createSignInIntentBuilder()
                    .setAvailableProviders(providers)
                    .build();

            signInLauncher.launch(signInIntent);
        } catch (Exception e) {
            Logger.e(context, TAG, "Exception during sign-in launch " + e);
            FirebaseCrashlytics.getInstance().recordException(e);
            VisicomFragment.progressBar.setVisibility(View.INVISIBLE);
        }
    }

    private final ActivityResultLauncher<Intent> signInLauncher = registerForActivityResult(
            new FirebaseAuthUIActivityResultContract(),
            this::onSignInResult
    );

    private void onSignInResult(FirebaseAuthUIAuthenticationResult result) {
        ContentValues cv = new ContentValues();
        Logger.d(context, TAG, "onSignInResult: ");

        try {
            int resultCode = result.getResultCode();
            Logger.d(context, TAG, "onSignInResult: result.getResultCode() " + resultCode);
            if (result.getResultCode() == Activity.RESULT_OK) {
                Logger.d(context, "SignIn", "Успешная авторизация!");
                InclusiveTransportPromptCoordinator.onAuthSucceeded();
                NavController navController = MainActivity.navController;
                navController.navigate(R.id.nav_visicom, null, new NavOptions.Builder()
                        .setPopUpTo(R.id.nav_visicom, true)
                        .build());
            } else {
                Toast.makeText(context, getString(R.string.firebase_error), Toast.LENGTH_SHORT).show();
                Logger.w(context, "SignIn", "Авторизация отменена или ошибка. Код: " + result.getResultCode());
            }
        } catch (Exception e) {
            FirebaseCrashlytics.getInstance().recordException(e);
        }
    }
}