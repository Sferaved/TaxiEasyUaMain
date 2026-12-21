package com.taxi.easy.ua.utils.bottom_sheet;


import static android.content.Context.MODE_PRIVATE;
import static com.taxi.easy.ua.MainActivity.navController;
import static com.taxi.easy.ua.MainActivity.supportEmail;
import static com.taxi.easy.ua.androidx.startup.MyApplication.sharedPreferencesHelperMain;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.taxi.easy.ua.MainActivity;
import com.taxi.easy.ua.utils.model.ExecutionStatusViewModel;
import com.taxi.easy.ua.R;
import com.taxi.easy.ua.utils.city.BaseUrlHelper;
import com.taxi.easy.ua.androidx.startup.MyApplication;
import com.taxi.easy.ua.ui.cities.api.CityApiClient;
import com.taxi.easy.ua.ui.cities.api.CityResponse;
import com.taxi.easy.ua.ui.cities.api.CityService;
import com.taxi.easy.ua.ui.home.ButtonVisibilityCallback;
import com.taxi.easy.ua.utils.order.EarlyOrderNavigationHelper;
import com.taxi.easy.ua.utils.payment.GooglePayAvailabilityHelper;
import com.taxi.easy.ua.utils.payment.PaymentTypeHelper;
import com.taxi.easy.ua.ui.visicom.VisicomFragment;
import com.taxi.easy.ua.utils.connect.NetworkUtils;
import com.taxi.easy.ua.utils.db.DatabaseHelperUid;
import com.taxi.easy.ua.utils.bugreport.mantis.MantisBugReportSender;
import com.taxi.easy.ua.utils.helpers.TelegramUtils;
import com.taxi.easy.ua.utils.log.Logger;
import com.taxi.easy.ua.utils.phone_state.PhoneCallHelper;
import com.uxcam.UXCam;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import com.taxi.easy.ua.utils.db.CursorReadHelper;


public class MyBottomSheetErrorFragment extends BottomSheetDialogFragment {
    private static final String TAG = "MyBottomSheetErrorFragment";
    public static final String TAG_SCHEDULED_TRIPS = "order_to_cancel_true_sheet";
    private static long lastScheduledTripsShownAtMs = 0L;
    private static final long SCHEDULED_TRIPS_DEBOUNCE_MS = 8000L;
    private static final String ARG_ERROR_MESSAGE = "error_message";
    TextView textViewInfo;
    AppCompatButton btn_help, btn_ok, btn_google_pay;
    String errorMessage;
    private String errorMessageKey = "";
    final String Kyiv_City_phone = "tel:0674443804";
    final String Dnipropetrovsk_Oblast_phone = "tel:0667257070";
    final String Odessa_phone = "tel:0737257070";
    final String Zaporizhzhia_phone = "tel:0687257070";
    final String Cherkasy_Oblast_phone = "tel:0962294243";
    String phoneNumber;
    private Runnable onDismissListener;

    public MyBottomSheetErrorFragment() {
    }

    public MyBottomSheetErrorFragment(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            errorMessage = savedInstanceState.getString(ARG_ERROR_MESSAGE);
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (errorMessage != null) {
            outState.putString(ARG_ERROR_MESSAGE, errorMessage);
        }
    }

    private ButtonVisibilityCallback callback;

    @SuppressLint("UseCompatLoadingForDrawables")
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        UXCam.tagScreenName(TAG);

        View view = inflater.inflate(R.layout.error_list_layout, container, false);

        btn_help = view.findViewById(R.id.btn_help);
        btn_help.setOnClickListener(v -> {
            PhoneCallHelper.callWithFallback(() -> {
                List<String> stringList = logCursor(MainActivity.CITY_INFO, MyApplication.getContext());
                return stringList.size() > 3 ? stringList.get(3) : "";
            });
//            List<String> stringList = logCursor(MainActivity.CITY_INFO, requireActivity());
//            Intent intent = new Intent(Intent.ACTION_DIAL);
//            String phone = stringList.get(3);
//
//            intent.setData(Uri.parse(phone));
//            startActivity(intent);
        });

        btn_ok = view.findViewById(R.id.btn_ok);
        btn_google_pay = view.findViewById(R.id.btn_google_pay);

        textViewInfo = view.findViewById(R.id.textViewInfo);
        Logger.d(getActivity(), TAG, "onCreateView:errorMessage " + errorMessage);
        errorMessageKey = "";

        if (errorMessage != null && !errorMessage.equals("null")) {
            if (errorMessage.equals(getString(R.string.verify_internet))) {
                errorMessageKey = "verify_internet";
            } else if (errorMessage.equals(getString(R.string.error_message))) {
                errorMessageKey = "error_message";
            } else if (errorMessage.equals(getString(R.string.server_error_connected))) {
                errorMessageKey = "server_error_connected";
            } else if (errorMessage.equals(getString(R.string.sentNotifyMessage))) {
                errorMessageKey = "sentNotifyMessage";
                errorMessage = getString(R.string.app_name) + ": " + getString(R.string.sentNotifyMessage);
            } else if (errorMessage.equals(getString(R.string.order_to_cancel_true))) {
                errorMessageKey = "order_to_cancel_true";
            } else if (errorMessage.equals(getString(R.string.order_to_cancel))) {
                errorMessageKey = "order_to_cancel";
            } else if (errorMessage.equals(getString(R.string.black_list_message))) {
                errorMessageKey = "black_list_message";
            } else if (errorMessage.equals(getString(R.string.ex_st_2))) {
                errorMessageKey = "ex_st_2";
            } else if (errorMessage.equals(getString(R.string.cost_error))) {
                errorMessageKey = "cost_error";
            } else if (errorMessage.equals(getString(R.string.no_cards_info))) {
                errorMessageKey = "no_cards_info";
            } else if (errorMessage.equals(getString(R.string.google_verify_mes))) {
                errorMessageKey = "google_verify_mes";
            } else if (errorMessage.equals(getString(R.string.verify_address))) {
                errorMessageKey = "verify_address";
            } else if (errorMessage.equals(getString(R.string.error_5_min_cancel_card_order))) {
                errorMessageKey = "error_5_min_cancel_card_order";
            } else if (errorMessage.equals(getString(R.string.card_payment_false))) {
                errorMessageKey = "card_payment_false";
            } else if (errorMessage.equals(getString(R.string.black_list_message_err))) {
                errorMessageKey = "black_list_message_err";
            } else if (errorMessage.equals(getString(R.string.server_error_card_payment))) {
                errorMessageKey = "server_error_card_payment";
            } else if (errorMessage.equals(getString(R.string.google_pay_hold_failed_message))) {
                errorMessageKey = "google_pay_hold_failed";
            } else if (errorMessage.equals(getString(R.string.google_pay_hold_server_error_message))) {
                errorMessageKey = "google_pay_hold_server_error";
            } else if (errorMessage.equals(getString(R.string.google_pay_hold_network_error_message))) {
                errorMessageKey = "google_pay_hold_network_error";
            }
        }



        if (errorMessage != null && !errorMessage.equals("null")) {
            textViewInfo.setText(errorMessage);
            switch (errorMessageKey) {
                case "verify_internet":
                case "error_message":
                    textViewInfo.setText(errorMessage);
                    btn_ok.setVisibility(View.GONE);
                    textViewInfo.setOnClickListener(v -> {
                        SQLiteDatabase database = requireActivity().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
                        ContentValues cv = new ContentValues();
                        cv.put("email", "email");
                        database.update(MainActivity.TABLE_USER_INFO, cv, "id = ?", new String[]{"1"});
                        database.close();
                        dismiss();
                        if (NetworkUtils.isNetworkAvailable(requireContext()) && isAdded()) {
                            NavController navController = Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
                            navController.navigate(R.id.nav_visicom, null, new NavOptions.Builder().setPopUpTo(R.id.nav_visicom, true).build());
                        }
                    });
                    break;

                case "server_error_connected":
                    textViewInfo.setOnClickListener(v -> dismiss());
                    btn_ok.setText(getString(R.string.send_email_admin));
                    btn_ok.setOnClickListener(v -> {
                        sendEmailAdmin(errorMessage);
                        dismiss();
                    });

                    String logFilePath = requireActivity().getExternalFilesDir(null) + "/app_log.txt";
                    sendServerErrorToMantis(errorMessage, logFilePath);
                    break;

                case "sentNotifyMessage":
                    textViewInfo.setOnClickListener(v -> dismiss());
                    btn_ok.setText(getString(R.string.ok_add_cost));
                    btn_ok.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.btn_accents));
                    btn_ok.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.colorAccent));
                    btn_ok.setOnClickListener(v -> {
                        Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, requireActivity().getPackageName());
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        requireActivity().startActivity(intent);
                        dismiss();
                    });

                    btn_help.setText(getString(R.string.cancel_button));
                    btn_help.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.buttons_red));
                    btn_help.setBackgroundTintList(ContextCompat.getColorStateList(requireContext(), R.color.selected_text_color_2));
                    btn_help.setOnClickListener(v -> dismiss());
                    break;

                case "order_to_cancel":
                case "order_to_cancel_true":
                    textViewInfo.setOnClickListener(v -> dismiss());
                    btn_ok.setText(getString(R.string.order_to_cancel_review));
                    btn_ok.setOnClickListener(v -> {
                        openActiveOrdersFromNotice();
                        dismiss();
                    });
                    break;

                case "black_list_message":
                case "black_list_message_err", "server_error_card_payment":
                    textViewInfo.setOnClickListener(v -> dismiss());
                    btn_ok.setText(getString(R.string.ok_error));
                    btn_ok.setOnClickListener(v -> {
                        NavDestination currentDestination = navController.getCurrentDestination();
                        if (currentDestination == null || currentDestination.getId() != R.id.nav_visicom) {
                            navController.navigate(R.id.nav_visicom, null, new NavOptions.Builder().setPopUpTo(R.id.nav_visicom, true).build());
                        }
                        dismiss();
                    });
                    break;
                case "card_payment_false":
                    textViewInfo.setOnClickListener(v -> dismiss());
                    btn_ok.setText(getString(R.string.ok_error));
                    btn_ok.setOnClickListener(v -> {
                        dismiss();
                    });
                    break;

                case "ex_st_2":
                    textViewInfo.setOnClickListener(v -> dismiss());
                    btn_ok.setText(getString(R.string.ok_error));
                    btn_ok.setOnClickListener(v -> startActivity(new Intent(requireContext(), MainActivity.class)));
                    break;

                case "cost_error":
                case "error_5_min_cancel_card_order":
                    textViewInfo.setOnClickListener(v -> dismiss());
                    btn_ok.setText(getString(R.string.ok_error));
                    btn_ok.setOnClickListener(v -> dismiss());
                    break;

                case "no_cards_info":
                    textViewInfo.setOnClickListener(v -> restoreOrderButtonsAfterNoCardsDismiss());

                    btn_ok.setText(getString(R.string.link_card));
                    btn_ok.setOnClickListener(v -> {
                        navController.navigate(R.id.nav_card, null, new NavOptions.Builder().build());
                        dismiss();
                    });

                    if (GooglePayAvailabilityHelper.isGooglePayOfferAvailable(requireContext())) {
                        btn_google_pay.setVisibility(View.VISIBLE);
                        btn_google_pay.setOnClickListener(v -> {
                            dismiss();
                            NavDestination destination = navController.getCurrentDestination();
                            int currentId = destination != null ? destination.getId() : 0;
                            if (currentId == R.id.nav_visicom) {
                                VisicomFragment.resumeOrderWithGooglePay(requireContext());
                            } else {
                                PaymentTypeHelper.setGooglePay(requireContext());
                            }
                        });
                    } else {
                        btn_google_pay.setVisibility(View.GONE);
                    }
                    break;

                case "google_pay_hold_failed":
                case "google_pay_hold_server_error":
                case "google_pay_hold_network_error":
                    textViewInfo.setOnClickListener(v -> dismiss());
                    btn_ok.setText(getString(R.string.payment_methods_title));
                    btn_ok.setOnClickListener(v -> {
                        navController.navigate(R.id.nav_card, null, new NavOptions.Builder().build());
                        dismiss();
                    });
                    btn_help.setText(getString(R.string.ok_error));
                    btn_help.setOnClickListener(v -> {
                        NavDestination currentDestination = navController.getCurrentDestination();
                        if (currentDestination != null && currentDestination.getId() == R.id.nav_visicom) {
                            VisicomFragment.btnStaticVisible(View.VISIBLE);
                        }
                        dismiss();
                    });
                    break;

                case "google_verify_mes":
                    textViewInfo.setOnClickListener(v -> {
                        navController.navigate(R.id.nav_account, null, new NavOptions.Builder().setPopUpTo(R.id.nav_account, true).build());
                        dismiss();
                    });

                    btn_ok.setText(R.string.in_account);
                    btn_ok.setOnClickListener(v -> {
                        navController.navigate(R.id.nav_account, null, new NavOptions.Builder().setPopUpTo(R.id.nav_account, true).build());
                        dismiss();
                    });
                    break;

                case "verify_address":
                    textViewInfo.setOnClickListener(view1 -> {
                        List<String> stringList = logCursor(MainActivity.CITY_INFO, requireActivity());
                        String city = stringList.get(1);
                        updateMyPosition(city);
                        restartApplication(requireActivity());
                    });

                    btn_ok.setText(getString(R.string.ok_error));
                    btn_ok.setOnClickListener(v -> {
                        List<String> stringList = logCursor(MainActivity.CITY_INFO, requireActivity());
                        String city = stringList.get(1);
                        updateMyPosition(city);
                        restartApplication(requireActivity());
                    });
                    break;

                default:
                    textViewInfo.setText(getString(R.string.error_message));
                    btn_ok.setText(getString(R.string.try_again));
                    btn_ok.setOnClickListener(v -> startActivity(new Intent(requireContext(), MainActivity.class)));
                    break;
            }

        } else {
            Logger.w(getActivity(), TAG, "errorMessage missing — dismiss fallback");
            textViewInfo.setText("");
            View.OnClickListener dismissListener = v -> dismiss();
            textViewInfo.setOnClickListener(dismissListener);
            btn_ok.setOnClickListener(dismissListener);
        }

        boolean missingMessage = errorMessage == null || errorMessage.equals("null");
        setCancelable(missingMessage || ErrorBottomSheetDismissHelper.allowsDismissOnOutsideTap(errorMessageKey));

        return view;
    }

    @Override
    public void onCancel(@NonNull DialogInterface dialog) {
        if (ErrorBottomSheetDismissHelper.shouldRestoreOrderButtonsOnDismiss(errorMessageKey)) {
            restoreOrderButtonsIfNeeded();
        }
        super.onCancel(dialog);
    }

    @Override
    public void onStart() {
        super.onStart();
        if (!(getDialog() instanceof BottomSheetDialog)) {
            return;
        }
        BottomSheetDialog dialog = (BottomSheetDialog) getDialog();
        FrameLayout bottomSheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
        if (bottomSheet == null) {
            return;
        }
        BottomSheetBehavior<View> behavior = BottomSheetBehavior.from(bottomSheet);
        ViewGroup.LayoutParams layoutParams = bottomSheet.getLayoutParams();
        layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        bottomSheet.setLayoutParams(layoutParams);
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // Получаем callback из активности или родительского фрагмента
        if (getParentFragment() instanceof ButtonVisibilityCallback) {
            callback = (ButtonVisibilityCallback) getParentFragment();
        } else if (getActivity() instanceof ButtonVisibilityCallback) {
            callback = (ButtonVisibilityCallback) getActivity();
        }
    }
    private void restartApplication(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_CANCEL_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.set(AlarmManager.RTC, System.currentTimeMillis() + 500, pendingIntent);
        }

        // Завершаем процесс
        android.os.Process.killProcess(android.os.Process.myPid());
        System.exit(0);
    }
    private void updateMyPosition(String city) {

        double startLat;
        double startLan;
        String position;
        Logger.d(getActivity(), TAG, "updateMyPosition:city "+ city);

        switch (city) {
            case "Kyiv City":
                position = getString(R.string.pos_k);
                startLat = 50.451107;
                startLan = 30.524907;
                phoneNumber = Kyiv_City_phone; // Здесь также добавляем номер телефона
                break;
            case "Dnipropetrovsk Oblast":
                // Днепр
                position = getString(R.string.pos_d);
                startLat = 48.4647;
                startLan = 35.0462;
                phoneNumber = Dnipropetrovsk_Oblast_phone; // Укажите соответствующий номер телефона
                break;
            case "Odessa":
                position = getString(R.string.pos_o);
                startLat = 46.4694;
                startLan = 30.7404;
                phoneNumber = Odessa_phone;
                break;
            case "Zaporizhzhia":
                position = getString(R.string.pos_z);
                startLat = 47.84015;
                startLan = 35.13634;
                phoneNumber = Zaporizhzhia_phone;
                break;
            case "Cherkasy Oblast":
                position = getString(R.string.pos_c);
                startLat = 49.44469;
                startLan = 32.05728;
                phoneNumber = Cherkasy_Oblast_phone;
                break;
            case "Lviv":
                position = getString(R.string.pos_l);
                startLat = 49.83993;
                startLan = 24.02973;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Ivano_frankivsk":
                position = getString(R.string.pos_if);
                startLat = 48.92005;
                startLan = 24.71067;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Vinnytsia":
                position = getString(R.string.pos_v);
                startLat = 49.23325;
                startLan = 28.46865;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Poltava":
                position = getString(R.string.pos_p);
                startLat = 49.59325;
                startLan = 34.54938;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Sumy":
                position = getString(R.string.pos_s);
                startLat = 50.90775;
                startLan = 34.79865;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Kharkiv":
                position = getString(R.string.pos_h);
                startLat = 49.99358;
                startLan = 36.23191;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Chernihiv":
                position = getString(R.string.pos_ch);
                startLat = 51.4933;
                startLan = 31.2972;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Rivne":
                position = getString(R.string.pos_r);
                startLat = 50.6198;
                startLan = 26.2406;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Ternopil":
                position = getString(R.string.pos_t);
                startLat = 49.54479;
                startLan = 25.5990;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Khmelnytskyi":
                position = getString(R.string.pos_kh);
                startLat = 49.41548;
                startLan = 27.00674;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;

            case "Zakarpattya":
                position = getString(R.string.pos_uz);
                startLat = 48.61913;
                startLan = 22.29475;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Zhytomyr":
                position = getString(R.string.pos_zt);
                startLat = 50.26801;
                startLan = 28.68026;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Kropyvnytskyi":
                position = getString(R.string.pos_kr);
                startLat = 48.51159;
                startLan = 32.26982;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Mykolaiv":
                position = getString(R.string.pos_m);
                startLat = 46.97498;
                startLan = 31.99378;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Chernivtsi":
                position = getString(R.string.pos_chr);
                startLat = 48.29306;
                startLan = 25.93484;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "Lutsk":
                position = getString(R.string.pos_ltk);
                startLat = 50.73968;
                startLan = 25.32400;
                phoneNumber = Kyiv_City_phone; // Укажите соответствующий номер телефона
                break;
            case "OdessaTest":
                position = getString(R.string.pos_o);
                startLat = 46.4694;
                startLan = 30.7404;
                phoneNumber = Kyiv_City_phone;
                break;

            default:
                position = getString(R.string.pos_f);
                startLat = 52.13472;
                startLan = 21.00424;
                phoneNumber = Kyiv_City_phone; // Номер телефона по умолчанию
                break;
        }
        position = "";
        cityMaxPay(city);
        SQLiteDatabase database = requireActivity().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);

        ContentValues cv = new ContentValues();

        cv.put("city", city);
        cv.put("phone", phoneNumber);
        database.update(MainActivity.CITY_INFO, cv, "id = ?", new String[]{"1"});

        cv = new ContentValues();
        cv.put("startLat", startLat);
        cv.put("startLan", startLan);
        cv.put("position", position);
        database.update(MainActivity.TABLE_POSITION_INFO, cv, "id = ?",
                new String[] { "1" });

        cv = new ContentValues();
        cv.put("tarif", " ");
        database.update(MainActivity.TABLE_SETTINGS_INFO, cv, "id = ?",
                new String[] { "1" });

        cv = new ContentValues();
        cv.put("payment_type", "nal_payment");

        database.update(MainActivity.TABLE_SETTINGS_INFO, cv, "id = ?",
                new String[] { "1" });
        database.close();

        List<String> settings = new ArrayList<>();

        settings.add(Double.toString(startLat));
        settings.add(Double.toString(startLan));
        settings.add(Double.toString(startLat));
        settings.add(Double.toString(startLan));
        settings.add(position);
        settings.add(position);

        updateRoutMarker(settings);

    }

    private void updateRoutMarker(List<String> settings) {
        Logger.d(requireActivity(), TAG, "updateRoutMarker: " + settings.toString());
        ContentValues cv = new ContentValues();

        cv.put("startLat", Double.parseDouble(settings.get(0)));
        cv.put("startLan", Double.parseDouble(settings.get(1)));
        cv.put("to_lat", Double.parseDouble(settings.get(2)));
        cv.put("to_lng", Double.parseDouble(settings.get(3)));
        cv.put("start", settings.get(4));
        cv.put("finish", settings.get(5));

        // обновляем по id
        SQLiteDatabase database = requireActivity().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        database.update(MainActivity.ROUT_MARKER, cv, "id = ?",
                new String[]{"1"});
        database.close();

    }
    private void cityMaxPay(String city) {


        String BASE_URL =BaseUrlHelper.fromPrefsWithSlash(sharedPreferencesHelperMain);
        CityApiClient cityApiClient = new CityApiClient(BASE_URL);
        CityService cityService = cityApiClient.createService();
        if (cityService == null) {
            Logger.w(requireContext(), TAG, "CityApiClient not ready");
            return;
        }

        // Замените "your_city" на фактическое название города
        Call<CityResponse> call = cityService.getMaxPayValues(city, getString(R.string.application));

        call.enqueue(new Callback<CityResponse>() {
            @Override
            public void onResponse(@NonNull Call<CityResponse> call, @NonNull Response<CityResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CityResponse cityResponse = response.body();
                    if (cityResponse != null) {
                        int cardMaxPay = cityResponse.getCardMaxPay();
                        int bonusMaxPay = cityResponse.getBonusMaxPay();
                        String black_list = cityResponse.getBlack_list();

                        ContentValues cv = new ContentValues();
                        cv.put("card_max_pay", cardMaxPay);
                        cv.put("bonus_max_pay", bonusMaxPay);
                        sharedPreferencesHelperMain.saveValue("black_list", black_list);

                        SQLiteDatabase database = requireActivity().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
                        database.update(MainActivity.CITY_INFO, cv, "id = ?",
                                new String[]{"1"});

                        database.close();




                        // Добавьте здесь код для обработки полученных значений
                    }
                } else {
                    Logger.d(requireActivity(), TAG, "Failed. Error code: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<CityResponse> call, @NonNull Throwable t) {
                FirebaseCrashlytics.getInstance().recordException(t);
                Logger.d(requireActivity(), TAG, "Failed. Error message: " + t.getMessage());
            }
        });
    }


    private void restoreOrderButtonsAfterNoCardsDismiss() {
        restoreOrderButtonsIfNeeded();
        dismiss();
    }

    /** Mantis #135: popUpTo(nav_visicom) только если якорь ещё в стеке. */
    private void openActiveOrdersFromNotice() {
        NavController controller = currentNavController();
        if (controller == null) {
            return;
        }
        NavDestination current = controller.getCurrentDestination();
        int currentId = current != null ? current.getId() : 0;
        if (!CancelReviewNavigationHelper.shouldNavigate(true, currentId, R.id.nav_cancel)) {
            return;
        }
        boolean visicomOnStack = isDestinationOnBackStack(controller, R.id.nav_visicom);
        try {
            navigateToActiveOrders(controller, visicomOnStack);
        } catch (RuntimeException first) {
            Logger.e(getActivity(), TAG, "openActiveOrdersFromNotice: " + first.getMessage());
            try {
                controller.navigate(R.id.nav_cancel);
            } catch (RuntimeException ignored) {
                Logger.e(getActivity(), TAG, "openActiveOrdersFromNotice fallback skipped");
            }
        }
    }

    @Nullable
    private NavController currentNavController() {
        if (getActivity() != null) {
            try {
                return Navigation.findNavController(requireActivity(), R.id.nav_host_fragment_content_main);
            } catch (RuntimeException ignored) {
                // fallback to MainActivity.navController
            }
        }
        return navController;
    }

    private static boolean isDestinationOnBackStack(@NonNull NavController controller, int destId) {
        try {
            controller.getBackStackEntry(destId);
            return true;
        } catch (IllegalArgumentException ignored) {
            return false;
        }
    }

    private static void navigateToActiveOrders(@NonNull NavController controller, boolean visicomOnStack) {
        if (CancelReviewNavigationHelper.shouldPopUpToAnchor(visicomOnStack)) {
            controller.navigate(
                    R.id.nav_cancel,
                    null,
                    new NavOptions.Builder().setPopUpTo(R.id.nav_visicom, true).build());
            return;
        }
        controller.navigate(R.id.nav_cancel);
    }

    private void restoreOrderButtonsIfNeeded() {
        NavDestination destination = navController.getCurrentDestination();
        if (destination == null) {
            return;
        }
        int currentId = destination.getId();
        if (currentId == R.id.nav_visicom) {
            VisicomFragment.btnStaticVisible(View.VISIBLE);
        }
    }

    @Override
    public void onDismiss(@NonNull DialogInterface dialog) {
        super.onDismiss(dialog);
        if (onDismissListener != null) {
            onDismissListener.run();
        }

    }

    @SuppressLint("Range")
    private List<String> logCursor(String table, Context context) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase database = context.openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        Cursor c = database.query(table, null, null, null, null, null, null);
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
        database.close();
        c.close();
        return list;
    }

    @SuppressLint("IntentReset")
    private void sendEmailAdmin (String errorMessage) {

        String subject = getString(R.string.SA_subject) + generateRandomString(10);

        String body = generateEmailBody(errorMessage);


        String[] TO = {supportEmail};

        File logFile = new File(requireActivity().getExternalFilesDir(null), "app_log.txt");

        Intent emailIntent = new Intent(Intent.ACTION_SEND);
        emailIntent.setType("message/rfc822");
        emailIntent.putExtra(Intent.EXTRA_EMAIL, TO);
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
        emailIntent.putExtra(Intent.EXTRA_TEXT, body);
        if (logFile.exists()) {
            Uri uri = FileProvider.getUriForFile(requireActivity(), requireActivity().getPackageName() + ".fileprovider", logFile);
            emailIntent.putExtra(Intent.EXTRA_STREAM, uri);
            emailIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } else {
            Logger.e(requireActivity(), "MyBottomSheetErrorFragment", "Log file does not exist");
        }
        try {
            startActivity(Intent.createChooser(emailIntent, subject));
        } catch (android.content.ActivityNotFoundException e) {
            FirebaseCrashlytics.getInstance().recordException(e);
        }


    }

    private void sendServerErrorToMantis(String errorMessage, String logFilePath) {
        Context appContext = requireContext().getApplicationContext();
        String body = generateEmailBody(errorMessage);
        File logFile = new File(logFilePath);

        new Thread(() -> {
            try {
                MantisBugReportSender.sendWithFallback(
                        appContext,
                        getString(R.string.bug_report_header),
                        getString(R.string.problem_label),
                        getString(R.string.device_info_header),
                        getString(R.string.report_date),
                        new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault()).format(new Date()),
                        getString(R.string.logs),
                        getString(R.string.no_logs),
                        getString(R.string.bug_report_header),
                        getAppVersionName(appContext),
                        errorMessage,
                        body,
                        logFile
                );
            } catch (Exception e) {
                Logger.e(requireActivity(), TAG, "Mantis server error report failed: " + e.getMessage());
            }
        }).start();
    }

    private String getAppVersionName(Context context) {
        try {
            return context.getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (Exception e) {
            return getString(R.string.unknown);
        }
    }

    public String generateEmailBody(String errorMessage) {

        List<String> stringList = logCursor(MainActivity.CITY_INFO, requireActivity());
        List<String> userList = logCursor(MainActivity.TABLE_USER_INFO, requireActivity());


        // Определение города

        String city;
        String input = stringList.get(1);

        switch (input) {
            case "Dnipropetrovsk Oblast":
                city = getString(R.string.Dnipro_city);
                break;
            case "OdessaTest":
                city = getString(R.string.OdessaTest);
                break;
            case "Odessa":
                city = getString(R.string.city_odessa);
                break;
            case "Zaporizhzhia":
                city = getString(R.string.city_zaporizhzhia);
                break;
            case "Cherkasy Oblast":
                city = getString(R.string.city_cherkassy);
                break;
            case "Lviv":
                city = getString(R.string.city_lviv);
                break;
            case "Ivano_frankivsk":
                city = getString(R.string.city_ivano_frankivsk);
                break;
            case "Vinnytsia":
                city = getString(R.string.city_vinnytsia);
                break;
            case "Poltava":
                city = getString(R.string.city_poltava);
                break;
            case "Sumy":
                city = getString(R.string.city_sumy);
                break;
            case "Kharkiv":
                city = getString(R.string.city_kharkiv);
                break;
            case "Chernihiv":
                city = getString(R.string.city_chernihiv);
                break;
            case "Rivne":
                city = getString(R.string.city_rivne);
                break;
            case "Ternopil":
                city = getString(R.string.city_ternopil);
                break;
            case "Khmelnytskyi":
                city = getString(R.string.city_khmelnytskyi);
                break;
            case "Zakarpattya":
                city = getString(R.string.city_zakarpattya);
                break;
            case "Zhytomyr":
                city = getString(R.string.city_zhytomyr);
                break;
            case "Kropyvnytskyi":
                city = getString(R.string.city_kropyvnytskyi);
                break;
            case "Mykolaiv":
                city = getString(R.string.city_mykolaiv);
                break;
            case "Chernivtsi":
                city = getString(R.string.city_chernivtsi);
                break;
            case "Lutsk":
                city = getString(R.string.city_lutsk);
                break;
            default:
                city = getString(R.string.Kyiv_city);
                break;
        }

        // Формирование тела сообщения

        return errorMessage + "\n"+
                getString(R.string.SA_info_pas) + "\n" +
                getString(R.string.SA_info_city) + " " + city + "\n" +
                getString(R.string.SA_pas_text) + " " + getString(R.string.version) + "\n" +
                getString(R.string.SA_user_text) + " " + userList.get(4) + "\n" +
                getString(R.string.SA_email) + " " + userList.get(3) + "\n";
//                + getString(R.string.SA_phone_text) + " " + userList.get(2) + "\n" + "\n";
    }


    private String generateRandomString(int length) {
        String characters = "012345678901234567890123456789";
        StringBuilder randomString = new StringBuilder();

        Random random = new Random();
        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(characters.length());
            char randomChar = characters.charAt(randomIndex);
            randomString.append(randomChar);
        }

        return randomString.toString();
    }
    /**
     * Устанавливает слушатель, который будет вызван при закрытии диалога
     */
    public void setOnDismissListener(Runnable listener) {
        this.onDismissListener = listener;
    }

    /** Скрывает шторку «Замовлення в роботі», если она уже открыта. */
    public static void dismissScheduledTripsNotice(@Nullable FragmentManager fragmentManager) {
        if (fragmentManager == null) {
            return;
        }
        Fragment existing = fragmentManager.findFragmentByTag(TAG_SCHEDULED_TRIPS);
        if (existing instanceof MyBottomSheetErrorFragment) {
            ((MyBottomSheetErrorFragment) existing).dismissAllowingStateLoss();
        }
    }

    /** Показывает шторку о заказах в работе / запланированных поездках. */
    public static void showScheduledTripsNotice(@Nullable FragmentManager fragmentManager, @NonNull Context context) {
        if (fragmentManager == null) {
            return;
        }
        if (ExecutionStatusViewModel.shouldSuppressActiveOrderNotice()) {
            return;
        }
        if (MainActivity.currentNavDestination == R.id.nav_finish_separate
                || MainActivity.currentNavDestination == R.id.nav_cacheOrder) {
            return;
        }
        if (EarlyOrderNavigationHelper.isSubmitInProgress()
                || EarlyOrderNavigationHelper.isEarlyNavigationDone()) {
            return;
        }
        DatabaseHelperUid db = new DatabaseHelperUid(context);
        if (!db.hasAnyCancelOrders()) {
            return;
        }
        Fragment existing = fragmentManager.findFragmentByTag(TAG_SCHEDULED_TRIPS);
        if (existing instanceof MyBottomSheetErrorFragment && existing.isAdded()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (now - lastScheduledTripsShownAtMs < SCHEDULED_TRIPS_DEBOUNCE_MS) {
            return;
        }
        lastScheduledTripsShownAtMs = now;
        String message = db.hasUpcomingScheduledOrders()
                ? context.getString(R.string.order_to_cancel_true)
                : context.getString(R.string.order_to_cancel);
        MyBottomSheetErrorFragment sheet = new MyBottomSheetErrorFragment(message);
        if (fragmentManager.isStateSaved()) {
            fragmentManager.beginTransaction()
                    .add(sheet, TAG_SCHEDULED_TRIPS)
                    .commitAllowingStateLoss();
        } else {
            sheet.show(fragmentManager, TAG_SCHEDULED_TRIPS);
        }
    }

}

