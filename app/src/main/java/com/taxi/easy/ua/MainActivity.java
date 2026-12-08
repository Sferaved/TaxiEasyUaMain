package com.taxi.easy.ua;

import com.taxi.easy.ua.utils.city.BaseUrlHelper;

import static android.view.View.GONE;
import static com.taxi.easy.ua.androidx.startup.MyApplication.getContext;
import static com.taxi.easy.ua.androidx.startup.MyApplication.sharedPreferencesHelperMain;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteStatement;
import android.graphics.drawable.GradientDrawable;
import android.location.LocationManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.NavDestination;
import androidx.navigation.NavOptions;
import androidx.navigation.Navigation;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.work.Constraints;
import androidx.work.Data;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import com.firebase.ui.auth.AuthUI;
import com.firebase.ui.auth.FirebaseAuthUIActivityResultContract;
import com.firebase.ui.auth.IdpResponse;
import com.firebase.ui.auth.data.model.FirebaseAuthUIAuthenticationResult;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.navigation.NavigationView;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.model.InstallErrorCode;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.google.firebase.messaging.FirebaseMessaging;
import com.taxi.easy.ua.androidx.startup.MyApplication;
import com.taxi.easy.ua.databinding.ActivityMainBinding;
import com.taxi.easy.ua.utils.dialog.UklonAlertDialog;
import com.taxi.easy.ua.ui.card.CardInfo;
import com.taxi.easy.ua.ui.cities.api.CityApiClient;
import com.taxi.easy.ua.ui.cities.api.CityResponse;
import com.taxi.easy.ua.ui.cities.api.CityService;
import com.taxi.easy.ua.ui.cities.check.CityCheckActivity;
import com.taxi.easy.ua.ui.clear.AppDataUtils;
import com.taxi.easy.ua.ui.finish.OrderResponse;
import com.taxi.easy.ua.ui.finish.fragm.FinishSeparateFragment;
import com.taxi.easy.ua.ui.home.HomeFragment;
import com.taxi.easy.ua.ui.visicom.VisicomFragment;
import com.taxi.easy.ua.ui.weather.WeatherApiHelper;
import com.taxi.easy.ua.ui.weather.WeatherResponse;
import com.taxi.easy.ua.ui.wfp.token.CallbackResponseWfp;
import com.taxi.easy.ua.ui.wfp.token.CallbackServiceWfp;
import com.taxi.easy.ua.utils.bottom_sheet.MyBottomSheetGPSFragment;
import com.taxi.easy.ua.utils.bottom_sheet.MyBottomSheetMessageFragment;
import com.taxi.easy.ua.utils.auth.SignInLaunchGuard;
import com.taxi.easy.ua.utils.bugreport.BugReportHelper;
import com.taxi.easy.ua.utils.centrifugo.CentrifugoManager;
import com.taxi.easy.ua.utils.connect.NetworkMonitor;
import com.taxi.easy.ua.utils.connect.NetworkUtils;
import com.taxi.easy.ua.utils.download.AppUpdater;
import com.taxi.easy.ua.utils.log.Logger;
import com.taxi.easy.ua.utils.model.ExecutionStatusViewModel;
import com.taxi.easy.ua.utils.model.OrderViewModel;
import com.taxi.easy.ua.utils.network.RetryInterceptor;
import com.taxi.easy.ua.utils.notify.NotificationHelper;
import com.taxi.easy.ua.utils.notify.NotificationPermissionPromptPolicy;
import com.taxi.easy.ua.utils.permissions.UserPermissions;
import com.taxi.easy.ua.utils.phone_state.PhoneCallHelper;
import com.taxi.easy.ua.utils.preferences.SharedPreferencesHelper;
import com.taxi.easy.ua.utils.pusher.PusherManager;
import com.taxi.easy.ua.utils.review.AppReviewManager;
import com.taxi.easy.ua.utils.ui.CostCalculationProgressBar;
import com.taxi.easy.ua.utils.user.del_server.ApiUserService;
import com.taxi.easy.ua.utils.user.del_server.CallbackUser;
import com.taxi.easy.ua.utils.user.del_server.RetrofitClient;
import com.taxi.easy.ua.utils.user.del_server.UserFindResponse;
import com.taxi.easy.ua.utils.user.user_verify.VerifyUserTask;
import com.taxi.easy.ua.utils.analytics.AdsConversionHelper;
import com.taxi.easy.ua.utils.worker.AddUserNoNameWorker;
import com.taxi.easy.ua.utils.worker.CheckPushPermissionWorker;
import com.taxi.easy.ua.utils.worker.GetCardTokenWfpWorker;
import com.taxi.easy.ua.utils.worker.utils.WfpUtils;
import com.taxi.easy.ua.utils.inclusive.InclusiveTransportPromptCoordinator;
import com.taxi.easy.ua.utils.worker.InclusiveTransportPreferenceWorker;
import com.taxi.easy.ua.utils.worker.InsertPushDateWorker;
import com.taxi.easy.ua.utils.worker.UpdatePushDateWorker;
import com.taxi.easy.ua.utils.worker.UpdateUserInfoWorker;
import com.taxi.easy.ua.utils.worker.UserPhoneFromFbWorker;
import com.taxi.easy.ua.utils.worker.VersionFromMarketWorker;
import com.taxi.easy.ua.utils.worker.utils.SaveIPWithEmailUtils;
import com.taxi.easy.ua.utils.worker.utils.TokenUtils;
import com.taxi.easy.ua.widget.WeatherNotificationHelper;

import org.json.JSONException;

import java.io.File;
import java.net.MalformedURLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import im.crisp.client.external.ChatActivity;
import im.crisp.client.external.Crisp;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import com.taxi.easy.ua.utils.db.CursorReadHelper;
import com.taxi.easy.ua.ui.landing.LandingAction;
import com.taxi.easy.ua.ui.landing.LandingCityHelper;
import com.taxi.easy.ua.ui.landing.LandingFragment;
import com.taxi.easy.ua.ui.landing.LandingIntroHelper;
import com.taxi.easy.ua.ui.landing.LandingLanguageHelper;
import com.taxi.easy.ua.ui.landing.LandingNavigationHelper;
import com.taxi.easy.ua.utils.auth.GuestSessionHelper;
import com.taxi.easy.ua.utils.order.EarlyOrderNavigationHelper;


public class MainActivity extends AppCompatActivity implements LandingFragment.LandingHost {
    private static final String TAG = "MainActivity";

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(com.taxi.easy.ua.utils.helpers.LocaleHelper.wrapContext(newBase));
    }
    private static final ExecutorService DB_INIT_EXECUTOR = Executors.newSingleThreadExecutor();
    public static String supportEmail;
    public static String utaxKey;

    @SuppressLint("StaticFieldLeak")
    private static AppUpdater appUpdater;

    public static String order_id;
    public static String invoiceId;

    public static final String DB_NAME = "data_14052026_0";

    /**
     * Table section
     */
    public static final String TABLE_USER_INFO = "userInfo";
    public static final String TABLE_SETTINGS_INFO = "settingsInfo";
    public static final String TABLE_ORDERS_INFO = "ordersInfo";
    public static final String TABLE_SERVICE_INFO = "serviceInfo";
    public static final String TABLE_ADD_SERVICE_INFO = "serviceAddInfo";
    public static final String CITY_INFO = "cityInfo";
    public static final String ROUT_HOME = "routHome";
    public static final String ROUT_GEO = "routGeo";
    public static final String ROUT_MARKER = "routMarker";

    public static final String TABLE_POSITION_INFO = "myPosition";
    public static final String TABLE_WFP_CARDS = "tableWfpCards";
    public static final String TABLE_FONDY_CARDS = "tableFondyCards";
    public static final String TABLE_MONO_CARDS = "tableMonoCards";

    public static final String TABLE_LAST_PUSH = "tableLastPush";
    public static Cursor cursorDb;
    public static boolean firstStart;
    public static String uid;
    public static String uid_Double;

    public static String paySystemStatus = "nal_payment";
    private AppBarConfiguration mAppBarConfiguration;

    /**
     * Api section
     */

    public static final String api = "apiTest";

    /**
     * Phone section
     */
    public static final String Kyiv_City_phone = "tel:0674443804";

    public static SQLiteDatabase database;
    public static Menu navMenu;
    public static MenuItem navVisicomMenuItem;

    public static String apiKeyMapBox;
    public static String apiKey;
    public static String weatherKey;

    VisicomFragment visicomFragment;

    public static Map<String, String> costMap;


    public static final String PERMISSION_REQUEST_COUNT_KEY = "PermissionRequestCount";
    public static boolean location_update;


    @SuppressLint("StaticFieldLeak")
    public static NavController navController;

    String city;
    public String newTitle;
    public static List<Call<?>> activeCalls = new ArrayList<>();
    NavigationView navigationView;

    String baseUrl;
    @SuppressLint("StaticFieldLeak")
    public static PusherManager pusherManager;
    public static ExecutionStatusViewModel viewModel;
    public static OrderResponse orderResponse;

    public static int currentNavDestination = -1; // ID текущего экрана
    ActivityMainBinding binding;
    static AppUpdateManager appUpdateManager;
    public ActivityResultLauncher<Intent> exactAlarmLauncher;
    public ActivityResultLauncher<Intent> batteryOptimizationLauncher;
    private NetworkMonitor networkMonitor;
    public static OrderViewModel orderViewModel;
    //    ExecutorService executor;
    Constraints constraints;
    @SuppressLint("StaticFieldLeak")
    public static ImageButton button1;
    private CentrifugoManager centrifugoManager;
    private final Handler networkUiHandler = new Handler(Looper.getMainLooper());
    private Runnable bannerRecheckRunnable;
    private Runnable networkRestoredRunnable;
    /** true после события «нет сети» — пересчёт заказа только при восстановлении. */
    private boolean networkWasOfflineForReload;
    private AppReviewManager appReviewManager;
    public AppReviewManager getAppReviewManager() {
        return appReviewManager;
    }
    private BugReportHelper bugReportHelper;

    private boolean isVerificationRequired = false;  // Флаг, что требуется верификация
    private AlertDialog verificationDialog = null;   // Ссылка на диалог
    private AlertDialog inclusiveTransportDialog = null;
    private boolean isWaitingForVerification = false;
    private LandingAction pendingLandingAction = null;
    private boolean suppressGuestNavGuard = false;
    /** showLandingPage вызвали до готовности NavController — показать позже. */
    private boolean pendingShowLanding = false;
    private static final String PREF_LANDING_INTRO_VERSION = "landing_intro_version_code";

    @SuppressLint("SourceLockedOrientationActivity")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Установка локали перед вызовом super.onCreate()
//        String localeCode = (String) MyApplication.sharedPreferencesHelperMain.getValue("locale", Locale.getDefault().getLanguage());
//        applyLocale(localeCode);
        super.onCreate(savedInstanceState);
        bugReportHelper = new BugReportHelper(this);
        PhoneCallHelper.initWithActivity(this);
        //PhoneCallHelper.ensureCallPermission();
        if (getIntent() != null && getIntent().hasExtra("shortcut_action")) {
            String action = getIntent().getStringExtra("shortcut_action");

            switch (action) {
                case "order":
                    openOrderScreen();
                    break;
                case "driver":
                    openDriverScreen();
                    break;
                case "weather_notification":  // ДОБАВЬТЕ ЭТОТ КЕЙС 👇
                    sendWeatherNotificationFromShortcut();
                    break;

            }
        }

        if (!sharedPreferencesHelperMain.contains(NotificationPermissionPromptPolicy.KEY_REQUESTED)) {
            sharedPreferencesHelperMain.saveValue(NotificationPermissionPromptPolicy.KEY_REQUESTED, false);
        }

        constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        final boolean databaseAlreadyInitialized = isDatabaseInitialized();
        if (!databaseAlreadyInitialized) {
            try {
                initDB();
            } catch (MalformedURLException | JSONException | InterruptedException e) {
                FirebaseCrashlytics.getInstance().recordException(e);
            }
        }

// Ініціалізація менеджера оцінювання
        appReviewManager = new AppReviewManager(this);

        orderViewModel = new ViewModelProvider(this).get(OrderViewModel.class);


        // Проверка, есть ли сохранённый "pending" orderCost


        // Инициализация View Binding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        setContentView(binding.getRoot());

        // Установка Toolbar как ActionBar
        setSupportActionBar(binding.appBarMain.toolbar);
        setupNoInternetBanner();

        // Настройка Navigation
        DrawerLayout drawer = binding.drawerLayout;
        navigationView = binding.navView;
        navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_main);
        // Холодный старт: гость → лендинг; авторизованный → сразу заказ (без лендинга).
        if (savedInstanceState == null) {
            EarlyOrderNavigationHelper.clearSubmitState();
            navController.setGraph(R.navigation.mobile_navigation);
            if (LandingIntroHelper.shouldOpenLandingOnColdStart(true, isGuestSession())) {
                showLandingPage();
            } else if (LandingIntroHelper.shouldEnterOrderOnColdStart(true, isGuestSession())) {
                markLandingIntroShownForCurrentVersion();
                openSignedInHome();
            }
        } else {
            flushPendingLandingIfNeeded();
        }

        // Добавляем слушатель изменения направления
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            currentNavDestination = destination.getId();
            updateShellForDestination(destination.getId());
            enforceGuestNavigation(destination.getId());
        });

        mAppBarConfiguration = new AppBarConfiguration.Builder(
                R.id.nav_landing,
                R.id.nav_visicom,
                R.id.nav_cancel,
                R.id.nav_about,
                R.id.nav_uid,
                R.id.nav_bonus,
                R.id.nav_card,
                R.id.nav_account,
                R.id.nav_author,
                R.id.nav_finish_separate,
                R.id.nav_search,
                R.id.nav_cacheOrder,
                R.id.nav_map,
                R.id.nav_city,
                R.id.nav_settings,
                R.id.nav_options,
                R.id.nav_anr,
                R.id.nav_weather
        ).setOpenableLayout(drawer).build();

        // Связывание Navigation с UI
        NavigationUI.setupActionBarWithNavController(this, navController, mAppBarConfiguration);
        navigationView.setNavigationItemSelectedListener(item -> {
            if (isGuestSession()) {
                binding.drawerLayout.closeDrawers();
                requestAuthForLandingAction(null);
                return true;
            }
            boolean handled = NavigationUI.onNavDestinationSelected(item, navController);
            if (handled) {
                binding.drawerLayout.closeDrawers();
            }
            return handled;
        });
        if (getIntent() != null && getIntent().getBooleanExtra("open_weather", false)) {
            navController.navigate(R.id.nav_visicom);
        }
        // Инициализация меню и элементов
        navMenu = navigationView.getMenu();
        navVisicomMenuItem = navMenu.findItem(R.id.nav_visicom);

        // Явная обработка нажатий в NavigationView
        navigationView.setNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();
            NavDestination currentDestination = navController.getCurrentDestination();
            if (currentDestination != null && currentDestination.getId() != itemId) {
                navController.popBackStack(); // Очистить стек
                navController.navigate(itemId);
            }
            drawer.closeDrawer(GravityCompat.START);
            return true;
        });

        // Инициализация ViewModel

        viewModel = new ViewModelProvider(this).get(ExecutionStatusViewModel.class);
        sharedPreferencesHelperMain.saveValue("setStatusX", true);


        // Инициализация ActivityResultLauncher
        exactAlarmLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Logger.d(this, "MainActivity", "Exact Alarm permission result received");
                });

        batteryOptimizationLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    Logger.d(this, "MainActivity", "Battery optimization ignore permission result received");
                });

        // Логирование и очистка старых логов
        Logger.i(this, TAG, "*******************************************************************************");
        Logger.i(this, TAG, "MainActivity started");
        Logger.i(this, TAG, getString(R.string.application));
        Logger.i(this, TAG, getString(R.string.version));

        // Логирование информации об устройстве
        String model = Build.MODEL;
        String androidVersion = Build.VERSION.RELEASE;
        int sdkVersion = Build.VERSION.SDK_INT;
        Logger.i(this, TAG, "device: " + model);
        Logger.i(this, TAG, "android_version: " + androidVersion);
        Logger.i(this, TAG, "Build.VERSION.SDK_INT: " + sdkVersion);

        // Инициализация ресивера для отслеживания сети

        networkMonitor = new NetworkMonitor(this);
        networkMonitor.setListener(isConnected -> runOnUiThread(() -> {
            updateInternetBannerVisibility();
            if (isConnected) {
                if (networkWasOfflineForReload) {
                    networkWasOfflineForReload = false;
                    scheduleReloadAfterNetworkRestored();
                }
            } else {
                networkWasOfflineForReload = true;
            }
        }));
        networkMonitor.startMonitoring();
        if (databaseAlreadyInitialized) {
            DB_INIT_EXECUTOR.execute(() -> {
                try {
                    initDB();
                    runOnUiThread(() -> {
                        if (NetworkUtils.isNetworkAvailable(MainActivity.this)) {
                            newUser();
                        } else if (isGuestSession()) {
                            showLandingPage();
                        } else {
                            openSignedInHome();
                        }
                    });
                } catch (MalformedURLException | JSONException | InterruptedException e) {
                    runOnUiThread(() -> FirebaseCrashlytics.getInstance().recordException(e));
                }
            });
        }
        // Настройка Action Bar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowCustomEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            View customView = getLayoutInflater().inflate(R.layout.custom_action_bar_title, null);
            getSupportActionBar().setCustomView(customView, new androidx.appcompat.app.ActionBar.LayoutParams(
                    androidx.appcompat.app.ActionBar.LayoutParams.MATCH_PARENT,
                    androidx.appcompat.app.ActionBar.LayoutParams.MATCH_PARENT));
            TextView titleTextView = customView.findViewById(R.id.action_bar_title);
            button1 = customView.findViewById(R.id.button1);

            setCityAppbar(); // Предполагается, что метод существует и корректен
            titleTextView.setText(newTitle);


            // Установка обработчиков нажатий
            View.OnClickListener clickListener = v -> {
                Logger.d(this, TAG, "Обработчик нажатия, сеть доступна: " + NetworkUtils.isNetworkAvailable(this));
                if (!NetworkUtils.isNetworkAvailable(this)) {
                    Toast.makeText(this, R.string.network_no_internet, Toast.LENGTH_LONG).show();
                    Logger.w(this, TAG, "NO INTERNET - Showing toast message");
                    return;
                }
                NavDestination current = navController.getCurrentDestination();
                if (current == null || isCitySwitchBlockedDestination(current.getId())) {
                    Logger.d(this, "CityCheckFrgment", "City switch blocked on current screen");
                    return;
                }
                Logger.d(this, "CityCheckFrgment", "Navigating to nav_city");
                navController.navigate(R.id.nav_city, null, new NavOptions.Builder()
                        .setPopUpTo(R.id.nav_city, true)
                        .build());
            };
            int currentDestId = Objects.requireNonNull(navController.getCurrentDestination()).getId();
            if (!isCitySwitchBlockedDestination(currentDestId)) {
                Logger.d(this, "CityCheckFrgment", "Navigating to nav_city");
                titleTextView.setOnClickListener(clickListener);
                button1.setOnClickListener(clickListener);
            } else {
                titleTextView.setOnClickListener(null);
                titleTextView.setClickable(false);
                if (button1 != null) {
                    button1.setOnClickListener(null);
                    button1.setClickable(false);
                }
            }


        }

        // Проверка разрешений на доступ к местоположению
        MainActivity.location_update = checkLocationPermission();

        sharedPreferencesHelperMain.saveValue("time", "no_time");
        sharedPreferencesHelperMain.saveValue("date", "no_date");
        sharedPreferencesHelperMain.saveValue("comment", "no_comment");

        if (!databaseAlreadyInitialized) {
            newUser();
        }
    }

    /**
     * Отправка уведомления о погоде из контекстного меню (App Shortcut)
     */
    private void sendWeatherNotificationFromShortcut() {
        String TAG = "sendWeatherNotificationFromShortcut";
        Logger.d(this, TAG, "=== START: Weather notification requested from shortcut ===");

        // Логируем информацию о устройстве
        Logger.d(this, TAG, "Android SDK version: " + Build.VERSION.SDK_INT);
        Logger.d(this, TAG, "Android version name: " + Build.VERSION.RELEASE);

        // Проверяем разрешение на уведомления для Android 13+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    == PackageManager.PERMISSION_GRANTED;

            if (!hasPermission) {
                // Проверяем, запрашивали ли уже разрешение
                boolean alreadyRequested = (boolean) sharedPreferencesHelperMain.getValue(
                        NotificationPermissionPromptPolicy.KEY_REQUESTED, false);

                if (!alreadyRequested) {
                    // Если не запрашивали - запрашиваем
                    markNotificationRuntimePermissionRequested();
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
                }

                Toast.makeText(this, R.string.notify_perm_toast, Toast.LENGTH_LONG).show();
                return;
            }
        }

        // Получаем  погоду

            String apiKey = WeatherApiHelper.getApiKey(this);
            Logger.d(this, TAG, "API Key retrieved: " + (apiKey != null ? (apiKey.isEmpty() ? "EMPTY" : "present (length=" + apiKey.length() + ")") : "NULL"));

            if (apiKey != null && !apiKey.isEmpty()) {
                String city = getCurrentCityName();
                Logger.d(this, TAG, "Fetching weather for city: '" + city + "'");
                Logger.d(this, TAG, "Calling WeatherApiHelper.fetchWeatherAsync()...");

                WeatherApiHelper.fetchWeatherAsync(this, city, apiKey, new WeatherApiHelper.WeatherCallback() {
                    private static final String CALLBACK_TAG = "WeatherCallback";

                    @Override
                    public void onSuccess(WeatherResponse w) {
                        Logger.d(MainActivity.this, CALLBACK_TAG, "=== API CALLBACK: onSuccess ===");
                        Logger.d(MainActivity.this, CALLBACK_TAG, "Weather data received successfully");

                        try {
                            Logger.d(MainActivity.this, CALLBACK_TAG, "Received weather data:");
                            Logger.d(MainActivity.this, CALLBACK_TAG, "  - Temperature: " + (w.getMain() != null ? w.getMain().getTemp() + "°C" : "N/A"));
                            Logger.d(MainActivity.this, CALLBACK_TAG, "  - Humidity: " + (w.getMain() != null ? w.getMain().getHumidity() + "%" : "N/A"));
                            Logger.d(MainActivity.this, CALLBACK_TAG, "  - City: " + w.getName());
                        } catch (Exception e) {
                            Logger.e(MainActivity.this, CALLBACK_TAG, "Error logging received weather: " + e.getMessage());
                        }

                        // Сохраняем в кэш
                        Logger.d(MainActivity.this, CALLBACK_TAG, "Caching weather data...");
                        WeatherApiHelper.cacheWeather(MainActivity.this, w);
                        Logger.d(MainActivity.this, CALLBACK_TAG, "Weather data cached successfully");

                        String cityName = getCurrentCityName();
                        Logger.d(MainActivity.this, CALLBACK_TAG, "Current city name: '" + cityName + "'");

                        Logger.d(MainActivity.this, CALLBACK_TAG, "Showing weather notification...");
                        WeatherNotificationHelper.showWeatherNotification(MainActivity.this, w, cityName);
                        Logger.d(MainActivity.this, CALLBACK_TAG, "Weather notification shown");

                        runOnUiThread(() -> {
                            String successMsg = getString(R.string.whethee_send_mes);
                            Toast.makeText(MainActivity.this, successMsg, Toast.LENGTH_SHORT).show();
                            Logger.d(MainActivity.this, CALLBACK_TAG, "Toast shown: " + successMsg);
                        });

                        Logger.d(MainActivity.this, CALLBACK_TAG, "=== WEATHER NOTIFICATION SUCCESSFULLY SENT (from API) ===");
                    }

                    @Override
                    public void onFailure(String error) {
                        Logger.e(MainActivity.this, CALLBACK_TAG, "=== API CALLBACK: onFailure ===");
                        Logger.e(MainActivity.this, CALLBACK_TAG, "Error message: " + error);
                        Logger.e(MainActivity.this, CALLBACK_TAG, "Weather fetch failed!");

                        runOnUiThread(() -> {
                            String errorMsg = getString(R.string.error_whether_mes);
                            Toast.makeText(MainActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                            Logger.d(MainActivity.this, CALLBACK_TAG, "Error toast shown: " + errorMsg);
                        });

                        Logger.e(MainActivity.this, CALLBACK_TAG, "=== WEATHER NOTIFICATION FAILED ===");
                    }
                });

                Logger.d(this, TAG, "Async weather fetch initiated, waiting for callback...");

            } else {
                Logger.e(this, TAG, "❌ API Key is missing or empty!");
                Logger.e(this, TAG, "API Key value: " + (apiKey == null ? "null" : "empty string"));
                Logger.e(this, TAG, "Cannot fetch weather data without valid API key");
                Logger.e(this, TAG, "=== WEATHER NOTIFICATION FAILED: No API key ===");
            }


        Logger.d(this, TAG, "=== END: sendWeatherNotificationFromShortcut method ===");
    }

    /**
     * Получает название текущего города для отображения
     */
    private String getCurrentCityName() {

        List<String> stringList = logCursor(MainActivity.CITY_INFO);
        String city = stringList.get(1);
        String cityMenu;
        switch (city){
            case "Kyiv City":
                cityMenu =  getString(R.string.Kyiv_city);
                break;
            case "Dnipropetrovsk Oblast":
                cityMenu = getString(R.string.Dnipro_city);
                break;
            case "Odessa":
            case "OdessaTest":
                cityMenu = getString(R.string.city_odessa);
                break;
            case "Zaporizhzhia":
                cityMenu = getString(R.string.city_zaporizhzhia);
                break;
            case "Cherkasy Oblast":
                cityMenu = getString(R.string.Cherkasy);
                break;
            case "Lviv":
                cityMenu = getString(R.string.city_lviv);
                break;
            case "Ivano_frankivsk":
                cityMenu = getString(R.string.city_ivano_frankivsk);
                break;
            case "Vinnytsia":
                cityMenu = getString(R.string.city_vinnytsia);
                break;
            case "Poltava":
                cityMenu = getString(R.string.city_poltava);
                break;
            case "Sumy":
                cityMenu = getString(R.string.city_sumy);
                break;
            case "Kharkiv":
                cityMenu = getString(R.string.city_kharkiv);
                break;
            case "Chernihiv":
                cityMenu = getString(R.string.city_chernihiv);
                break;
            case "Rivne":
                cityMenu = getString(R.string.city_rivne);
                break;
            case "Ternopil":
                cityMenu = getString(R.string.city_ternopil);
                break;
            case "Khmelnytskyi":
                cityMenu = getString(R.string.city_khmelnytskyi);
                break;
            case "Zakarpattya":
                cityMenu = getString(R.string.city_zakarpattya);
                break;
            case "Zhytomyr":
                cityMenu = getString(R.string.city_zhytomyr);
                break;
            case "Kropyvnytskyi":
                cityMenu = getString(R.string.city_kropyvnytskyi);
                break;
            case "Mykolaiv":
                cityMenu = getString(R.string.city_mykolaiv);
                break;
            case "Chernivtsi":
                cityMenu = getString(R.string.city_chernivtsi);
                break;
            case "Lutsk":
                cityMenu = getString(R.string.city_lutsk);
                break;
            default:
                cityMenu = getString(R.string.Kyiv_city);
        }


//        return getCityName(city);
        return  cityMenu;
    }

    /**
     * Получает название текущего города для API
     */
    private String getCurrentCityForApi() {
        List<String> stringList = logCursor(CITY_INFO);
        if (stringList == null || stringList.size() < 2) {
            return "Kyiv";
        }

        String city = stringList.get(1);
        switch (city) {
            case "Kyiv City": return "Kyiv";
            case "Dnipropetrovsk Oblast": return "Dnipro";
            case "Odessa": return "Odessa";
            case "Lviv": return "Lviv";
            case "Kharkiv": return "Kharkiv";
            default: return "Kyiv";
        }
    }

    private View getNoInternetBannerView() {
        return binding.appBarMain.noInternetBanner.getRoot();
    }

    private void setupNoInternetBanner() {
        View retryButton = binding.appBarMain.noInternetBanner.bannerRetryButton;
        retryButton.setOnClickListener(v -> {
            if (networkMonitor != null) {
                networkMonitor.forceCheck();
            }
            updateInternetBannerVisibility();
            if (isOnlineForUser()) {
                onNetworkConnectivityRestored();
            } else {
                Toast.makeText(this, R.string.network_still_down, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isOnlineForUser() {
        return NetworkUtils.isNetworkAvailable(this);
    }

    private void scheduleReloadAfterNetworkRestored() {
        if (networkRestoredRunnable != null) {
            networkUiHandler.removeCallbacks(networkRestoredRunnable);
        }
        networkRestoredRunnable = () -> {
            updateInternetBannerVisibility();
            if (!isFinishing() && !isDestroyed() && isOnlineForUser()) {
                onNetworkConnectivityRestored();
            }
        };
        networkUiHandler.postDelayed(networkRestoredRunnable, 500);
    }

    private void onNetworkConnectivityRestored() {
        hideNoInternetBanner();
        CostCalculationProgressBar.setCalculationInProgress(false);
        reloadVisicomOrderIfVisible();
    }

    private void reloadVisicomOrderIfVisible() {
        if (navController == null) {
            return;
        }
        if (navController.getCurrentDestination() == null
                || navController.getCurrentDestination().getId() != R.id.nav_visicom) {
            return;
        }
        Fragment navHost = getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment_content_main);
        if (!(navHost instanceof NavHostFragment)) {
            return;
        }
        Fragment current = ((NavHostFragment) navHost).getChildFragmentManager().getPrimaryNavigationFragment();
        if (current instanceof VisicomFragment) {
            ((VisicomFragment) current).reloadOrderAfterNetworkRestored();
        }
    }

    /** Синхронизирует красную плашку «нет интернета» (после onStop / возврата из фона). */
    public void syncNetworkBanner() {
        if (networkMonitor != null) {
            if (!networkMonitor.isMonitoring()) {
                networkMonitor.startMonitoring();
            } else {
                networkMonitor.forceCheck();
            }
        }
        updateInternetBannerVisibility();
    }

    private void updateInternetBannerVisibility() {
        if (isFinishing() || isDestroyed() || binding == null) {
            return;
        }
        if (isOnlineForUser()) {
            hideNoInternetBanner();
            stopBannerRecheck();
        } else {
            showNoInternetBanner();
            startBannerRecheck();
        }
    }

    private void showNoInternetBanner() {
        View banner = getNoInternetBannerView();
        if (banner == null || banner.getVisibility() == View.VISIBLE) {
            return;
        }
        banner.setAlpha(0f);
        banner.setVisibility(View.VISIBLE);
        banner.animate().alpha(1f).setDuration(220).start();
        Logger.d(this, TAG, "No internet banner shown");
    }

    private void hideNoInternetBanner() {
        View banner = binding != null ? getNoInternetBannerView() : null;
        if (banner == null || banner.getVisibility() != View.VISIBLE) {
            return;
        }
        banner.animate().alpha(0f).setDuration(180).withEndAction(() -> {
            if (banner.getVisibility() == View.VISIBLE) {
                banner.setVisibility(View.GONE);
                banner.setAlpha(1f);
            }
        }).start();
        Logger.d(this, TAG, "No internet banner hidden");
    }

    private void startBannerRecheck() {
        stopBannerRecheck();
        bannerRecheckRunnable = () -> {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            updateInternetBannerVisibility();
            if (!isOnlineForUser() && getNoInternetBannerView().getVisibility() == View.VISIBLE) {
                networkUiHandler.postDelayed(bannerRecheckRunnable, 1500);
            }
        };
        networkUiHandler.postDelayed(bannerRecheckRunnable, 1500);
    }

    private void stopBannerRecheck() {
        if (bannerRecheckRunnable != null) {
            networkUiHandler.removeCallbacks(bannerRecheckRunnable);
            bannerRecheckRunnable = null;
        }
    }

    private void openOrderScreen() {
        // Открыть экран заказа такси
    }

    private void openDriverScreen() {
        if (!NetworkUtils.isNetworkAvailable(this)) {
            return;
        }
        String packageId = "com.taxieasyua.job";
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("market://details?id=" + packageId)));
        } catch (Exception e) {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=" + packageId)));
        }
    }
    // Вспомогательный метод для проверки разрешений
    private boolean checkLocationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        } else {
            return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                    ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }
    }

    private boolean isDatabaseInitialized() {
        try (SQLiteDatabase db = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);
             Cursor cursor = db.rawQuery(
                     "SELECT 1 FROM sqlite_master WHERE type='table' AND name=? LIMIT 1",
                     new String[]{CITY_INFO})) {
            return cursor.moveToFirst();
        } catch (Exception e) {
            Logger.e(this, TAG, "isDatabaseInitialized: " + e.getMessage());
            return false;
        }
    }

    public void setCityAppbar() {
        List<String> stringList = logCursor(MainActivity.CITY_INFO);
        if (stringList.size() < 2) {
            Logger.w(this, TAG, "setCityAppbar: cityInfo is empty");
            return;
        }
        city = stringList.get(1);
        String cityMenu;
        switch (city) {
            case "Kyiv City":
                cityMenu = getString(R.string.city_kyiv);
                break;
            case "Dnipropetrovsk Oblast":
                cityMenu = getString(R.string.city_dnipro);
                break;
            case "Odessa":
                cityMenu = getString(R.string.city_odessa);
                break;
            case "Zaporizhzhia":
                cityMenu = getString(R.string.city_zaporizhzhia);
                break;
            case "Cherkasy Oblast":
                cityMenu = getString(R.string.city_cherkassy);
                break;
            case "Lviv":
                cityMenu = getString(R.string.city_lviv);
                break;
            case "Ivano_frankivsk":
                cityMenu = getString(R.string.city_ivano_frankivsk);
                break;
            case "Vinnytsia":
                cityMenu = getString(R.string.city_vinnytsia);
                break;
            case "Poltava":
                cityMenu = getString(R.string.city_poltava);
                break;
            case "Sumy":
                cityMenu = getString(R.string.city_sumy);
                break;
            case "Kharkiv":
                cityMenu = getString(R.string.city_kharkiv);
                break;
            case "Chernihiv":
                cityMenu = getString(R.string.city_chernihiv);
                break;
            case "Rivne":
                cityMenu = getString(R.string.city_rivne);
                break;
            case "Ternopil":
                cityMenu = getString(R.string.city_ternopil);
                break;
            case "Khmelnytskyi":
                cityMenu = getString(R.string.city_khmelnytskyi);
                break;
            case "Zakarpattya":
                cityMenu = getString(R.string.city_zakarpattya);
                break;
            case "Zhytomyr":
                cityMenu = getString(R.string.city_zhytomyr);
                break;
            case "Kropyvnytskyi":
                cityMenu = getString(R.string.city_kropyvnytskyi);
                break;
            case "Mykolaiv":
                cityMenu = getString(R.string.city_mykolaiv);
                break;
            case "Chernivtsi":
                cityMenu = getString(R.string.city_chernivtsi);
                break;
            case "Lutsk":
                cityMenu = getString(R.string.city_lutsk);
                break;
            case "OdessaTest":
                cityMenu = "Test";
                break;
            default:
                cityMenu = getString(R.string.foreign_countries);
        }
        newTitle = getString(R.string.menu_city) + " " + cityMenu;
        sharedPreferencesHelperMain.saveValue("newTitle", newTitle);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        // Передаем результаты обратно вашему фрагменту для обработки
        if (visicomFragment != null) {
//            visicomFragment.onRequestPermissionsResult(requestCode, permissions, grantResults);
            visicomFragment.requestPermissions();
        }
    }
    private void showFirstStartToasts() {
        // Проверяем, показывали ли уже
        boolean hasShown = (boolean) sharedPreferencesHelperMain.getValue("hasShownFirstStartToasts", false);
        if (hasShown) {
            return; // Уже показывали, выходим
        }

        // Массив сообщений
        String[] messages = {
                getString(R.string.first_start_reading),
                getString(R.string.first_start_checking),
                getString(R.string.first_start_setting)
        };

        for (int i = 0; i < messages.length; i++) {
            final int index = i;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Toast.makeText(MainActivity.this, messages[index], Toast.LENGTH_SHORT).show();
            }, i * 1500); // Каждое сообщение через 1.5 секунды
        }

        // Сохраняем флаг
        sharedPreferencesHelperMain.saveValue("hasShownFirstStartToasts", true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        syncNetworkBanner();

        // ✅ ИСПРАВЛЕННЫЙ БЛОК - Toast показываются ТОЛЬКО ПРИ ПЕРВОМ ЗАПУСКЕ
        if (firstStart) {
            showFirstStartToasts();
        }

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            sendCurrentFcmToken();
        }
        costMap = null;


        new Handler(Looper.getMainLooper()).postDelayed(() -> new Thread(() -> {
            appUpdateManager = AppUpdateManagerFactory.create(MainActivity.this);

            appUpdateManager.getAppUpdateInfo().addOnSuccessListener(appUpdateInfo -> {
                if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                    runOnUiThread(() -> appUpdateManager.completeUpdate());
                }
            }).addOnFailureListener(e -> {
                Logger.e(MainActivity.this, TAG, "Ошибка проверки обновлений: " + e.getMessage());
            });
        }).start(), 8_000);

        // Не сбрасываем ошибку оплаты, пока есть активный заказ (иначе шторка на финише не сразу)
        if (uid == null || uid.isEmpty()) {
            sharedPreferencesHelperMain.saveValue("pay_error", "**");
        }


        baseUrl = BaseUrlHelper.fromPrefs(sharedPreferencesHelperMain);

        boolean gps_upd;
        if (ContextCompat.checkSelfPermission(getApplicationContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            gps_upd = getIntent().getBooleanExtra("gps_upd", true);
        } else {
            gps_upd = false;
        }
        sharedPreferencesHelperMain.saveValue("gps_upd", gps_upd);

        FinishSeparateFragment.notifyPaymentDeclinedIfNeeded(this);
        flushPendingLandingIfNeeded();
        ensureLandingIntroAfterUpdate();
        ensureGuestLandingOnResume();
        // После показа лендинга: авторизованный уходит на заказ (сплеш), гость остаётся.
        tryFulfillPendingLandingAction();
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (HomeFragment.progressBar != null) {
            HomeFragment.progressBar.setVisibility(View.INVISIBLE);
        }
        if (VisicomFragment.progressBar != null) {
            VisicomFragment.progressBar.setVisibility(View.INVISIBLE);
        }

    }

    @SuppressLint("SuspiciousIndentation")
    public void initDB() throws MalformedURLException, JSONException, InterruptedException {
//        this.deleteDatabase(DB_NAME);

        database = openOrCreateDatabase(DB_NAME, MODE_PRIVATE, null);

        Logger.d(this, TAG, "initDB: " + database);

        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_USER_INFO + "(id integer primary key autoincrement," +
                " verifyOrder text," +
                " phone_number text," +
                " email text," +
                " username text," +
                " bonus text," +
                " card_pay text," +
                " bonus_pay text);");

        cursorDb = database.query(TABLE_USER_INFO, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            insertUserInfo();
            if (cursorDb != null && !cursorDb.isClosed())
                cursorDb.close();
        }


        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SETTINGS_INFO + "(id integer primary key autoincrement," +
                " type_auto text," +
                " tarif text," +
                " discount text," +
                " payment_type text," +
                " addCost text);");

        cursorDb = database.query(TABLE_SETTINGS_INFO, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            List<String> settings = new ArrayList<>();
            settings.add("usually");
            settings.add(" ");
            settings.add("0");
            settings.add("nal_payment");
            settings.add("0");
            insertFirstSettings(settings);
            if (cursorDb != null && !cursorDb.isClosed())
                cursorDb.close();
        }
        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_POSITION_INFO + "(id integer primary key autoincrement," +
                " startLat double," +
                " startLan double," +
                " position text," +
                " newZoomLevel double);");
        cursorDb = database.query(TABLE_POSITION_INFO, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            insertMyPosition();
            if (cursorDb != null && !cursorDb.isClosed())
                cursorDb.close();
        }

        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ORDERS_INFO + "(id integer primary key autoincrement," +
                " from_street text," +
                " from_number text," +
                " from_lat text," +
                " from_lng text," +
                " to_street text," +
                " to_number text," +
                " to_lat text," +
                " to_lng text);");


        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_SERVICE_INFO + "(id integer primary key autoincrement," +
                " BAGGAGE text," +
                " ANIMAL text," +
                " CONDIT text," +
                " MEET text," +
                " COURIER text," +
                " CHECK_OUT text," +
                " BABY_SEAT text," +
                " DRIVER text," +
                " NO_SMOKE text," +
                " ENGLISH text," +
                " CABLE text," +
                " FUEL text," +
                " WIRES text," +
                " SMOKE text);");
        cursorDb = database.query(TABLE_SERVICE_INFO, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            insertServices();
            if (cursorDb != null && !cursorDb.isClosed())
                cursorDb.close();
        }

        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_ADD_SERVICE_INFO + "(id integer primary key autoincrement," +
                " time text," +
                " comment text," +
                " date text);");
        cursorDb = database.query(TABLE_ADD_SERVICE_INFO, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            insertAddServices();
        } else {
            resetRecordsAddServices();
        }
        if (cursorDb != null && !cursorDb.isClosed())
            cursorDb.close();

        database.execSQL("CREATE TABLE IF NOT EXISTS " + CITY_INFO + "(id integer primary key autoincrement," +
                " city text," +
                " api text," +
                " phone text," +
                " card_max_pay text," +
                " bonus_max_pay text," +
                " merchant_fondy text," +
                " fondy_key_storage text);");
        cursorDb = database.query(CITY_INFO, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            List<String> settings = new ArrayList<>();
            settings.add("Kyiv City"); //1
            settings.add(api); //2
            settings.add(Kyiv_City_phone); //3
            settings.add("5000"); //4
            settings.add("500000"); //5
            settings.add(""); //6
            settings.add(""); //7
            insertCity(settings);

            cityMaxPay();
//            merchantFondy("Kyiv City");
            if (MainActivity.navVisicomMenuItem != null) {
                String cityMenu = getString(R.string.city_kyiv);
                String menuTitle = getString(R.string.menu_city) + " " + cityMenu;
                runOnUiThread(() -> MainActivity.navVisicomMenuItem.setTitle(menuTitle));
            }


        }

        database.execSQL("CREATE TABLE IF NOT EXISTS " + ROUT_HOME + "(id integer primary key autoincrement," +
                " from_street text," +
                " from_number text," +
                " to_street text," +
                " to_number text);");
        cursorDb = database.query(ROUT_HOME, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            Logger.d(this, TAG, "initDB: ROUT_HOME");
            insertRoutHome();
        }
        if (cursorDb != null && !cursorDb.isClosed())
            cursorDb.close();

        database.execSQL("CREATE TABLE IF NOT EXISTS " + ROUT_GEO + "(id integer primary key autoincrement," +
                " startLat double," +
                " startLan double," +
                " toCost text," +
                " to_numberCost text);");
        cursorDb = database.query(ROUT_GEO, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            insertRoutGeo();
        }
        if (cursorDb != null && !cursorDb.isClosed())
            cursorDb.close();

        database.execSQL("CREATE TABLE IF NOT EXISTS " + ROUT_MARKER + "(id integer primary key autoincrement," +
                " startLat double," +
                " startLan double," +
                " to_lat double," +
                " to_lng double," +
                " start text," +
                " finish text);");
        cursorDb = database.query(ROUT_MARKER, null, null, null, null, null, null);
        if (cursorDb.getCount() == 0) {
            insertRoutMarker();
        }
        if (cursorDb != null && !cursorDb.isClosed())
            cursorDb.close();

        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_WFP_CARDS + "(id integer primary key autoincrement," +
                " masked_card text," +
                " card_type text," +
                " bank_name text," +
                " rectoken text," +
                " merchant text," +
                " rectoken_check text);");

        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_FONDY_CARDS + "(id integer primary key autoincrement," +
                " masked_card text," +
                " card_type text," +
                " bank_name text," +
                " rectoken text," +
                " merchant text," +
                " rectoken_check text);");


        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_MONO_CARDS + "(id integer primary key autoincrement," +
                " masked_card text," +
                " card_type text," +
                " bank_name text," +
                " rectoken text," +
                " merchant text," +
                " rectoken_check text);");
        database.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_LAST_PUSH + "(id integer primary key autoincrement," +
                " push_date DATETIME);");


        database.close();

    }

    private void cityMaxPay() {
        cityMaxPayAttempt(0);
    }

    private void cityMaxPayAttempt(int attempt) {
        String baseUrl = BaseUrlHelper.fromPrefsWithSlash(sharedPreferencesHelperMain);
        CityApiClient cityApiClient = new CityApiClient(baseUrl);
        Retrofit retrofit = cityApiClient.getClient();
        if (retrofit == null) {
            if (attempt < 20) {
                Logger.d(getApplication(), TAG,
                        "cityMaxPay: baseUrl not ready, retry " + (attempt + 1));
                new Handler(Looper.getMainLooper()).postDelayed(
                        () -> cityMaxPayAttempt(attempt + 1), 500);
            } else {
                Logger.e(getApplication(), TAG,
                        "cityMaxPay: give up — keys/base_urls still empty");
            }
            return;
        }
        CityService cityService = retrofit.create(CityService.class);

        Call<CityResponse> call = cityService.getMaxPayValues("Kyiv City", getString(R.string.application));

        call.enqueue(new Callback<CityResponse>() {
            @Override
            public void onResponse(@NonNull Call<CityResponse> call, @NonNull Response<CityResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    CityResponse cityResponse = response.body();
                    int cardMaxPay = cityResponse.getCardMaxPay();
                    int bonusMaxPay = cityResponse.getBonusMaxPay();
                    String black_list = cityResponse.getBlack_list();

                    ContentValues cv = new ContentValues();
                    cv.put("card_max_pay", cardMaxPay);
                    cv.put("bonus_max_pay", bonusMaxPay);
                    sharedPreferencesHelperMain.saveValue("black_list", black_list);
                    Logger.d(getApplication(), TAG, "black_list 2" + black_list);
                    SQLiteDatabase database = getApplication().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
                    database.update(MainActivity.CITY_INFO, cv, "id = ?",
                            new String[]{"1"});

                    database.close();


                    // Добавьте здесь код для обработки полученных значений
                } else {
                    Logger.d(getApplication(), TAG, "Failed. Error code: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<CityResponse> call, @NonNull Throwable t) {
                FirebaseCrashlytics.getInstance().recordException(t);
                Logger.d(getApplication(), TAG, "Failed. Error message: " + t.getMessage());
            }
        });
    }


    public void updatePushDate(Context context) {
        SQLiteDatabase database = getApplicationContext().openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        if (database != null) {
            try {
                // Получаем текущее время и дату
                @SuppressLint("SimpleDateFormat") SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String currentDateandTime = sdf.format(new Date());
                Logger.d(this, TAG, "Current date and time: " + currentDateandTime);

                // Создаем объект ContentValues для передачи данных в базу данных
                ContentValues values = new ContentValues();
                values.put("push_date", currentDateandTime);

                // Пытаемся вставить новую запись. Если запись уже существует, выполняется обновление.
                int rowsAffected = database.update(MainActivity.TABLE_LAST_PUSH, values, "ROWID=1", null);
                if (rowsAffected > 0) {
                    Logger.d(this, TAG, "Update successful");
                } else {
                    Logger.d(this, TAG, "Error updating");
                }


            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    FirebaseCrashlytics.getInstance().recordException(e);
                });
            } finally {
                database.close();
            }
        }
        assert database != null;
        database.close();
    }

    private void insertFirstSettings(List<String> settings) {
        String sql = "INSERT INTO " + TABLE_SETTINGS_INFO + " VALUES(?,?,?,?,?,?);";
        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        SQLiteStatement statement = database.compileStatement(sql);

        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindString(2, settings.get(0));
            statement.bindString(3, settings.get(1));
            statement.bindString(4, settings.get(2));
            statement.bindString(5, settings.get(3));
            statement.bindString(6, settings.get(4));
            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();
    }

    private void insertServices() {
        String sql = "INSERT INTO " + TABLE_SERVICE_INFO + " VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        SQLiteStatement statement = database.compileStatement(sql);
        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindString(2, "0");
            statement.bindString(3, "0");
            statement.bindString(4, "0");
            statement.bindString(5, "0");
            statement.bindString(6, "0");
            statement.bindString(7, "0");
            statement.bindString(8, "0");
            statement.bindString(9, "0");
            statement.bindString(10, "0");
            statement.bindString(11, "0");
            statement.bindString(12, "0");
            statement.bindString(13, "0");
            statement.bindString(14, "0");
            statement.bindString(15, "0");

            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();
    }

    private void insertAddServices() {
        String sql = "INSERT INTO " + TABLE_ADD_SERVICE_INFO + " VALUES(?,?,?,?);";
        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        SQLiteStatement statement = database.compileStatement(sql);
        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindString(2, "no_time");
            statement.bindString(3, "no_comment");
            statement.bindString(4, "no_date");

            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();
    }

    private void insertUserInfo() {

        String sql = "INSERT INTO " + TABLE_USER_INFO + " VALUES(?,?,?,?,?,?,?,?);";
        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        SQLiteStatement statement = database.compileStatement(sql);
        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindString(2, "0");
            statement.bindString(3, "+38");
            statement.bindString(4, "email");
            statement.bindString(5, "username");
            statement.bindString(6, "0");
            statement.bindString(7, "1");
            statement.bindString(8, "1");

            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();
    }

    public void resetRecordsAddServices() {
        ContentValues cv = new ContentValues();

        cv.put("time", "no_time");
        cv.put("comment", "no_comment");
        cv.put("date", "no_date");

        // обновляем по id
        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        database.update(TABLE_ADD_SERVICE_INFO, cv, "id = ?",
                new String[]{"1"});
        database.close();
    }

    private void insertCity(List<String> settings) {
        String sql = "INSERT INTO " + CITY_INFO + " VALUES(?,?,?,?,?,?,?,?);";
        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        SQLiteStatement statement = database.compileStatement(sql);
        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindString(2, settings.get(0));
            statement.bindString(3, settings.get(1));
            statement.bindString(4, settings.get(2));
            statement.bindString(5, settings.get(3));
            statement.bindString(6, settings.get(4));
            statement.bindString(7, settings.get(5));
            statement.bindString(8, settings.get(6));

            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();

    }

    private void insertMyPosition() {
        String sql = "INSERT INTO " + MainActivity.TABLE_POSITION_INFO + " VALUES(?,?,?,?,?);";

        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);

        SQLiteStatement statement = database.compileStatement(sql);
        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindDouble(2, 0);
            statement.bindDouble(3, 0);
            statement.bindString(4, "вул.Хрещатик, буд.22, місто Київ");
            statement.bindDouble(5, 19.0);

            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();
    }

    @SuppressLint("Range")

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main, menu);
        applyPopupMenuTextColors(menu);
        return true;
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        applyPopupMenuTextColors(menu);
        return super.onPrepareOptionsMenu(menu);
    }

    private void applyPopupMenuTextColors(Menu menu) {
        int color = ContextCompat.getColor(this, R.color.popup_menu_text);
        for (int i = 0; i < menu.size(); i++) {
            MenuItem item = menu.getItem(i);
            CharSequence title = item.getTitle();
            if (title == null) {
                continue;
            }
            SpannableString styled = new SpannableString(title);
            styled.setSpan(new ForegroundColorSpan(color), 0, styled.length(), 0);
            item.setTitle(styled);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        return NavigationUI.navigateUp(navController, mAppBarConfiguration)
                || super.onSupportNavigateUp();
    }

    public ActivityResultLauncher<Intent> getExactAlarmLauncher() {
        return exactAlarmLauncher;
    }

    public ActivityResultLauncher<Intent> getBatteryOptimizationLauncher() {
        return batteryOptimizationLauncher;
    }

    @SuppressLint("IntentReset")
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.support_crisp) {
            openCrispChat();
            return true;
        }

        if (isGuestSession() && isProtectedToolbarItem(item.getItemId())) {
            LandingAction landingAction = mapToolbarItemToLandingAction(item.getItemId());
            if (landingAction == LandingAction.DRIVER) {
                openDriverScreen();
                return true;
            }
            requestAuthForLandingAction(landingAction);
            return true;
        }

        if (item.getItemId() == R.id.action_exit) {
            FirebaseAnalytics firebaseAnalytics = FirebaseAnalytics.getInstance(getContext());
            firebaseAnalytics.setAnalyticsCollectionEnabled(false);
            MyApplication.sharedPreferencesHelperMain.removeValue("userEmail");
            MyApplication.sharedPreferencesHelperMain.removeValue("last_fcm_token");
            deleteOldLogFile();
//            System.gc();

            finishAffinity(); // Закрывает все активити
            System.exit(0);
        }


        if (item.getItemId() == R.id.clearApp) {
            new UklonAlertDialog(this)
                    .setIcon(R.drawable.baseline_cleaning_services_24)
                    .setTitle(R.string.clearAppTitle)
                    .setMessage(R.string.clearAppMess)
                    .setPositiveButton(R.string.ok_button, dialog -> clearApplication(this))
                    .setNegativeButton(R.string.cancel_button, dialog -> dialog.dismiss())
                    .show();
            return true;
        }

        if (item.getItemId() == R.id.gps) {
            eventGps();
        }
        if (item.getItemId() == R.id.inclusiveTransport) {
            showInclusiveTransportDialog();
        }
        if (item.getItemId() == R.id.settings) {

            navController.navigate(R.id.nav_settings, null, new NavOptions.Builder()
                    .build());

        }
        if (item.getItemId() == R.id.weather) {

            navController.navigate(R.id.nav_weather, null, new NavOptions.Builder()
                    .build());

        }
        if (item.getItemId() == R.id.send_email_admin) {
            bugReportHelper.showBugReportManager();
            return true;
        }
//        if (item.getItemId() == R.id.send_email_admin) {
//            // Инфлейтим кастомный layout
//            View dialogView = getLayoutInflater().inflate(R.layout.dialog_send_report, null);
//
//            // Находим все элементы
//            TextInputEditText etMessage = dialogView.findViewById(R.id.discinp);
////            TextView tvLogInfo = dialogView.findViewById(R.id.dialogMessage);
//            ProgressBar progressBar = dialogView.findViewById(R.id.progressBar);
//            TextView tvCharCounter = dialogView.findViewById(R.id.charCounter);
//            AppCompatButton negativeButton = dialogView.findViewById(R.id.negativeButton);
//            AppCompatButton positiveButton = dialogView.findViewById(R.id.positiveButton);
//
//
//
//            // Устанавливаем начальное значение счетчика
//            tvCharCounter.setText(String.format(getString(R.string.char_counter), 0));
//
//            // Счетчик символов
//            etMessage.addTextChangedListener(new TextWatcher() {
//                @Override
//                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
//
//                @Override
//                public void onTextChanged(CharSequence s, int start, int before, int count) {
//                    int length = s.length();
//                    tvCharCounter.setText(String.format(getString(R.string.char_counter), length));
//                    progressBar.setProgress(Math.min(length, 500));
//
//                    if (length > 500) {
//                        tvCharCounter.setTextColor(ContextCompat.getColor(MainActivity.this, R.color.error_red));
//                        progressBar.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(MainActivity.this, R.color.error_red)));
//                    } else if (length > 450) {
//                        tvCharCounter.setTextColor(ContextCompat.getColor(MainActivity.this, R.color.warning_orange));
//                        progressBar.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(MainActivity.this, R.color.warning_orange)));
//                    } else {
//                        tvCharCounter.setTextColor(ContextCompat.getColor(MainActivity.this, R.color.gray_500));
//                        progressBar.setProgressTintList(ColorStateList.valueOf(ContextCompat.getColor(MainActivity.this, R.color.colorPrimaryDark)));
//                    }
//                }
//
//                @Override
//                public void afterTextChanged(Editable s) {}
//            });
//
//            // Создаем диалог
//            AlertDialog.Builder builder =
//                    new AlertDialog.Builder(this, R.style.CustomAlertDialogTheme);
//            builder.setView(dialogView);
//
//            AlertDialog dialog = builder.create();
//            dialog.setCancelable(true);
//
//            // Обработка кнопок
//            positiveButton.setOnClickListener(v -> {
//                String message = etMessage.getText().toString().trim();
//
//                if (message.length() > 500) {
//                    Toast.makeText(this, getString(R.string.error_message_too_long), Toast.LENGTH_SHORT).show();
//                    return;
//                }
//
//                if (message.isEmpty()) {
//                    Toast.makeText(this, getString(R.string.error_message_empty), Toast.LENGTH_SHORT).show();
//                    return;
//                }
//
//                String logFilePath = getExternalFilesDir(null) + "/app_log.txt";
//                TelegramUtils.sendErrorToTelegram(generateEmailBody(message), logFilePath);
//
//                Toast.makeText(this, getString(R.string.report_sent), Toast.LENGTH_SHORT).show();
//                dialog.dismiss();
//            });
//
//            negativeButton.setOnClickListener(v -> dialog.dismiss());
//
//            dialog.show();
//        }
        if (item.getItemId() == R.id.send_email) {
            String subject = getString(R.string.android);
            String body = getString(R.string.good_day);

            String[] CC = {""};
            Intent emailIntent = new Intent(Intent.ACTION_SEND);

            emailIntent.setData(Uri.parse("mailto:"));
            emailIntent.setType("text/plain");
            emailIntent.putExtra(Intent.EXTRA_CC, CC);
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
            emailIntent.putExtra(Intent.EXTRA_TEXT, body);

            try {
                startActivity(Intent.createChooser(emailIntent, getString(R.string.share)));
            } catch (android.content.ActivityNotFoundException e) {
                FirebaseCrashlytics.getInstance().recordException(e);
            }

        }
        if (item.getItemId() == R.id.update) {
            Logger.d(this, TAG, "onOptionsItemSelected: " + getString(R.string.version));

            // Показываем индикатор загрузки
            Toast.makeText(this, getString(R.string.checking_updates), Toast.LENGTH_SHORT).show();

            // Запускаем проверку в фоновом потоке
            new Thread(() -> {
                try {
                    // Проверяем и инициализируем appUpdateManager если нужно
                    if (appUpdateManager == null) {
                        appUpdateManager = AppUpdateManagerFactory.create(MainActivity.this);
                    }

                    // Получаем информацию об обновлениях синхронно с таймаутом
                    Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();
                    AppUpdateInfo appUpdateInfo = Tasks.await(appUpdateInfoTask, 5, TimeUnit.SECONDS);

                    // Возвращаемся на главный поток для обновления UI
                    runOnUiThread(() -> {
                        if (appUpdateInfo.updateAvailability() != UpdateAvailability.UPDATE_AVAILABLE) {
                            String message = getString(R.string.update_ok);
                            MyBottomSheetMessageFragment bottomSheetDialogFragment =
                                    new MyBottomSheetMessageFragment(message);
                            bottomSheetDialogFragment.show(getSupportFragmentManager(),
                                    bottomSheetDialogFragment.getTag());
                        } else {
                            if (NetworkUtils.isNetworkAvailable(MainActivity.this)) {
                                int status = appUpdateInfo.installStatus();
                                if (status != InstallStatus.DOWNLOADING &&
                                        status != InstallStatus.INSTALLING) {

                                    // AppUpdater создаем в том же фоновом потоке
                                    new Thread(() -> {
                                        AppUpdater updater = new AppUpdater(
                                                MainActivity.this,
                                                getExactAlarmLauncher(),
                                                getBatteryOptimizationLauncher()
                                        );
                                        runOnUiThread(() -> {
                                            appUpdater = updater;
                                            appUpdater.startUpdate();
                                        });
                                    }).start();

                                } else {
                                    Logger.d(getContext(), TAG,
                                            "Update already in progress. Skipping restart.");
                                    Toast.makeText(MainActivity.this,
                                            getString(R.string.update_in_progress), Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(MainActivity.this,
                                        getString(R.string.no_internet), Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

                } catch (Exception e) {
                    Logger.e(MainActivity.this, TAG, "Ошибка проверки обновлений: " + e.getMessage());
                    FirebaseCrashlytics.getInstance().recordException(e);
                    runOnUiThread(() ->
                            Toast.makeText(MainActivity.this,
                                    getString(R.string.update_check_failed), Toast.LENGTH_SHORT).show()
                    );
                }
            }).start();

            return true;
        }
        if (item.getItemId() == R.id.nav_driver) {
            if (NetworkUtils.isNetworkAvailable(this)) {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=com.taxieasyua.job"));
                startActivity(browserIntent);
            }
        }


        if (item.getItemId() == R.id.send_like) {
            // Перевіряємо, чи вже оцінював
            if (appReviewManager.hasUserReviewed()) {
                // Вже оцінював - показуємо повідомлення або одразу відкриваємо сторінку
                Toast.makeText(this, R.string.thanks_for_review, Toast.LENGTH_SHORT).show();

                // Або одразу відкриваємо сторінку в Google Play
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName())));
                } catch (Exception e) {
                    // Ігноруємо помилку
                }
            } else {
                // Запитуємо оцінку
                appReviewManager.requestReview(this, new AppReviewManager.ReviewCallback() {
                    @Override
                    public void onReviewCompleted() {
                        Logger.d(getContext(), TAG, "Review dialog completed");
                        // Можна показати подяку
                        runOnUiThread(() ->
                                Toast.makeText(MainActivity.this,  R.string.thanks_for_review, Toast.LENGTH_SHORT).show()
                        );
                    }

                    @Override
                    public void onReviewFailed(Exception e) {
                        Logger.e(getContext(), TAG, "Review failed: " + e.getMessage());
                        runOnUiThread(() ->
                                Toast.makeText(MainActivity.this, R.string.no_open_review, Toast.LENGTH_SHORT).show()
                        );
                    }

                    @Override
                    public void onReviewNotAvailable(String reason) {
                        Logger.d(getContext(),TAG, "Review not available: " + reason);
                        runOnUiThread(() ->
                                Toast.makeText(MainActivity.this, R.string.open_review_later, Toast.LENGTH_SHORT).show()
                        );
                    }
                });
            }
            return true;
        }
        if (item.getItemId() == R.id.uninstal_app) {
            AppDataUtils.delApp(this);

        }
        return false;
    }

    private void openCrispChat() {
        try {
            // Устанавливаем данные пользователя ДО открытия чата
            List<String> userList = logCursor(MainActivity.TABLE_USER_INFO);

            // Проверяем, что список не null и содержит нужные элементы
            if (userList != null && userList.size() >= 5) {
                String userEmail = userList.get(3);
                String userName = userList.get(4);

                if (userEmail != null && !"email".equals(userEmail) && !"no_email".equals(userEmail) && !userEmail.isEmpty()) {
                    Crisp.setUserEmail(userEmail);
                }
                if (userName != null && !"username".equals(userName) && !userName.isEmpty()) {
                    Crisp.setUserNickname(userName);
                }
            }

            // Устанавливаем телефон, если есть
            if (userList != null && userList.size() >= 3) {
                String phone = userList.get(2);
                if (phone != null && !"+38".equals(phone) && !phone.isEmpty() && !"null".equals(phone)) {
                    Crisp.setUserPhone(phone);
                }
            }

            // Устанавливаем сессионные данные (город, версия)
            List<String> cityList = logCursor(MainActivity.CITY_INFO);
            if (cityList != null && cityList.size() >= 2) {
                String city = cityList.get(1);
                if (city != null && !city.isEmpty()) {
                    Crisp.setSessionString("city", city);
                }
                String appVersion = getString(R.string.version);
                if (appVersion != null) {
                    Crisp.setSessionString("app_version", appVersion);
                }
            }

            // Устанавливаем дополнительные данные о сессии
            setCrispUserData();

            // Открываем Crisp чат через Intent
            Intent crispIntent = new Intent(this, ChatActivity.class);
            startActivity(crispIntent);

        } catch (Exception e) {
            Logger.e(this, TAG, "Error opening Crisp chat: " + e.getMessage());
            FirebaseCrashlytics.getInstance().recordException(e);

            // Показываем Toast об ошибке
            String errorMessage = getString(R.string.crisp_error);
            if (errorMessage != null && !errorMessage.isEmpty()) {
                Toast.makeText(this, errorMessage, Toast.LENGTH_SHORT).show();
            }

            // Fallback: открыть email (адрес из Firestore keys/mail)
            try {
                String support = supportEmail;
                if (support == null || support.trim().isEmpty()) {
                    Logger.e(this, TAG, "supportEmail empty — skip mailto fallback");
                    return;
                }
                Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
                emailIntent.setData(Uri.parse("mailto:" + support.trim()));
                emailIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.support_subject));
                startActivity(Intent.createChooser(emailIntent, getString(R.string.support)));
            } catch (Exception emailError) {
                Logger.e(this, TAG, "Error opening email fallback: " + emailError.getMessage());
            }
        }
    }

    private void setCrispUserData() {
        try {
            // Пытаемся получить email из Firebase
            FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
            if (firebaseUser != null && firebaseUser.getEmail() != null) {
                String email = firebaseUser.getEmail();
                if (!email.isEmpty()) {
                    Crisp.setUserEmail(email);
                }
            }

            // Добавление метаданных о сессии
            Crisp.setSessionString("platform", "Android");

            String appVersion = getString(R.string.version);
            if (appVersion != null && !appVersion.isEmpty()) {
                Crisp.setSessionString("app_version", appVersion);
            }

            // Кастомные данные об устройстве
            String deviceModel = Build.MODEL;
            if (deviceModel != null && !deviceModel.isEmpty()) {
                Crisp.setSessionString("device_model", deviceModel);
            }

            String androidVersion = Build.VERSION.RELEASE;
            if (androidVersion != null && !androidVersion.isEmpty()) {
                Crisp.setSessionString("android_version", androidVersion);
            }

            Logger.d(this, TAG, "Crisp user data set successfully");

        } catch (Exception e) {
            Logger.e(this, TAG, "Error setting Crisp user data: " + e.getMessage());
        }
    }
    public String generateEmailBody(String errorMessage) {

        List<String> stringList = logCursor(MainActivity.CITY_INFO);
        List<String> userList = logCursor(MainActivity.TABLE_USER_INFO);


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
    @Override
    protected void onDestroy() {
        super.onDestroy();
        stopBannerRecheck();
        if (networkRestoredRunnable != null) {
            networkUiHandler.removeCallbacks(networkRestoredRunnable);
        }
        hideNoInternetBanner();
        if (networkMonitor != null) {
            networkMonitor.stopMonitoring();
        }
        // Отмена регистрации слушателя при уничтожении активности
        if (appUpdater != null) {
            appUpdater.unregisterListener();
        }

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

//    @SuppressLint("IntentReset")
//    private void sendEmailAdminFS() {
//        List<String> stringList = logCursor(MainActivity.CITY_INFO);
//        String city = stringList.get(1);
//
//        List<String> userList = logCursor(MainActivity.TABLE_USER_INFO);
//
//        String subject = getString(R.string.SA_subject) + generateRandomString(10);
//
//        String body = getString(R.string.SA_message_start) + "\n\n\n" +
//                getString(R.string.SA_info_pas) + "\n" +
//                getString(R.string.SA_info_city) + " " + city + "\n" +
//                getString(R.string.SA_pas_text) + " " + getString(R.string.version) + "\n" +
//                getString(R.string.SA_user_text) + " " + userList.get(4) + "\n" +
//                getString(R.string.SA_email) + " " + userList.get(3) + "\n" +
//                getString(R.string.SA_phone_text) + " " + userList.get(2) + "\n\n";
//
//        String[] CC = {"cartaxi4@gmail.com"};
//        String[] TO = {supportEmail};
//
//        File logFile = new File(getExternalFilesDir(null), "app_log.txt");
//
//        if (!logFile.exists()) {
//            Logger.e(this, "MainActivity", "Log file does not exist");
//            return;
//        }
//
//        // Firebase Storage reference
//        StorageReference storageRef = FirebaseStorage.getInstance().getReference();
//        StorageReference logRef = storageRef.child("logs/" + logFile.getName());
//
//        Uri fileUri = Uri.fromFile(logFile);
//        logRef.putFile(fileUri)
//                .addOnSuccessListener(taskSnapshot -> logRef.getDownloadUrl()
//                        .addOnSuccessListener(uri -> {
//                            // Добавляем ссылку на лог в тело письма
//                            String bodyWithLink = body + "\nDownload log: " + uri.toString();
//
//                            Intent emailIntent = new Intent(Intent.ACTION_SEND);
//                            emailIntent.setType("message/rfc822");
//                            emailIntent.putExtra(Intent.EXTRA_EMAIL, TO);
//                            emailIntent.putExtra(Intent.EXTRA_CC, CC);
//                            emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
//                            emailIntent.putExtra(Intent.EXTRA_TEXT, bodyWithLink);
//
//                            try {
//                                startActivity(Intent.createChooser(emailIntent, subject));
//                            } catch (android.content.ActivityNotFoundException e) {
//                                FirebaseCrashlytics.getInstance().recordException(e);
//                            }
//                        }))
//                .addOnFailureListener(e -> {
//                    Logger.e(this, "MainActivity", "Failed to upload log" + e);
//                    FirebaseCrashlytics.getInstance().recordException(e);
//                });
//    }

//    @SuppressLint("IntentReset")
//    private void sendEmailAdmin() {
//        List<String> stringList = logCursor(MainActivity.CITY_INFO);
//        String city = stringList.get(1);
//
//        List<String> userList = logCursor(MainActivity.TABLE_USER_INFO);
//
//        String subject = getString(R.string.SA_subject) + generateRandomString(10);
//
//        String body = getString(R.string.SA_message_start) + "\n\n" +
//                getString(R.string.SA_info_pas) + "\n" +
//                getString(R.string.SA_info_city) + " " + city + "\n" +
//                getString(R.string.SA_pas_text) + " " + getString(R.string.version) + "\n" +
//                getString(R.string.SA_user_text) + " " + userList.get(4) + "\n" +
//                getString(R.string.SA_email) + " " + userList.get(3) + "\n" +
//                getString(R.string.SA_phone_text) + " " + userList.get(2) + "\n\n";
//
//        File logFile = new File(getExternalFilesDir(null), "app_log.txt");
//
//        if (!logFile.exists()) {
//            Logger.e(this, "MainActivity", "Log file does not exist");
//            return;
//        }
//
//        // Создаем Retrofit
//        Retrofit retrofit = new Retrofit.Builder()
//                .addConverterFactory(ScalarsConverterFactory.create()) // для получения plain text
//                .build();
//
//        UploadService service = retrofit.create(UploadService.class);
//
//        RequestBody requestFile = RequestBody.create(logFile, MediaType.parse("text/plain"));
//        MultipartBody.Part bodyPart = MultipartBody.Part.createFormData("file", logFile.getName(), requestFile);
//
//        Call<String> call = service.uploadLog(bodyPart);
//
//        // Асинхронный вызов
//        call.enqueue(new retrofit2.Callback<>() {
//            @Override
//            public void onResponse(@NonNull Call<String> call, @NonNull retrofit2.Response<String> response) {
//                if (response.isSuccessful() && response.body() != null) {
//                    String fileUrl = response.body().trim();
//                    String bodyWithLink = body + "\nDownload log: " + fileUrl;
//
//                    String[] CC = {"cartaxi4@gmail.com"};
//                    String[] TO = {supportEmail};
//
//                    Intent emailIntent = new Intent(Intent.ACTION_SEND);
//                    emailIntent.setType("message/rfc822");
//                    emailIntent.putExtra(Intent.EXTRA_EMAIL, TO);
//                    emailIntent.putExtra(Intent.EXTRA_CC, CC);
//                    emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
//                    emailIntent.putExtra(Intent.EXTRA_TEXT, bodyWithLink);
//
//                    try {
//                        startActivity(Intent.createChooser(emailIntent, subject));
//                    } catch (android.content.ActivityNotFoundException e) {
//                        FirebaseCrashlytics.getInstance().recordException(e);
//                    }
//                } else {
//                    Logger.e(getApplicationContext(), TAG, "Upload failed: " + response.code());
//                }
//            }
//
//            @Override
//            public void onFailure(@NonNull Call<String> call, @NonNull Throwable t) {
//                Logger.e(getApplicationContext(), "MainActivity", "Upload exception" + t);
//            }
//        });
//    }

//    @SuppressLint("IntentReset")
//    private void sendEmailAdmin() {
//        // Получаем город напрямую из базы
//        List<String> stringList = logCursor(MainActivity.CITY_INFO);
//        String city = stringList.get(1);
//
//        // Получаем данные пользователя
//        List<String> userList = logCursor(MainActivity.TABLE_USER_INFO);
//
//        // Тема письма с случайной частью
//        String subject = getString(R.string.SA_subject) + generateRandomString(10);
//
//        // Тело письма
//        String body = getString(R.string.SA_message_start) + "\n\n" +
//                getString(R.string.SA_info_pas) + "\n" +
//                getString(R.string.SA_info_city) + " " + city + "\n" +
//                getString(R.string.SA_pas_text) + " " + getString(R.string.version) + "\n" +
//                getString(R.string.SA_user_text) + " " + userList.get(4) + "\n" +
//                getString(R.string.SA_email) + " " + userList.get(3) + "\n" +
//                getString(R.string.SA_phone_text) + " " + userList.get(2) + "\n\n";
//
//        // Файл логов
//        File logFile = new File(getExternalFilesDir(null), "app_log.txt");
//
//        if (!logFile.exists()) {
//            Logger.e(this, "MainActivity", "Log file does not exist");
//            return;
//        }
//
//        // Настройка Retrofit
//        Retrofit retrofit = new Retrofit.Builder()
//                .addConverterFactory(GsonConverterFactory.create())
//                .build();
//
//        UploadService service = retrofit.create(UploadService.class);
//
//        // Подготовка файла для отправки
//        RequestBody requestFile = RequestBody.create(logFile, MediaType.parse("text/plain"));
//        MultipartBody.Part bodyPart = MultipartBody.Part.createFormData("file", logFile.getName(), requestFile);
//
//        Call<UploadResponse> call = service.uploadLog(bodyPart);
//
//        // Асинхронный вызов
//        call.enqueue(new retrofit2.Callback<>() {
//            @Override
//            public void onResponse(@NonNull Call<UploadResponse> call, @NonNull retrofit2.Response<UploadResponse> response) {
//                if (response.isSuccessful() && response.body() != null) {
//                    String fileUrl = response.body().getUrl();
//
//                    // Добавляем ссылку на лог в тело письма
//                    String bodyWithLink = body + "\nDownload log: " + fileUrl;
//
//                    String[] CC = {"cartaxi4@gmail.com"};
//                    String[] TO = {supportEmail};
//
//                    // Создаём Intent для отправки Email
//                    Intent emailIntent = new Intent(Intent.ACTION_SEND);
//                    emailIntent.setType("message/rfc822");
//                    emailIntent.putExtra(Intent.EXTRA_EMAIL, TO);
//                    emailIntent.putExtra(Intent.EXTRA_CC, CC);
//                    emailIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
//                    emailIntent.putExtra(Intent.EXTRA_TEXT, bodyWithLink);
//
//                    try {
//                        startActivity(Intent.createChooser(emailIntent, subject));
//                    } catch (android.content.ActivityNotFoundException e) {
//                        FirebaseCrashlytics.getInstance().recordException(e);
//                    }
//
//                } else {
//                    Logger.e(getApplicationContext(), "MainActivity", "Upload failed: " + response.code());
//                }
//            }
//
//            @Override
//            public void onFailure(@NonNull Call<UploadResponse> call, @NonNull Throwable t) {
//                Logger.e(getApplicationContext(), "MainActivity", "Upload exception: " + t);
//            }
//        });
//    }


    private void deleteOldLogFile() {
        File logFile = new File(getExternalFilesDir(null), "app_log.txt");
        if (logFile.exists()) {
            logFile.delete();
        }
    }

    public void eventGps() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        boolean gps_enabled = false;
        boolean network_enabled = false;

        try {
            gps_enabled = lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
        } catch (Exception ignored) {
        }

        try {
            network_enabled = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER);
        } catch (Exception ignored) {
        }

        Logger.d(this, TAG, "onOptionsItemSelected gps_enabled: " + gps_enabled);
        Logger.d(this, TAG, "onOptionsItemSelected network_enabled: " + network_enabled);
        if (!gps_enabled) {
            MyBottomSheetGPSFragment bottomSheetDialogFragment = new MyBottomSheetGPSFragment("");
            bottomSheetDialogFragment.show(getSupportFragmentManager(), bottomSheetDialogFragment.getTag());
        } else {
            Toast.makeText(this, getString(R.string.gps_ok), Toast.LENGTH_SHORT).show();
        }
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            checkPermission(Manifest.permission.ACCESS_FINE_LOCATION, PackageManager.PERMISSION_GRANTED);
            checkPermission(Manifest.permission.ACCESS_COARSE_LOCATION, PackageManager.PERMISSION_GRANTED);

        }
    }

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 123;

    public void checkPermission(String permission, int requestCode) {
        // Checking if permission is not granted
        Logger.d(this, TAG, "checkPermission: " + permission);
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_DENIED) {
            ActivityCompat.requestPermissions(this, new String[]{permission}, LOCATION_PERMISSION_REQUEST_CODE);
        }
    }

    private void updateRecordsUser(String field, String result) {
        ContentValues cv = new ContentValues();

        cv.put(field, result);

        // обновляем по id
        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        database.update(MainActivity.TABLE_USER_INFO, cv, "id = ?",
                new String[]{"1"});
        database.close();


    }


    @Override
    protected void onStart() {
        super.onStart();
        syncNetworkBanner();
    }

    @Override
    protected void onStop() {
        WorkManager.getInstance(this).cancelAllWork(); // Отмена всех задач WorkManager
        Logger.d(this, TAG, "Все задачи WorkManager отменены в onStop");
        super.onStop();

        if (networkMonitor != null) {
            networkMonitor.stopMonitoring();
        }
    }

    @SuppressLint("Range")
    public List<String> logCursor(String table) {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        @SuppressLint("Recycle") Cursor c = db.query(table, null, null, null, null, null, null);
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
        db.close();
        return list;
    }


    private void insertPushDateWorkerTask() {
        OneTimeWorkRequest insertPushDateRequest = new OneTimeWorkRequest.Builder(InsertPushDateWorker.class)
                .setConstraints(constraints)
                .build();

        // Запуск задачи через WorkManager
        WorkManager.getInstance(this).enqueue(insertPushDateRequest);

        // Отслеживание завершения задачи
        WorkManager.getInstance(this).getWorkInfoByIdLiveData(insertPushDateRequest.getId())
                .observe(this, workInfo -> {
                    if (workInfo != null && workInfo.getState().isFinished()) {
                        Logger.d(this, TAG, "Задача insertPushDate завершена, состояние: " + workInfo.getState());
                    }
                });
    }


    public void newUser() {

        insertPushDateWorkerTask();

        String userEmail = resolveSessionEmail();
        Logger.d(this, TAG, "newUser: " + userEmail);

        if (!GuestSessionHelper.isGuestEmail(userEmail)) {
            try {
                String dbEmail = logCursor(TABLE_USER_INFO).get(3);
                if (GuestSessionHelper.isGuestEmail(dbEmail)) {
                    updateRecordsUser("email", userEmail);
                }
            } catch (Exception e) {
                Logger.e(this, TAG, "newUser sync email: " + e.getMessage());
            }
        }

        if (isGuestSession()) {
            firstStart = true;
            if (VisicomFragment.progressBar != null) {
                VisicomFragment.progressBar.setVisibility(View.INVISIBLE);
            }
            Toast.makeText(MainActivity.this, R.string.checking, Toast.LENGTH_SHORT).show();

            // Одно напоминание "не вошёл" на завтра 07:00 (Europe/Kyiv) — планируется на сервере
            TokenUtils.scheduleLoginReminderIfNeeded(getApplicationContext());

            applyLandingEntryRestrictions();
            showLandingPage();
        } else {
            // Авторизованный: без лендинга — сразу заказ (как до гостевой статики).
            openSignedInHome();

            findUserFromServer(userEmail, findUser -> {
                // Use the boolean result here
                Log.d(TAG, "User exists: " + findUser);
                Logger.d(MainActivity.this, TAG, "CityCheckActivity: " + sharedPreferencesHelperMain.getValue("CityCheckActivity", "**"));

                if (!findUser) {
                    firstStart = true;

                    if (VisicomFragment.progressBar != null) {
                        VisicomFragment.progressBar.setVisibility(View.INVISIBLE);
                    }
                    Toast.makeText(MainActivity.this, R.string.checking, Toast.LENGTH_SHORT).show();
                    startFireBase();
                } else {
                    // Инициализация и подключение к Pusher
//                    pusherManager = new PusherManager(
//                            getString(R.string.application),
//                            userEmail,
//                            MainActivity.this,
//                            viewModel
//                    );
//                    pusherManager.connect();
//                    pusherManager.subscribeToChannel();
                    crispChat();
                    requestNotificationPermissionOnce();
                    releaseCentrifugoManager();
                    centrifugoManager = new CentrifugoManager(
                            getString(R.string.application),
                            userEmail,
                            MainActivity.this,
                            viewModel
                    );

                    centrifugoManager.connect();
// subscribeToChannel() не обязателен, но можно вызвать для надежности
                    centrifugoManager.subscribeToChannel();

                    new VerifyUserTask(this).execute();
                    firstStart = false;

                    OneTimeWorkRequest versionFromMarketRequest = new OneTimeWorkRequest.Builder(VersionFromMarketWorker.class)
                            .setConstraints(constraints)
                            .build();

                    OneTimeWorkRequest userPhoneFromFbRequest = new OneTimeWorkRequest.Builder(UserPhoneFromFbWorker.class)
                            .setConstraints(constraints)
                            .build();

                    OneTimeWorkRequest updatePushDateRequest = new OneTimeWorkRequest.Builder(UpdatePushDateWorker.class)
                            .setConstraints(constraints)
                            .build();

                    OneTimeWorkRequest getCardTokenWfpRequest = new OneTimeWorkRequest.Builder(GetCardTokenWfpWorker.class)
                            .setConstraints(constraints)
                            .setInputData(new Data.Builder()
                                    .putString("city", city)
                                    .build())
                            .build();


                    OneTimeWorkRequest immediatePushCheck =
                            new OneTimeWorkRequest.Builder(CheckPushPermissionWorker.class)
                                    .build();

                    // Запуск задач через WorkManager
                    WorkManager.getInstance(this)
                            .beginWith(versionFromMarketRequest)
                            .then(userPhoneFromFbRequest)
                            .then(updatePushDateRequest)
                            .then(getCardTokenWfpRequest)
                            .then(immediatePushCheck)
                            .enqueue();


                    UserPermissions.getPermissions(userEmail, getApplicationContext());

                }
            });
        }



    }

    public void findUserFromServer(String userEmail, CallbackUser<Boolean> resultCallback) {
        new VerifyUserTask(this).checkUserBlacklist();
        ApiUserService apiService = RetrofitClient.getRetrofitInstance().create(ApiUserService.class);

        Call<UserFindResponse> call = apiService.findUser(userEmail);

        call.enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<UserFindResponse> call, @NonNull Response<UserFindResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    UserFindResponse serverResponse = response.body();
                    if (serverResponse.getCheckUser() != null) {
                        // Возвращаем значение checkUser через callback
                        resultCallback.onResult(serverResponse.getCheckUser());
                        Log.d(TAG, "Успех: Пользователь найден = " + serverResponse.getCheckUser());
                    } else {
                        // Обработка пустого или некорректного ответа
                        resultCallback.onResult(false);
                        Log.d(TAG, "Ошибка: Некорректный ответ от сервера");
                    }
                } else {
                    // Обработка HTTP-ошибки
                    resultCallback.onResult(false);
                    Log.d(TAG, "Запрос не удался, код: " + response.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<UserFindResponse> call, @NonNull Throwable t) {
                FirebaseCrashlytics.getInstance().recordException(t);
                Log.d(TAG, "Ошибка сети, вход не запускаем: " + t.getMessage());
            }
        });
    }


    public void getCardTokenWfp(String city) {
        WfpUtils.getCardTokenWfp(city, getApplicationContext());
    }

    private boolean canLaunchSignIn() {
        return SignInLaunchGuard.canLaunch(
                getLifecycle().getCurrentState(), isFinishing(), isDestroyed());
    }

    private void startFireBase() {
        if (!canLaunchSignIn()) {
            Logger.w(this, TAG, "Sign-in skipped: activity is not started");
            return;
        }
        runOnUiThread(() -> {
            if (!canLaunchSignIn()) {
                Logger.w(this, TAG, "Sign-in skipped: activity is not started");
                return;
            }
            try {
                Toast.makeText(this, R.string.account_verify, Toast.LENGTH_SHORT).show();

                List<AuthUI.IdpConfig> providers = Collections.singletonList(
                        new AuthUI.IdpConfig.GoogleBuilder().build());

                Intent signInIntent = AuthUI.getInstance()
                        .createSignInIntentBuilder()
                        .setAvailableProviders(providers)
                        .setAlwaysShowSignInMethodScreen(true) // Всегда показывать выбор
                        .build();

                signInLauncher.launch(signInIntent);

            } catch (Exception e) {
                Logger.e(getApplicationContext(), TAG, "Exception during sign-in launch " + e);
                FirebaseCrashlytics.getInstance().recordException(e);

                // При ошибке показываем диалог повторно
                showVerificationErrorDialog(e.getMessage());
            }
        });
    }




    private final ActivityResultLauncher<Intent> signInLauncher = registerForActivityResult(
            new FirebaseAuthUIActivityResultContract(),
            result -> {
                onSignInResult(result, getSupportFragmentManager());
            }
    );

    private void onSignInResult(FirebaseAuthUIAuthenticationResult result, FragmentManager fm) {
        Logger.d(this, TAG, "onSignInResult: ");

        // Проверяем, был ли отменен вход
        if (result.getResultCode() == RESULT_CANCELED) {
            Logger.d(this, TAG, "Sign-in was cancelled by user");

            // Пользователь отменил выбор аккаунта
            if (isWaitingForVerification) {
                handleVerificationCancelled();
            }
            return;
        }

        // Попробуем выполнить вход
        try {
            int resultCode = result.getResultCode();
            Logger.d(this, TAG, "onSignInResult: result.getResultCode() " + resultCode);

            if (resultCode == RESULT_OK) {
                // Успешный вход
                FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

                if (user != null) {
                    isWaitingForVerification = false;
                    isVerificationRequired = false;

                    // Закрываем диалог если он еще показывается
                    if (verificationDialog != null && verificationDialog.isShowing()) {
                        verificationDialog.dismiss();
                        verificationDialog = null;
                    }

                    userEmailForTest = user.getEmail();
                    usernameForTest = "username";

                    updateRecordsUser("email", user.getEmail());
                    settingsNewUser(user.getEmail());
                    firstStart = false;
                    AdsConversionHelper.logSignUpIfNewUser(this, user);
                    crispChat();

                    requestNotificationPermissionOnce();

                    String sityCheckActivity = (String) sharedPreferencesHelperMain.getValue("CityCheckActivity", "**");
                    Logger.d(this, TAG, "CityCheckActivity: " + sityCheckActivity);

                    if (isCitySelectionPending()
                            && LandingNavigationHelper.shouldLaunchCityCheckAfterAuth(pendingLandingAction)) {
                        launchCityCheckActivity();
                    }

                    releaseCentrifugoManager();
                    centrifugoManager = new CentrifugoManager(
                            getString(R.string.application),
                            user.getEmail(),
                            MainActivity.this,
                            viewModel
                    );

                    centrifugoManager.connect();
                    centrifugoManager.subscribeToChannel();

                    // Разблокируем UI
                    unblockUiAfterVerification();
                    InclusiveTransportPromptCoordinator.onAuthSucceeded();
                    tryFulfillPendingLandingAction();
                }
            } else {
                handleSignInFailure(result);
            }
        } catch (Exception e) {
            handleException(e, new ContentValues());
        }
    }



    private void handleSignInFailure(FirebaseAuthUIAuthenticationResult result) {
        IdpResponse response = result.getIdpResponse();
        if (response == null) {
            Logger.d(this, TAG, "Sign-in canceled by user.");
            // Пользователь отменил вход
            if (isWaitingForVerification) {
                handleVerificationCancelled();
            }
        } else {
            Logger.d(this, TAG, "Sign-in error: " + response.getError().getMessage());
            FirebaseCrashlytics.getInstance().recordException(response.getError());

            // Показываем ошибку и предлагаем попробовать снова
            showVerificationErrorDialog(response.getError().getMessage());
        }
    }


    // Метод для обработки исключений
    private void handleException(Exception e, ContentValues cv) {
        FirebaseCrashlytics.getInstance().recordException(e);
        Toast.makeText(this, getString(R.string.firebase_error), Toast.LENGTH_SHORT).show();
        hideProgressBarAndUpdateDatabase(cv);
    }

    // Метод для скрытия индикатора прогресса и обновления базы данных
    private void hideProgressBarAndUpdateDatabase(ContentValues cv) {
        VisicomFragment.progressBar.setVisibility(GONE);


    }


    private void settingsNewUser(String emailUser) {
        // Пример 2: Запуск с указанием страницы информации об IP клиента
        String app = getString(R.string.application) + getString(R.string.version);
        SaveIPWithEmailUtils.startWorker(emailUser, app, getApplicationContext());
        // Сохраняем email (если ещё не сохранён)
        MyApplication.sharedPreferencesHelperMain.saveValue("userEmail", emailUser);

        // Успешный вход — отменяем напоминание "не вошёл"
        TokenUtils.cancelLoginReminder(getApplicationContext());

// Отправляем актуальный токен
        sendCurrentFcmToken();

        new VerifyUserTask(this).execute();
        // Создание запросов для задач settingsNewUser
        OneTimeWorkRequest updateUserInfoRequest = new OneTimeWorkRequest.Builder(UpdateUserInfoWorker.class)
                .setConstraints(constraints)
                .setInputData(new Data.Builder()
                        .putString("emailUser", emailUser)
                        .build())
                .build();

        OneTimeWorkRequest addUserNoNameRequest = new OneTimeWorkRequest.Builder(AddUserNoNameWorker.class)
                .setConstraints(constraints)
                .setInputData(new Data.Builder()
                        .putString("emailUser", emailUser)
                        .build())
                .build();

        OneTimeWorkRequest userPhoneFromFbRequest = new OneTimeWorkRequest.Builder(UserPhoneFromFbWorker.class)
                .setConstraints(constraints)
                .build();

        // Запуск задач через WorkManager
        WorkManager.getInstance(this)
                .beginWith(updateUserInfoRequest)
//                .then(sendTokenRequest)
                .then(addUserNoNameRequest)
                .then(userPhoneFromFbRequest)
                .enqueue();

        // Отслеживание завершения задач
        WorkManager.getInstance(this).getWorkInfoByIdLiveData(userPhoneFromFbRequest.getId())
                .observe(this, workInfo -> {
                    if (workInfo != null && workInfo.getState().isFinished()) {
                        Log.d(TAG, "Задачи settingsNewUser завершены, состояние: " + workInfo.getState());
                    }
                });
    }

    private void insertRoutHome() {
        String sql = "INSERT INTO " + MainActivity.ROUT_HOME + " VALUES(?,?,?,?,?);";

        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        SQLiteStatement statement = database.compileStatement(sql);
        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindString(2, " ");
            statement.bindString(3, " ");
            statement.bindString(4, " ");
            statement.bindString(5, " ");

            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();
    }

    private void insertRoutGeo() {
        String sql = "INSERT INTO " + MainActivity.ROUT_GEO + " VALUES(?,?,?,?,?);";

        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        SQLiteStatement statement = database.compileStatement(sql);
        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindDouble(2, 0);
            statement.bindDouble(3, 0);
            statement.bindString(4, " ");
            statement.bindString(5, " ");

            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();

    }

    private void insertRoutMarker() {
        String sql = "INSERT INTO " + MainActivity.ROUT_MARKER + " VALUES(?,?,?,?,?,?,?);";

        SQLiteDatabase database = openOrCreateDatabase(MainActivity.DB_NAME, MODE_PRIVATE, null);
        SQLiteStatement statement = database.compileStatement(sql);
        database.beginTransaction();
        try {
            statement.clearBindings();
            statement.bindDouble(2, 50.451107);
            statement.bindDouble(3, 30.524907);
            statement.bindDouble(4, 50.451107);
            statement.bindDouble(5, 30.524907);
            statement.bindString(6, getString(R.string.pos_k));
            statement.bindString(7, getString(R.string.pos_k));


            statement.execute();
            database.setTransactionSuccessful();

        } finally {
            database.endTransaction();
        }
        database.close();
    }


//    public void userPhoneFromFb()
//    {
//        FirebaseUserManager userManager = new FirebaseUserManager();
//        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
//
//        if (currentUser != null) {
//            String userId = currentUser.getUid();
//            userManager.getUserPhoneById(userId, phone -> {
//                if (phone != null) {
//                    // Используйте phone по своему усмотрению
//                    Logger.d(getApplicationContext(), TAG, "User phone: " + phone);
//                    String PHONE_PATTERN = "\\+38 \\d{3} \\d{3} \\d{2} \\d{2}";
//                    boolean val = Pattern.compile(PHONE_PATTERN).matcher(phone).matches();
//
//                    if (val) {
//                        updateRecordsUser("phone_number", phone);
//                    } else {
//                        // Handle case where phone doesn't match the pattern
//                        Logger.d(getApplicationContext(), TAG, "Phone does not match pattern");
//                    }
//                } else {
//                    Logger.d(getApplicationContext(), TAG, "Phone is null");
//                }
//            });
//        }
//    }

    @SuppressLint("StaticFieldLeak")
    public static void checkForUpdateForPush(
            SharedPreferences sharedPreferences,
            long currentTime,
            String LAST_NOTIFICATION_TIME_KEY
    ) {
        // Обновляем время последней отправки уведомления
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putLong(LAST_NOTIFICATION_TIME_KEY, currentTime);
        editor.apply();

        // Используем AsyncTask для фоновой работы
        new AsyncTask<Void, Void, AppUpdateInfo>() {
            private Exception error = null;

            @Override
            protected void onPreExecute() {
                super.onPreExecute();
                Logger.d(MyApplication.getContext(), TAG,
                        "Начинаем проверку обновлений для push-уведомления");
            }

            @Override
            protected AppUpdateInfo doInBackground(Void... params) {
                try {
                    // Проверяем, инициализирован ли appUpdateManager
                    if (appUpdateManager == null) {
                        appUpdateManager = AppUpdateManagerFactory.create(MyApplication.getContext());
                    }

                    // Получаем информацию об обновлениях
                    Task<AppUpdateInfo> appUpdateInfoTask = appUpdateManager.getAppUpdateInfo();

                    // Ждем результат не более 5 секунд
                    return Tasks.await(appUpdateInfoTask, 5, TimeUnit.SECONDS);

                } catch (TimeoutException e) {
                    error = e;
                    Logger.e(MyApplication.getContext(), TAG,
                            "Таймаут при проверке обновлений: " + e.getMessage());
                } catch (ExecutionException e) {
                    // Проверяем, является ли корневая причина InstallException
                    Throwable cause = e.getCause();
                    if (cause instanceof com.google.android.play.core.install.InstallException) {
                        com.google.android.play.core.install.InstallException installEx =
                                (com.google.android.play.core.install.InstallException) cause;
                        int errorCode = installEx.getErrorCode();

                        // Игнорируем ошибку -10 (APP_NOT_OWNED)
                        if (errorCode == -10) {
                            Logger.d(MyApplication.getContext(), TAG,
                                    "Приложение установлено не из Google Play Store, пропускаем проверку обновлений");
                            return null;
                        }

                        // Игнорируем другие ошибки, используя константы InstallErrorCode
                        if (errorCode == InstallErrorCode.ERROR_INSTALL_UNAVAILABLE) { // -2
                            Logger.d(MyApplication.getContext(), TAG,
                                    "Обновления временно недоступны (ERROR_INSTALL_UNAVAILABLE)");
                            return null;
                        }

                        if (errorCode == InstallErrorCode.ERROR_API_NOT_AVAILABLE) { // -3
                            Logger.d(MyApplication.getContext(), TAG,
                                    "API обновлений недоступен (ERROR_API_NOT_AVAILABLE)");
                            return null;
                        }

                        if (errorCode == InstallErrorCode.ERROR_INSTALL_NOT_ALLOWED) { // -7
                            Logger.d(MyApplication.getContext(), TAG,
                                    "Установка обновлений не разрешена (ERROR_INSTALL_NOT_ALLOWED)");
                            return null;
                        }
                    }
                    error = e;
                    Logger.e(MyApplication.getContext(), TAG,
                            "Ошибка выполнения при проверке обновлений: " + e.getMessage());
                    FirebaseCrashlytics.getInstance().recordException(e);
                } catch (InterruptedException e) {
                    error = e;
                    Logger.e(MyApplication.getContext(), TAG,
                            "Проверка обновлений прервана: " + e.getMessage());
                    Thread.currentThread().interrupt();
                } catch (Exception e) {
                    error = e;
                    Logger.e(MyApplication.getContext(), TAG,
                            "Неожиданная ошибка при проверке обновлений: " + e.getMessage());
                    FirebaseCrashlytics.getInstance().recordException(e);
                }
                return null;
            }

            @Override
            protected void onPostExecute(AppUpdateInfo appUpdateInfo) {
                super.onPostExecute(appUpdateInfo);

                if (error != null) {
                    // Не показываем ошибку пользователю, просто логируем
                    Logger.d(MyApplication.getContext(), TAG,
                            "Проверка обновлений пропущена");
                    return;
                }

                if (appUpdateInfo == null) {
                    Logger.d(MyApplication.getContext(), TAG,
                            "Не удалось получить информацию об обновлениях");
                    return;
                }

                int updateAvailability = appUpdateInfo.updateAvailability();
                int installStatus = appUpdateInfo.installStatus();

                Logger.d(MyApplication.getContext(), TAG,
                        "checkForUpdateForPush - updateAvailability: " + updateAvailability +
                                ", installStatus: " + installStatus);

                // Проверяем, доступно ли обновление и не идет ли уже установка
                if (updateAvailability == UpdateAvailability.UPDATE_AVAILABLE) {
                    if (installStatus != InstallStatus.DOWNLOADING &&
                            installStatus != InstallStatus.INSTALLING) {

                        Logger.d(MyApplication.getContext(), TAG,
                                "Доступно обновление, показываем уведомление");

                        try {
                            String title = MyApplication.getContext()
                                    .getString(R.string.new_version);
                            String messageNotif = MyApplication.getContext()
                                    .getString(R.string.news_of_version);
                            String urlStr = "https://play.google.com/store/apps/details?id=" +
                                    MyApplication.getContext().getPackageName();

                            NotificationHelper.showNotification(
                                    MyApplication.getContext(),
                                    title,
                                    messageNotif,
                                    urlStr
                            );
                        } catch (Exception e) {
                            Logger.e(MyApplication.getContext(), TAG,
                                    "Ошибка показа уведомления: " + e.getMessage());
                            FirebaseCrashlytics.getInstance().recordException(e);
                        }
                    } else {
                        Logger.d(MyApplication.getContext(), TAG,
                                "Обновление уже загружается или устанавливается");
                    }
                } else {
                    Logger.d(MyApplication.getContext(), TAG,
                            "Обновлений не найдено или недоступны");
                }
            }
        }.execute();
    }

    @Override
    protected void onPause() {
        super.onPause();
    }
    private void crispChat() {
        // Опционально: установка данных пользователя
        List<String> stringList = logCursor(MainActivity.TABLE_USER_INFO);
        String userEmail = stringList.get(3);
        String username = stringList.get(4);


        Crisp.setUserEmail(userEmail);
        Crisp.setUserNickname(username);
    }

    public void resetCentrifugoOrderCostDedup() {
        if (centrifugoManager != null) {
            centrifugoManager.resetOrderCostDedup();
        }
        if (pusherManager != null) {
            pusherManager.resetOrderCostDedup();
        }
    }

    private void releaseCentrifugoManager() {
        if (centrifugoManager != null) {
            centrifugoManager.disconnect();
            centrifugoManager = null;
        }
    }

    void clearApplication(Context context) {
        Logger.d(context, TAG, "Starting clearApplication");
        // Скидаємо дані про оцінки
        if (appReviewManager != null) {
            appReviewManager.resetReviewData();
        }
        releaseCentrifugoManager();

        // 1. Разлогиниваем пользователя из Firebase Auth
        try {
            AuthUI.getInstance().signOut(context)
                    .addOnCompleteListener(task -> {
                        Logger.d(context, TAG, "Firebase Auth sign out completed: " + task.isSuccessful());
                    });
            // Также можно FirebaseAuth.getInstance().signOut(); если не используешь FirebaseUI
            FirebaseAuth.getInstance().signOut();
            Logger.d(context, TAG, "Пользователь разлогинен из Firebase Auth");
        } catch (Exception e) {
            Logger.e(context, TAG, "Ошибка при выходе из Firebase Auth: " + e.toString());
        }

        // 2. Очищаем все данные
        clearAllSharedPreferences(context);
        clearAllDatabases(context);
        clearAllCache(context);
        clearAllExternalCache(context);

        // 3. Рестарт приложения
        try {
            Logger.d(context, TAG, "Перезапускаем приложение как при первой установке");
            Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            if (intent != null) {
                intent.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK |  // Важно! Очищает весь back stack
                                Intent.FLAG_ACTIVITY_CLEAR_TOP
                );
                context.startActivity(intent);

                // Убиваем текущий процесс
                android.os.Process.killProcess(android.os.Process.myPid());
                System.exit(0);
            } else {
                Logger.e(context, TAG, "Не удалось найти launch intent");
            }
        } catch (Exception e) {
            Logger.e(context, TAG, "Ошибка при рестарте приложения: " + e.toString());
        }

        Logger.d(context, TAG, "Completed clearApplication");
    }

    // Clears all SharedPreferences files for the app
    // Clears all SharedPreferences files for the app
    void clearAllSharedPreferences(Context context) {
        Logger.d(context, TAG, "Starting clearAllSharedPreferences");
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }

        // 1. Очищаем через существующий метод clear()
        if (sharedPreferencesHelperMain != null) {
            sharedPreferencesHelperMain.clear();
            Logger.d(context, TAG, "Cleared SharedPreferences via helper.clear()");
        }

        // 2. Физически удаляем все XML файлы (для надежности)
        String prefsDir = context.getApplicationInfo().dataDir + "/shared_prefs";
        File dir = new File(prefsDir);

        if (dir.exists() && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.getName().endsWith(".xml")) {
                        boolean deleted = file.delete();
                        Logger.d(context, TAG, "Deleted " + file.getName() + ": " + deleted);
                    }
                }
            }
        }

        // 3. Пересоздаем экземпляр helper с чистыми настройками
        sharedPreferencesHelperMain = new SharedPreferencesHelper(context);

        Logger.d(context, TAG, "Completed clearAllSharedPreferences");
    }

    // Clears all database files for the app
    void clearAllDatabases(Context context) {
        context.deleteDatabase(DB_NAME);
        Logger.d(context, TAG, "Starting clearAllDatabases");

        // Close any open database connections (example for SQLiteOpenHelper)
        // Replace with your actual database helper class
        if (database != null && database.isOpen()) {
            database.close();
        }

        Logger.d(context, TAG, "Closed database helper");


        String dbDir = context.getApplicationInfo().dataDir + "/databases";
        File dir = new File(dbDir);

        if (dir.exists() && dir.isDirectory()) {
            String[] files = dir.list();
            if (files != null) {
                for (String file : files) {
                    // Include additional database-related extensions
                    if (file.endsWith(".db") || file.endsWith(".sqlite") ||
                            file.endsWith(".db-journal") || file.endsWith(".db-wal") || file.endsWith(".db-shm")) {
                        Logger.d(context, TAG, "Deleting database: " + file);
                        try {
                            if (context.deleteDatabase(file)) {
                                Logger.d(context, TAG, "Deleted database: " + file);
                            } else {
                                Logger.d(context, TAG, "Failed to delete database: " + file);
                            }
                        } catch (Exception e) {
                            Logger.e(context, TAG, "Error deleting database " + file + ": " + e.toString());
                        }
                    }
                }
            } else {
                Logger.d(context, TAG, "No database files found or unable to list files in: " + dbDir);
            }
        } else {
            Logger.d(context, TAG, "Database directory does not exist or is not a directory: " + dbDir);
        }
        Logger.d(context, TAG, "Completed clearAllDatabases");
    }

    // Clears all cache files for the app
    void clearAllCache(Context context) {
        if (context == null) {
            Logger.e(context, TAG, "Context is null in clearAllCache");
            throw new IllegalArgumentException("Context cannot be null");
        }
        Logger.d(context, TAG, "Starting clearAllCache");
        File cacheDir = context.getCacheDir();
        if (cacheDir != null && cacheDir.isDirectory()) {
            if (deleteRecursive(cacheDir, context)) {
                Logger.d(context, TAG, "Cleared internal cache directory: " + cacheDir.getAbsolutePath());
            } else {
                Logger.d(context, TAG, "Failed to clear internal cache directory: " + cacheDir.getAbsolutePath());
            }
        } else {
            Logger.d(context, TAG, "Internal cache directory is null or not a directory");
        }
        Logger.d(context, TAG, "Completed clearAllCache");
    }

    // Clears all external cache files for the app
    void clearAllExternalCache(Context context) {
        if (context == null) {
            Logger.e(context, TAG, "Context is null in clearAllExternalCache");
            throw new IllegalArgumentException("Context cannot be null");
        }
        Logger.d(context, TAG, "Starting clearAllExternalCache");
        File externalCacheDir = context.getExternalCacheDir();
        if (externalCacheDir != null && externalCacheDir.isDirectory()) {
            if (deleteRecursive(externalCacheDir, context)) {
                Logger.d(context, TAG, "Cleared external cache directory: " + externalCacheDir.getAbsolutePath());
            } else {
                Logger.d(context, TAG, "Failed to clear external cache directory: " + externalCacheDir.getAbsolutePath());
            }
        } else {
            Logger.d(context, TAG, "External cache directory is null or not a directory");
        }
        Logger.d(context, TAG, "Completed clearAllExternalCache");
    }

    // Recursively deletes files and directories, returns true if successful
    boolean deleteRecursive(File fileOrDir, Context context) {
        if (fileOrDir == null) {
            Logger.d(context, TAG, "File or directory is null in deleteRecursive");
            return false;
        }
        boolean success = true;
        try {
            if (fileOrDir.isDirectory()) {
                File[] files = fileOrDir.listFiles();
                if (files != null) {
                    for (File child : files) {
                        Logger.d(context, TAG, "Attempting to delete: " + child.getAbsolutePath());
                        success &= deleteRecursive(child, context);
                    }
                } else {
                    Logger.d(context, TAG, "Unable to list files in directory: " + fileOrDir.getAbsolutePath());
                }
            }
            if (fileOrDir.delete()) {
                Logger.d(context, TAG, "Deleted: " + fileOrDir.getAbsolutePath());
            } else {
                Logger.d(context, TAG, "Failed to delete: " + fileOrDir.getAbsolutePath());
                success = false;
            }
        } catch (SecurityException e) {
            Logger.e(context, TAG, "SecurityException while deleting: " + fileOrDir.getAbsolutePath() + " " + e.toString());
            success = false;
        } catch (Exception e) {
            Logger.e(context, TAG, "Unexpected error while deleting: " + fileOrDir.getAbsolutePath() + " " + e.toString());
            success = false;
        }
        return success;
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        NotificationHelper.cancelNotificationFromIntent(this, intent);

    }

    //ТЕСТЫ
// Поля для теста
    private String userEmailForTest;
    private String usernameForTest;

    // Геттеры для теста
    public String getUserEmailForTest() {
        return userEmailForTest;
    }

    public String getUsernameForTest() {
        return usernameForTest;
    }

    // Метод для теста, чтобы подставить мок-пользователя
    public void setCurrentUserForTest(FirebaseUser user) {
        if (user != null) {
            this.userEmailForTest = user.getEmail();
            this.usernameForTest = "username"; // можно любое тестовое имя
        }
    }

    private void sendCurrentFcmToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(token -> {
                    Log.d(TAG, "Текущий FCM токен: " + token);
                   String userEmail = getCurrentUserEmail();

                    // Отправляем только если токен изменился ИЛИ если email есть
                    if (!userEmail.isEmpty() && !userEmail.equals("no_email")) {
                        Log.d(TAG, "Отправляем обновлённый токен на сервер");
                        TokenUtils.sendToken(this, userEmail, token);
                        MyApplication.sharedPreferencesHelperMain.saveValue("last_fcm_token", token);
                    } else {
                        Log.w(TAG, "Пользователь не залогинен — токен не отправляем");
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Не удалось получить FCM токен", e);
                });
    }

    private String getCurrentUserEmail() {
        // 1. Основной источник — SharedPreferences (как у тебя везде используется)
        String emailFromPrefs = (String) sharedPreferencesHelperMain.getValue("userEmail", "no_email");
        if (!Objects.equals(emailFromPrefs, "no_email") && !emailFromPrefs.isEmpty()) {
            return emailFromPrefs.trim(); // на всякий случай убираем пробелы
        }

        // 2. Резервный источник — FirebaseAuth (если пользователь аутентифицирован через Firebase)
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null && currentUser.getEmail() != null && !currentUser.getEmail().isEmpty()) {
            String emailFromFirebase = currentUser.getEmail().trim();
            Log.d(TAG, "Email взят из FirebaseAuth: " + emailFromFirebase);

            // Опционально: синхронизируем с SharedPreferences, чтобы в дальнейшем брать оттуда
            sharedPreferencesHelperMain.saveValue("userEmail", emailFromFirebase);

            return emailFromFirebase;
        }

        // 3. Если ничего не нашли — возвращаем пустую строку
        Log.w(TAG, "Email пользователя не найден ни в SharedPreferences, ни в FirebaseAuth");
        return "";
    }



    public boolean isBlockingInclusiveTransportPrompt() {
        return isWaitingForVerification
                || isVerificationRequired
                || (verificationDialog != null && verificationDialog.isShowing());
    }

    public boolean isInclusiveTransportDialogShowing() {
        return inclusiveTransportDialog != null && inclusiveTransportDialog.isShowing();
    }

    public void showInclusiveTransportDialog() {
        Logger.d(this, TAG, "showInclusiveTransportDialog вызван");

        if (isFinishing() || isDestroyed()) {
            return;
        }
        if (isInclusiveTransportDialogShowing()) {
            return;
        }

        runOnUiThread(() -> {
            if (isInclusiveTransportDialogShowing()) {
                return;
            }
            try {
                final boolean[] savedViaButton = {false};
                // Создаем кастомный layout программно
                LinearLayout layout = new LinearLayout(this);
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(dpToPx(24), dpToPx(24), dpToPx(24), dpToPx(16));
                layout.setBackgroundColor(getColor(android.R.color.white));

                // Заголовок
                TextView title = new TextView(this);
                title.setText(getString(R.string.inclusive_transport_title));
                title.setTextSize(18);
                title.setTypeface(null, android.graphics.Typeface.BOLD);
                title.setTextColor(getColor(R.color.colorPrimary));
                title.setGravity(Gravity.CENTER);
                title.setPadding(0, 0, 0, dpToPx(16));
                layout.addView(title);

                // Разделитель
                View divider = new View(this);
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1)));
                divider.setBackgroundColor(getColor(android.R.color.darker_gray));
                divider.setPadding(0, 0, 0, dpToPx(16));
                layout.addView(divider);

                // Текст вопроса
                TextView questionText = new TextView(this);
                questionText.setText(getString(R.string.inclusive_transport_message));
                questionText.setTextSize(16);
                questionText.setTextColor(getColor(android.R.color.black));
                questionText.setPadding(0, 0, 0, dpToPx(20));
                questionText.setLineSpacing(0, 1.3f);
                layout.addView(questionText);

                // Switch контейнер
                LinearLayout switchContainer = new LinearLayout(this);
                switchContainer.setOrientation(LinearLayout.HORIZONTAL);
                switchContainer.setGravity(Gravity.CENTER_VERTICAL);
                switchContainer.setPadding(dpToPx(16), dpToPx(14), dpToPx(16), dpToPx(14));
                switchContainer.setBackgroundColor(getColor(android.R.color.white));

                // Фон для контейнера
                GradientDrawable containerBg = new GradientDrawable();
                containerBg.setColor(getColor(android.R.color.white));
                containerBg.setCornerRadius(dpToPx(12));
                containerBg.setStroke(dpToPx(1), getColor(android.R.color.darker_gray));
                switchContainer.setBackground(containerBg);

                // Текст "Потрібен інклюзивний транспорт"
                TextView switchLabel = new TextView(this);
                switchLabel.setText(R.string.inclusiv_transport_yes);
                switchLabel.setTextSize(15);
                switchLabel.setTextColor(getColor(android.R.color.black));
                switchLabel.setLayoutParams(new LinearLayout.LayoutParams(0,
                        LinearLayout.LayoutParams.WRAP_CONTENT, 1));
                switchContainer.addView(switchLabel);

                // Switch
                androidx.appcompat.widget.SwitchCompat switchBtn = new androidx.appcompat.widget.SwitchCompat(this);
                boolean needsInclusive = InclusiveTransportPreferenceWorker.needsInclusiveTransport();
                switchBtn.setChecked(needsInclusive);
                switchBtn.setTextOff(getString(R.string.inclusive_transport_no));
                switchBtn.setTextOn(getString(R.string.inclusive_transport_yes));
                switchBtn.setPadding(dpToPx(8), 0, 0, 0);

                switchContainer.addView(switchBtn);
                layout.addView(switchContainer);

                // Кнопка "Зберегти"
                Button saveButton = new Button(this);
                saveButton.setText(R.string.save);
                saveButton.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                saveButton.setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12));
                ((LinearLayout.LayoutParams) saveButton.getLayoutParams()).topMargin = dpToPx(24);

                GradientDrawable buttonBg = new GradientDrawable();
                buttonBg.setColor(getColor(R.color.colorPrimary));
                buttonBg.setCornerRadius(dpToPx(8));
                saveButton.setBackground(buttonBg);
                saveButton.setTextColor(getColor(android.R.color.white));
                saveButton.setTextSize(14);
                saveButton.setAllCaps(false);

                layout.addView(saveButton);

                // Создаем диалог
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setView(layout)
                        .setCancelable(true);

                AlertDialog dialog = builder.create();
                inclusiveTransportDialog = dialog;
                dialog.setOnDismissListener(d -> {
                    inclusiveTransportDialog = null;
                    if (!savedViaButton[0]) {
                        InclusiveTransportPreferenceWorker.saveUserPreference(false);
                    }
                });
                dialog.show();

                // Обработчик сохранения
                saveButton.setOnClickListener(v -> {
                    boolean newValue = switchBtn.isChecked();
                    savedViaButton[0] = true;
                    InclusiveTransportPreferenceWorker.saveUserPreference(newValue);
                    dialog.dismiss();

                    // Показываем Toast с подтверждением
                    String message = newValue ?
                            getString(R.string.inclusiv_on) :
                            getString(R.string.inclusiv_off);
                    Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                });

            } catch (Exception e) {
                Logger.e(this, TAG, "Ошибка: " + e.getMessage());
                FirebaseCrashlytics.getInstance().recordException(e);
            }
        });
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
    // Простой диалог для верификации
    private void showAccountVerificationRequiredDialog() {
        if (isFinishing() || isDestroyed()) {
            return;
        }

        runOnUiThread(() -> {
            try {
                isVerificationRequired = true;
                isWaitingForVerification = true;

                View dialogView = getLayoutInflater().inflate(R.layout.dialog_verification_simple_new, null);

                TextView tvTitle = dialogView.findViewById(R.id.tvTitle);
                TextView tvMessage = dialogView.findViewById(R.id.tvMessage);
                Button btnPositive = dialogView.findViewById(R.id.btnPositive);
                ImageButton btnClose = dialogView.findViewById(R.id.btnClose); // Новая кнопка

                tvMessage.setText(getString(R.string.verification_required_message));

                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setView(dialogView)
                        .setCancelable(false);

                verificationDialog = builder.create();
                verificationDialog.show();
                if (verificationDialog.getWindow() != null) {
                    verificationDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
                }

                // Кнопка Старт
                btnPositive.setOnClickListener(v -> {
                    isWaitingForVerification = true;
                    verificationDialog.dismiss();
                    startFireBase();
                });

                // Красная кнопка с крестиком — возврат на гостевую страницу
                btnClose.setOnClickListener(v -> dismissVerificationDialogAndReturnToLanding());

            } catch (Exception e) {
                Logger.e(this, TAG, "Error showing dialog: " + e.getMessage());
            }
        });
    }

    // Диалог при отмене верификации
    private void handleVerificationCancelled() {
        runOnUiThread(() -> {
            Logger.d(this, TAG, "User cancelled verification");

            if (verificationDialog != null && verificationDialog.isShowing()) {
                verificationDialog.dismiss();
                verificationDialog = null;
            }

            isWaitingForVerification = false;
            pendingLandingAction = null;
            Toast.makeText(this, R.string.verification_mandatory_toast, Toast.LENGTH_LONG).show();

            if (isGuestSession()) {
                showLandingPage();
            }
        });
    }

    // Диалог ошибки
    private void showVerificationErrorDialog(String errorMessage) {
        runOnUiThread(() -> {
            if (isFinishing() || isDestroyed()) return;

            View dialogView = getLayoutInflater().inflate(R.layout.dialog_verification_simple_new, null);

            TextView tvTitle = dialogView.findViewById(R.id.tvTitle);
            TextView tvMessage = dialogView.findViewById(R.id.tvMessage);
            Button btnPositive = dialogView.findViewById(R.id.btnPositive);
            ImageButton btnClose = dialogView.findViewById(R.id.btnClose);

            tvTitle.setText(getString(R.string.verification_error_title));
            tvMessage.setText(String.format(getString(R.string.verification_error_message), errorMessage));
            btnPositive.setText(getString(R.string.retry_v));

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(dialogView)
                    .setCancelable(false);

            AlertDialog errorDialog = builder.create();
            errorDialog.show();
            if (errorDialog.getWindow() != null) {
                errorDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            }

            // Кнопка "Повторить"
            btnPositive.setOnClickListener(v -> {
                errorDialog.dismiss();
                startFireBase();
            });

            // Красная кнопка с крестиком — возврат на гостевую страницу
            btnClose.setOnClickListener(v -> {
                errorDialog.dismiss();
                dismissVerificationDialogAndReturnToLanding();
            });
        });
    }
    // Методы блокировки/разблокировки UI
    private void blockUiUntilVerification() {
        runOnUiThread(() -> {
            try {
                // Блокируем drawer
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);

                // Показываем затемнение
                View overlay = findViewById(R.id.overlay_view);
                if (overlay != null) {
                    overlay.setVisibility(View.VISIBLE);
                    overlay.setOnClickListener(v -> {
                        // Просто игнорируем клики
                    });
                }
            } catch (Exception e) {
                Logger.e(this, TAG, "blockUi error: " + e.getMessage());
            }
        });
    }

    private void unblockUiAfterVerification() {
        runOnUiThread(() -> {
            try {
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);

                View overlay = findViewById(R.id.overlay_view);
                if (overlay != null) {
                    overlay.setVisibility(View.GONE);
                    overlay.setOnClickListener(null);
                }
            } catch (Exception e) {
                Logger.e(this, TAG, "unblockUi error: " + e.getMessage());
            }
        });
    }
    /** Системный запрос уже показан — своё окно приложения в этот день не открываем. */
    private void markNotificationRuntimePermissionRequested() {
        sharedPreferencesHelperMain.getSharedPreferences()
                .edit()
                .putBoolean(NotificationPermissionPromptPolicy.KEY_REQUESTED, true)
                .putLong(NotificationPermissionPromptPolicy.KEY_REQUESTED_AT, System.currentTimeMillis())
                .apply();
    }

    /**
     * Запрашивает разрешение на уведомления (только один раз после верификации)
     */
    private void requestNotificationPermissionOnce() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            boolean alreadyRequested = (boolean) sharedPreferencesHelperMain.getValue(
                    NotificationPermissionPromptPolicy.KEY_REQUESTED, false);

            if (!alreadyRequested) {
                boolean hasPermission = ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED;

                if (!hasPermission) {
                    // Откладываем запрос на 1.5 секунды, чтобы UI успел стабилизироваться
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        markNotificationRuntimePermissionRequested();
                        ActivityCompat.requestPermissions(this,
                                new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
                        Logger.d(this, TAG, "Запрос разрешения на уведомления отправлен");
                    }, 1500);
                } else {
                    // Разрешение уже есть, отмечаем как запрошенное
                    sharedPreferencesHelperMain.saveValue(NotificationPermissionPromptPolicy.KEY_REQUESTED, true);
                    Logger.d(this, TAG, "Разрешение на уведомления уже есть");
                }
            }
        }
    }

    // --- Гостевая статическая страница (лендинг) ---

    public boolean isGuestSession() {
        boolean hasFirebaseUser = false;
        try {
            hasFirebaseUser = FirebaseAuth.getInstance().getCurrentUser() != null;
        } catch (Exception ignored) {
            // ignore
        }
        String dbEmail = null;
        try {
            dbEmail = logCursor(TABLE_USER_INFO).get(3);
        } catch (Exception ignored) {
            // БД ещё не готова
        }
        String prefsEmail = null;
        try {
            prefsEmail = (String) sharedPreferencesHelperMain.getValue("userEmail", "no_email");
        } catch (Exception ignored) {
            // ignore
        }
        return GuestSessionHelper.isGuestSession(hasFirebaseUser, dbEmail, prefsEmail);
    }

    private void applyLandingEntryRestrictions() {
        runOnUiThread(() -> {
            try {
                binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
                hideBlockingOverlay();
            } catch (Exception e) {
                Logger.e(this, TAG, "applyLandingEntryRestrictions error: " + e.getMessage());
            }
        });
    }

    private void ensureGuestLandingOnResume() {
        if (!shouldShowGuestLandingNow()) {
            return;
        }
        showLandingPage();
    }

    /**
     * После обновления один раз показать лендинг только гостю.
     * Авторизованному лендинг не нужен — сразу заказ.
     */
    private void ensureLandingIntroAfterUpdate() {
        if (isWaitingForVerification) {
            return;
        }
        if (verificationDialog != null && verificationDialog.isShowing()) {
            return;
        }
        if (!LandingIntroHelper.shouldShowIntroAfterUpdate(
                readLandingIntroVersionCode(), BuildConfig.VERSION_CODE, isGuestSession())) {
            if (!isGuestSession()) {
                markLandingIntroShownForCurrentVersion();
            }
            return;
        }
        showLandingPage();
    }

    /** Экран заказа для авторизованного; при отсутствии города — выбор города. */
    private void openSignedInHome() {
        markLandingIntroShownForCurrentVersion();
        if (isCitySelectionPending()) {
            launchCityCheckActivity();
            return;
        }
        if (navController == null) {
            return;
        }
        suppressGuestNavGuard = true;
        navController.navigate(R.id.nav_visicom, null, new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setPopUpTo(R.id.nav_landing, true)
                .build());
        suppressGuestNavGuard = false;
        updateShellForDestination(R.id.nav_visicom);
    }

    private int readLandingIntroVersionCode() {
        Object raw = sharedPreferencesHelperMain.getValue(PREF_LANDING_INTRO_VERSION, 0);
        if (raw instanceof Number) {
            return ((Number) raw).intValue();
        }
        return 0;
    }

    private void markLandingIntroShownForCurrentVersion() {
        sharedPreferencesHelperMain.saveValue(PREF_LANDING_INTRO_VERSION, BuildConfig.VERSION_CODE);
    }

    private void flushPendingLandingIfNeeded() {
        if (pendingShowLanding) {
            showLandingPage();
        }
    }

    private boolean shouldShowGuestLandingNow() {
        if (!isGuestSession()) {
            return false;
        }
        if (isWaitingForVerification) {
            return false;
        }
        if (verificationDialog != null && verificationDialog.isShowing()) {
            return false;
        }
        return true;
    }

    private void showLandingPage() {
        if (navController == null) {
            pendingShowLanding = true;
            return;
        }
        pendingShowLanding = false;
        applyLandingEntryRestrictions();
        suppressGuestNavGuard = true;
        NavDestination current = navController.getCurrentDestination();
        if (current == null || current.getId() != R.id.nav_landing) {
            // popUpTo graph: убрать восстановленный экран заказа из стека без мелькания назад.
            navController.navigate(R.id.nav_landing, null, new NavOptions.Builder()
                    .setPopUpTo(navController.getGraph().getId(), true)
                    .setLaunchSingleTop(true)
                    .build());
        }
        suppressGuestNavGuard = false;
        markLandingIntroShownForCurrentVersion();
        updateShellForDestination(R.id.nav_landing);
    }

    private void updateShellForDestination(int destinationId) {
        if (destinationId == R.id.nav_landing) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().hide();
            }
            binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
            hideBlockingOverlay();
        } else if (!isGuestSession()) {
            if (getSupportActionBar() != null) {
                getSupportActionBar().show();
            }
            binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
        }
        applyCitySwitchClickability(destinationId);
    }

    /** На экране способов оплаты и активного заказа смену города блокируем. */
    public static boolean isCitySwitchBlockedDestination(int destinationId) {
        return destinationId == R.id.nav_card
                || destinationId == R.id.nav_finish_separate
                || destinationId == R.id.nav_card_ver;
    }

    private void applyCitySwitchClickability(int destinationId) {
        if (getSupportActionBar() == null || getSupportActionBar().getCustomView() == null) {
            return;
        }
        View customView = getSupportActionBar().getCustomView();
        TextView titleTextView = customView.findViewById(R.id.action_bar_title);
        View cityButton = customView.findViewById(R.id.button1);
        boolean blocked = isCitySwitchBlockedDestination(destinationId);
        if (blocked) {
            if (titleTextView != null) {
                titleTextView.setOnClickListener(null);
                titleTextView.setClickable(false);
            }
            if (cityButton != null) {
                cityButton.setOnClickListener(null);
                cityButton.setClickable(false);
            }
            if (button1 != null) {
                button1.setOnClickListener(null);
                button1.setClickable(false);
            }
            return;
        }
        View.OnClickListener clickListener = v -> {
            if (!NetworkUtils.isNetworkAvailable(this)) {
                Toast.makeText(this, R.string.network_no_internet, Toast.LENGTH_LONG).show();
                return;
            }
            if (navController.getCurrentDestination() != null
                    && isCitySwitchBlockedDestination(navController.getCurrentDestination().getId())) {
                return;
            }
            navController.navigate(R.id.nav_city, null, new NavOptions.Builder()
                    .setPopUpTo(R.id.nav_city, true)
                    .build());
        };
        if (titleTextView != null) {
            titleTextView.setClickable(true);
            titleTextView.setOnClickListener(clickListener);
        }
        if (cityButton != null) {
            cityButton.setClickable(true);
            cityButton.setOnClickListener(clickListener);
        }
        if (button1 != null) {
            button1.setClickable(true);
            button1.setOnClickListener(clickListener);
        }
    }

    private void enforceGuestNavigation(int destinationId) {
        if (suppressGuestNavGuard || !isGuestSession() || destinationId == R.id.nav_landing) {
            return;
        }
        suppressGuestNavGuard = true;
        navController.navigate(R.id.nav_landing, null, new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .build());
        suppressGuestNavGuard = false;
    }

    private void dismissVerificationDialogAndReturnToLanding() {
        if (verificationDialog != null && verificationDialog.isShowing()) {
            verificationDialog.dismiss();
            verificationDialog = null;
        }
        isWaitingForVerification = false;
        pendingLandingAction = null;
        showLandingPage();
    }

    private void requestAuthForLandingAction(@Nullable LandingAction action) {
        pendingLandingAction = action;
        showAccountVerificationRequiredDialog();
    }

    private void tryFulfillPendingLandingAction() {
        if (isGuestSession()) {
            return;
        }
        if (pendingLandingAction == LandingAction.CITY) {
            LandingAction action = pendingLandingAction;
            pendingLandingAction = null;
            navigateLandingAction(action);
            return;
        }
        if (pendingLandingAction != null
                && LandingNavigationHelper.appliesDefaultCityInsteadOfPicker(pendingLandingAction)
                && isCitySelectionPending()) {
            applyDefaultKyivCityForLanding();
            LandingAction action = pendingLandingAction;
            pendingLandingAction = null;
            navigateLandingAction(action);
            return;
        }
        if (isCitySelectionPending()) {
            if (pendingLandingAction != null
                    && LandingNavigationHelper.shouldPromptCityBeforeAction(pendingLandingAction)) {
                launchCityCheckActivity();
                return;
            }
            // Свой пользователь без города: выбор города, затем заказ (не зависаем на лендинге).
            if (LandingNavigationHelper.shouldAutoLeaveLandingToMain(false, null)
                    && isOnLandingDestination()) {
                launchCityCheckActivity();
            }
            return;
        }
        if (pendingLandingAction != null) {
            LandingAction action = pendingLandingAction;
            pendingLandingAction = null;
            navigateLandingAction(action);
            return;
        }
        if (LandingNavigationHelper.shouldAutoLeaveLandingToMain(false, null)
                && isOnLandingDestination()) {
            openSignedInHome();
        }
    }

    private boolean isOnLandingDestination() {
        if (navController == null) {
            return false;
        }
        NavDestination current = navController.getCurrentDestination();
        return current != null && current.getId() == R.id.nav_landing;
    }

    private void continueLandingAction(@NonNull LandingAction action) {
        if (LandingNavigationHelper.appliesDefaultCityInsteadOfPicker(action)
                && isCitySelectionPending()) {
            applyDefaultKyivCityForLanding();
            navigateLandingAction(action);
            return;
        }
        if (LandingNavigationHelper.shouldPromptCityBeforeAction(action)
                && isCitySelectionPending()) {
            pendingLandingAction = action;
            launchCityCheckActivity();
            return;
        }
        navigateLandingAction(action);
    }

    private String resolveSessionEmail() {
        try {
            String dbEmail = logCursor(TABLE_USER_INFO).get(3);
            if (!GuestSessionHelper.isGuestEmail(dbEmail)) {
                return dbEmail;
            }
        } catch (Exception e) {
            Logger.e(this, TAG, "resolveSessionEmail db: " + e.getMessage());
        }
        FirebaseUser firebaseUser = FirebaseAuth.getInstance().getCurrentUser();
        if (firebaseUser != null && firebaseUser.getEmail() != null) {
            return firebaseUser.getEmail();
        }
        String emailFromPrefs = (String) sharedPreferencesHelperMain.getValue("userEmail", "no_email");
        if (!GuestSessionHelper.isGuestEmail(emailFromPrefs)) {
            return emailFromPrefs;
        }
        return "email";
    }

    private void applyDefaultKyivCityForLanding() {
        LandingCityHelper.applyDefaultKyivCityIfPending(this, sharedPreferencesHelperMain);
        setCityAppbar();
    }

    private void launchCityCheckActivity() {
        Intent intent = new Intent(this, CityCheckActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    private boolean isCitySelectionPending() {
        return LandingCityHelper.isCitySelectionPending(sharedPreferencesHelperMain);
    }

    private void showLandingLanguagePicker() {
        LandingLanguageHelper.showLanguagePicker(this);
    }

    private void navigateLandingAction(@NonNull LandingAction action) {
        switch (action) {
            case ORDER:
            case CALCULATION:
                safeNavigate(R.id.nav_visicom);
                break;
            case LANGUAGE:
                showLandingLanguagePicker();
                break;
            case CITY:
                safeNavigate(R.id.nav_city);
                break;
            case PAYMENT:
                safeNavigate(R.id.nav_card);
                break;
            case OPERATOR:
                callOperatorWithKyivFallback();
                break;
            case DRIVER:
                openDriverScreen();
                break;
            default:
                break;
        }
    }

    private void safeNavigate(int destinationId) {
        if (navController == null) {
            return;
        }
        suppressGuestNavGuard = true;
        navController.navigate(destinationId, null, new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .build());
        suppressGuestNavGuard = false;
    }

    private void callOperatorWithKyivFallback() {
        PhoneCallHelper.callWithFallback(() -> {
            if (isCitySelectionPending()) {
                return normalizeTelUri(Kyiv_City_phone);
            }
            List<String> phones = logCursor(CITY_INFO);
            String phone = phones.size() > 3 ? phones.get(3) : "";
            if (phone == null || phone.trim().isEmpty()) {
                return normalizeTelUri(Kyiv_City_phone);
            }
            return normalizeTelUri(phone);
        });
    }

    private static String normalizeTelUri(String phone) {
        if (phone == null) {
            return "";
        }
        String trimmed = phone.trim();
        if (trimmed.startsWith("tel:")) {
            return trimmed.substring(4);
        }
        return trimmed;
    }

    private boolean isProtectedToolbarItem(int itemId) {
        return itemId == R.id.settings
                || itemId == R.id.weather
                || itemId == R.id.nav_driver
                || itemId == R.id.gps
                || itemId == R.id.inclusiveTransport
                || itemId == R.id.send_email_admin
                || itemId == R.id.send_email
                || itemId == R.id.update
                || itemId == R.id.clearApp
                || itemId == R.id.send_like;
    }

    @Nullable
    private LandingAction mapToolbarItemToLandingAction(int itemId) {
        if (itemId == R.id.settings) {
            return LandingAction.LANGUAGE;
        }
        if (itemId == R.id.nav_driver) {
            return LandingAction.DRIVER;
        }
        return null;
    }

    @Override
    public boolean isLandingLoginRequired() {
        return isGuestSession();
    }

    @Override
    @Nullable
    public String getLandingWelcomeName() {
        if (isGuestSession()) {
            return null;
        }
        String email = resolveSessionEmail();
        if (GuestSessionHelper.isGuestEmail(email)) {
            return null;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return null;
        }
        String local = email.substring(0, at);
        int dot = local.indexOf('.');
        if (dot > 0) {
            local = local.substring(0, dot);
        }
        if (local.isEmpty()) {
            return null;
        }
        return local.substring(0, 1).toUpperCase() + local.substring(1);
    }

    @Override
    public void onLandingLoginRequested() {
        if (isGuestSession()) {
            requestAuthForLandingAction(null);
            return;
        }
        continueLandingAction(LandingAction.ORDER);
    }

    @Override
    public void onLandingProtectedAction(@NonNull LandingAction action) {
        if (action == LandingAction.OPERATOR) {
            callOperatorWithKyivFallback();
            return;
        }
        if (action == LandingAction.DRIVER) {
            openDriverScreen();
            return;
        }
        if (action == LandingAction.LANGUAGE) {
            showLandingLanguagePicker();
            return;
        }
        if (isGuestSession()) {
            requestAuthForLandingAction(action);
            return;
        }
        continueLandingAction(action);
    }

    @Override
    public void onLandingOperatorCall() {
        callOperatorWithKyivFallback();
    }

    @Override
    public void onLandingExitRequested() {
        hideBlockingOverlay();
        finishAffinity();
    }

    private void hideBlockingOverlay() {
        View overlay = findViewById(R.id.overlay_view);
        if (overlay != null) {
            overlay.setVisibility(View.GONE);
            overlay.setOnClickListener(null);
        }
    }

    /** После смены города — экран заказа, без перезапуска приложения и лендинга. */
    public void openVisicomAfterCityChange() {
        if (navController == null) {
            return;
        }
        hideBlockingOverlay();
        suppressGuestNavGuard = true;
        navController.navigate(R.id.nav_visicom, null, new NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setPopUpTo(R.id.nav_visicom, true)
                .build());
        suppressGuestNavGuard = false;
        if (getSupportActionBar() != null) {
            getSupportActionBar().show();
        }
        binding.drawerLayout.setDrawerLockMode(DrawerLayout.LOCK_MODE_UNLOCKED);
    }
}