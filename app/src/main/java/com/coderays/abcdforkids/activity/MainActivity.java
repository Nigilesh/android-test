package com.coderays.abcdforkids.activity;


import static com.coderays.abcdforkids.utils.App.testMap;
import static com.coderays.abcdforkids.utils.CommonUtilities.SERVER_NEW_VERSION_URL;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnPreparedListener;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.MainThread;
import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.splashscreen.SplashScreen;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.preference.PreferenceManager;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.coderays.abcdforkids.AlphabetFrag;
import com.coderays.abcdforkids.MainFragment;
import com.coderays.abcdforkids.MyListFragment;
import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.alarm.AlarmOperation;
import com.coderays.abcdforkids.alphabetBean;
import com.coderays.abcdforkids.donate.CheckPurchase;
import com.coderays.abcdforkids.donate.RestorePurchaseListener;
import com.coderays.abcdforkids.game.GameDashboard;
import com.coderays.abcdforkids.utils.App;
import com.coderays.abcdforkids.utils.AppDetails;
import com.coderays.abcdforkids.utils.GdprHelper;
import com.coderays.abcdforkids.utils.NetworkUtil;
import com.coderays.abcdforkids.utils.SingleTonNetworkRequest;
import com.google.android.gms.tasks.Task;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import kotlinx.coroutines.CoroutineContextKt;
import kotlinx.coroutines.CoroutineScope;

public class MainActivity extends BaseActivity implements OnPreparedListener, MainFragment.OnFragmentInteractionListener, AlphabetFrag.AlphabetInteractionListener, MyListFragment.MyListFragmentListener {

    String POST_NOTIFICATIONS = "android.permission.POST_NOTIFICATIONS";

    private final int POST_NOTIFICATIONS_REQ_CODE = 201;
    private String alphabetJsonData = null;
    private int AppVersionLatestCode;
    private int AppVersionCode;
    private String NETWORK = "OFFLINE";
    private String listType;
    private MediaPlayer mediaPlayer;
    private final int REQUEST_CODE = 100;
    int REQUEST_CODE_UPDATE = 1001;
    private AppUpdateManager appUpdateManager;
    private Task<AppUpdateInfo> appUpdateInfo;
    InstallStateUpdatedListener listener;
    private int setSelectedIndex = 0;
    private ListView homeListView;
    // String ShowBuyBtn;
    private SharedPreferences spref;
    private boolean isPlayPSound;
    private AlertDialog alertDialog;
    private CheckPurchase checkPurchase = null;
    private Context context;
    private String PS_UPDATE_IS_ON = "";
    private String PS_UPDATE_TYPE = "";
    // ObjectHomeCustomList homeCustomList;
    private ActivityResultLauncher<Intent> donateActivityResultLauncher;
    private ActivityResultLauncher<Intent> exitResultLauncher;

    public static final List<String> PremiumList = Arrays.asList("COLORS", "SHAPES", "VEHICLES", "DAYS", "MONTHS", "NUMBERS", "BODYPARTS", "PLACES", "PROFESSIONS", "SOLARSYSTEM", "SIGHTWORDS", "GAMES", "GOODHABITS", "FACTS");


    private static final String TAG = "MainActivity"; // Or whatever your class name is


    @Override
    public void onCreate(Bundle savedInstanceState) {
        appInstallSplashScreen();
        getWindow().getDecorView();
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_wrapper);
        Log.e("TAG", "📌 MainActivity onCreate called");


        HideStatusBar();
        isUnlocked();

        if (getIntent().getBooleanExtra("APPEXIT", false)) {
            finish();
        }

        context = this;

        NETWORK = NetworkUtil.getConnectivityStatusString(this);
        mediaPlayer = new MediaPlayer();
//
        spref = PreferenceManager.getDefaultSharedPreferences(this);
        //ShowBuyBtn=spref.getString("SHOW_BUY_BTN", "Y");


        alphabetJsonData = readJsonData();
        //  BindHomeScreenData();
        BindAlphabetData();

        //     Visibility = 1;

        try {
            AppVersionCode = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
        } catch (NameNotFoundException e) {
            e.printStackTrace();
        }

        if (NETWORK.equalsIgnoreCase("ONLINE")) {
            //GCM SHARED PREFERENCE
            GdprHelper gdprHelper = new GdprHelper(this);
            gdprHelper.initialise();
//            analyticsApp.TrackGoogleAnalytics("DASHBOARD");

        }

        donateActivityResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        try {
                            if (isUnlocked()) {

                                recreate();
                                // this.getWindow().getDecorView().findViewById(android.R.id.content).invalidate();
                                //onResume();
                                Toast.makeText(this, "Now Your Premium Feature is UNLOCKED", Toast.LENGTH_LONG).show();
                            }
                            addMainFragment();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
        );

        exitResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK) {
                        MainActivity.this.finish();
                    }
                }
        );

        /*if (savedInstanceState == null) {
         onNewIntent(getIntent());
         if (getIntent() != null) {

         String section_Id = getIntent().getStringExtra("SECTION_ID");

         Log.e("TAG", "🟢 section_Id: " + section_Id);

         if (section_Id != null && !section_Id.isEmpty() && (!wasLaunchedFromRecents())) {
         GotoSectionFromNotification(section_Id);
         }

         }
         AppVersionUpdateChecker();
         }

         addMainFragment();
         AskNotificationPermission();*/

        /********************************/

        addMainFragment();

        if (savedInstanceState == null) {
            Log.e("MainActivity", "🌀 savedInstanceState is null — fresh launch");
            onNewIntent(getIntent());

            if (getIntent() != null) {
                String section_Id = getIntent().getStringExtra("SECTION_ID"); // ALPHABETS

                if (section_Id != null && !section_Id.isEmpty() && (!wasLaunchedFromRecents())) {
                    Log.e("MainActivity", "✅ SECTION_ID is valid and not launched from recents — navigating to section: " + section_Id);
                    GotoSectionFromNotification(section_Id);
                } else if (wasLaunchedFromRecents()) {
                    Log.e("MainActivity", "⏪ App was launched from recents — skipping notification navigation");
                } else {
                    Log.e("MainActivity", "⚠️ SECTION_ID is null or empty");
                }

            } else {

                Log.e("MainActivity", "⚠️ getIntent() returned null");
            }

            if (NETWORK.equalsIgnoreCase("ONLINE")) {
                AppUpdateRequest();
            }
        } else {
            listType = savedInstanceState.getString("listType", listType);
        }

        /********************************/


        getOnBackPressedDispatcher().addCallback(this, onBackPressedCallback);
        registerAlarm();
        AskNotificationPermission();

    }

    private void appInstallSplashScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            SplashScreen splashScreen = SplashScreen.installSplashScreen(this);
            splashScreen.setKeepOnScreenCondition(new SplashScreen.KeepOnScreenCondition() {
                /**if it returns true is kept the splash screen in visible*/
                @MainThread
                public boolean shouldKeepOnScreen() {
                    return false;
                }
            });
        }
    }

    private void addMainFragment() {

        Log.e(TAG, "addMainFragment Function called");

        // Create a FragmentTransaction to begin the transaction
        /**FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        // Replace the content of the container with the new Fragment
        MainFragment mainfragment = new MainFragment();
        fragmentTransaction.replace(R.id.frag_container, mainfragment)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE);
        // Commit the transaction
        fragmentTransaction.commit();*/

        /**************************/
        Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.frag_container);

        if (currentFragment == null) {
            MainFragment mainFragment = new MainFragment();
            FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frag_container, mainFragment);
            fragmentTransaction.commit();
        } else {
            Log.e(TAG, "Fragment already exists: " + currentFragment.getClass().getSimpleName());
        }
        /**************************/


    }

    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("extras_cleared_out", true);
        outState.putString("listType", listType);
    }

    protected void openDeepLinkingContent() {

        Log.e("TAG", "📞 openDeepLinkingContent function called");
        Intent intent = getIntent();

        if (intent != null) {

            String action = intent.getAction();
            Uri data = intent.getData();

            if (Intent.ACTION_VIEW.equals(action) && data != null) {

                if (data.isHierarchical()) {

                    String uri = this.getIntent().getDataString();
//                    assert uri != null;
                    if (uri.contains("learn")) {
                        try {
                            String contentId = uri.substring(uri.indexOf("learn") + 6);//data.substring(data.lastIndexOf("/") + 1);
                            GotoSectionFromNotification(contentId);
                        } catch (StringIndexOutOfBoundsException e) {
                            e.printStackTrace();
                        }
                    }
                    //}

                }
            }
        }
    }

    protected boolean wasLaunchedFromRecents() {
        return (getIntent().getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) == Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY;
    }

    public void OpenShare() {
        String share_text = spref.getString("APPSHARETEXT", "");

        String referrerString;
        if (share_text.equalsIgnoreCase("")) {
            referrerString = getResources().getString(R.string.app_promo_url);
        } else {
            referrerString = share_text;
        }
        startActivity(new Intent("android.intent.action.SEND").setType("text/plain").putExtra("android.intent.extra.TEXT", referrerString));
    }

    public void getAlphabetPosition(View v) {
        //   Log.e("mainAct","getAlphabetPosition");
        v.getTag();
        Intent intent = new Intent(MainActivity.this, ViewPagerActivity.class);
        intent.putExtra("POSITION", String.valueOf(v.getTag()));
        exitResultLauncher.launch(intent);
    }

    public void alphabetActivity() {

        Log.e("TAG", "📞 alphabetActivity function called ");

        AlphabetFrag alphabetFrag = new AlphabetFrag();

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frag_container, alphabetFrag)
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                .addToBackStack(null) // Add FragmentB to the back stack
                .commit();

        PlaySound("letslearn_alphabets");

    }

    public void homeActivity() {

        Log.e("TAG", "🟢 homeActivity function called");

        if (isPlayPSound) {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.pause();
                }
                mediaPlayer.stop();
            }
        }

        getOnBackPressedDispatcher().onBackPressed();
    }

    public void ObjectListActivity(final String listTypeStr) {
        isUnlocked();

        /*Log.e("ObjectListActivity", "PremiumList: " +PremiumList);
        Log.e("ObjectListActivity", "ISPREMIUM: " +ISPREMIUM);*/

        if (!PremiumList.contains(listTypeStr) || ISPREMIUM) {

            //Visibility = 2;
            ArrayList<HashMap<String, String>> objectArrayList = null;
            listType = listTypeStr;

            if (listType.equalsIgnoreCase("ANIMALS")) {
                objectArrayList = alphabetBean.getAnimalsArrayList();
                PlaySound("letslearn_animals");
            }
            if (listType.equalsIgnoreCase("BIRDS")) {
                objectArrayList = alphabetBean.getBirdsArrayList();
                PlaySound("letslearn_birds");
            }
            if (listType.equalsIgnoreCase("PLACES")) {
                objectArrayList = alphabetBean.getPlacesArrayList();
                PlaySound("letslearn_places");
            }
            if (listType.equalsIgnoreCase("PROFESSIONS")) {
                objectArrayList = alphabetBean.getProfessionArrayList();
                PlaySound("letslearn_profession");
            }
            if (listType.equalsIgnoreCase("VEHICLES")) {
                objectArrayList = alphabetBean.getVehiclesArrayList();
                PlaySound("letslearn_vehicles");
            }
            if (listType.equalsIgnoreCase("COLORS")) {
                objectArrayList = alphabetBean.getColorsArrayList();
                PlaySound("letslearn_colors");
            }
            if (listType.equalsIgnoreCase("SHAPES")) {
                objectArrayList = alphabetBean.getShapesArrayList();
                PlaySound("letslearn_shapes");
            }
            if (listType.equalsIgnoreCase("FRUITS")) {
                objectArrayList = alphabetBean.getFruitsArrayList();
                PlaySound("letslearn_fruits");
            }
            if (listType.equalsIgnoreCase("VEGETABLES")) {
                objectArrayList = alphabetBean.getVegArrayList();
                PlaySound("letslearn_vegetables");
            }
            if (listType.equalsIgnoreCase("SIGHTWORDS")) {
                objectArrayList = alphabetBean.getSightWordsArrayList();
                PlaySound("sightwords");
            }

            if (objectArrayList != null && !objectArrayList.isEmpty()) {
                if (!PremiumList.contains(listTypeStr) || ISPREMIUM) {
                    MyListFragment listFrag = new MyListFragment();

                    Bundle args = new Bundle();
                    args.putSerializable("dataList", objectArrayList);
                    args.putSerializable("listTypeStr", listTypeStr);
                    listFrag.setArguments(args);

                    getSupportFragmentManager().beginTransaction()
                            .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_FADE)
                            .replace(R.id.frag_container, listFrag)
                            .addToBackStack(null)
                            .commit();
                } else {
                    Intent donateIntent = new Intent(getApplicationContext(), DonateActivity.class);
                    donateActivityResultLauncher.launch(donateIntent);
                }
            }

        } else {
            Intent donateIntent = new Intent(getApplicationContext(), DonateActivity.class);
            donateActivityResultLauncher.launch(donateIntent);
        }
    }

    OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {

            Log.e("TAG", "handleOnBackPressed function called ");

            if (mediaPlayer != null) {
                mediaPlayer.stop();
            }

            Log.e("TAG", "🟢 getBackStackEntryCount " + getSupportFragmentManager().getBackStackEntryCount());

            if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getSupportFragmentManager().popBackStack(); // Pop the back stack
            } else {
                AppCloseDialogPopUp();
            }


        }
    };

    public void OpenSetting() {
        Intent intent = new Intent(MainActivity.this, SettingsDashboard.class);
        startActivity(intent);
    }

    public void BindAlphabetData() {

        if (alphabetJsonData != null) {
            try {
                JSONObject jsonObject = new JSONObject(alphabetJsonData);



                JSONObject alphabetObj = jsonObject.getJSONObject("alphabets");
                alphabetBean.setAlphabetList(alphabetObj);

                JSONObject vehiclesObj = jsonObject.getJSONObject("vehicles");
                JSONObject animalsObj = jsonObject.getJSONObject("animals");
                JSONObject colorsObj = jsonObject.getJSONObject("colors");
                JSONObject shapesObj = jsonObject.getJSONObject("shapes");
                JSONObject fruitsObj = jsonObject.getJSONObject("fruits");
                JSONObject vegObj = jsonObject.getJSONObject("vegetables");
                JSONObject monthsObj = jsonObject.getJSONObject("months");
                JSONObject daysObj = jsonObject.getJSONObject("days");
                JSONObject numbersObj = jsonObject.getJSONObject("numbers");
                JSONObject sightWordsObj = jsonObject.getJSONObject("sightwords");

                JSONObject bodyPartsObj = jsonObject.getJSONObject("bodyparts");
                JSONObject solarSystemObj = jsonObject.getJSONObject("solarsystem");

                JSONObject factsPartsObj = jsonObject.getJSONObject("facts");
                JSONObject habitsSystemObj = jsonObject.getJSONObject("goodhabits");

                JSONObject birdsObj = jsonObject.getJSONObject("birds");
                JSONObject placesObj = jsonObject.getJSONObject("places");
                JSONObject professionObj = jsonObject.getJSONObject("pros");


                ArrayList<HashMap<String, String>> vehiclesArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> animalsArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> shapesArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> colorsArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> fruitsArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> vegArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> monthsArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> daysArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> numbersArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> sightWordsArrayList = new ArrayList<>();

                ArrayList<HashMap<String, String>> bodyPartsArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> solarSystemArrayList = new ArrayList<>();

                ArrayList<HashMap<String, String>> factsArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> habitsArrayList = new ArrayList<>();

                ArrayList<HashMap<String, String>> birdsArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> placesArrayList = new ArrayList<>();
                ArrayList<HashMap<String, String>> professionsArrayList = new ArrayList<>();


                JSONArray vehiclesArray = vehiclesObj.getJSONArray("assets");
                JSONArray animalsArray = animalsObj.getJSONArray("assets");
                JSONArray shapesArray = shapesObj.getJSONArray("assets");
                JSONArray colorsArray = colorsObj.getJSONArray("assets");
                JSONArray fruitsArray = fruitsObj.getJSONArray("assets");
                JSONArray vegArray = vegObj.getJSONArray("assets");
                JSONArray monthsArray = monthsObj.getJSONArray("assets");
                JSONArray daysArray = daysObj.getJSONArray("assets");
                JSONArray numbersArray = numbersObj.getJSONArray("assets");
                JSONArray sightWordsArray = sightWordsObj.getJSONArray("assets");

                JSONArray bodyPartsArray = bodyPartsObj.getJSONArray("assets");
                JSONArray solarSystemArray = solarSystemObj.getJSONArray("assets");

                JSONArray factsArray = factsPartsObj.getJSONArray("assets");
                JSONArray habitsArray = habitsSystemObj.getJSONArray("assets");

                JSONArray birdsArray = birdsObj.getJSONArray("assets");
                JSONArray placesArray = placesObj.getJSONArray("assets");
                JSONArray professionArray = professionObj.getJSONArray("assets");


                int vehiclesArrayLen = vehiclesArray.length();
                int animalsArrayLen = animalsArray.length();
                int shapesArrayLen = shapesArray.length();
                int colorsArrayLen = colorsArray.length();
                int fruitsArrayLen = fruitsArray.length();
                int vegArrayLen = vegArray.length();
                int monthsArrayLen = monthsArray.length();
                int daysArrayLen = daysArray.length();
                int numbersArrayLen = numbersArray.length();
                int sightWordsArrayLen = sightWordsArray.length();

                int bodyPartsArrayLen = bodyPartsArray.length();
                int solarSystemArrayLen = solarSystemArray.length();

                int factsArrayLen = factsArray.length();
                int habitsArrayLen = habitsArray.length();

                int birdsArrayLen = birdsArray.length();
                int placesArrayLen = placesArray.length();
                int professionArrayLen = professionArray.length();

                if (vehiclesArrayLen != 0) {
                    for (int i = 0; i < vehiclesArrayLen; i++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject vehiclesValue = vehiclesArray.getJSONObject(i);
                        map.put("word", vehiclesValue.get("word").toString());
                        map.put("image", vehiclesValue.get("img").toString());
                        map.put("sound", vehiclesValue.get("sound").toString());
                        map.put("index", vehiclesValue.get("index").toString());
                        vehiclesArrayList.add(map);
                    }
                    alphabetBean.setvehiclesArrayList(vehiclesArrayList);
                }
                if (animalsArrayLen != 0) {
                    for (int j = 0; j < animalsArrayLen; j++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject animalsValue = animalsArray.getJSONObject(j);
                        map.put("word", animalsValue.get("word").toString());
                        map.put("image", animalsValue.get("img").toString());
                        map.put("sound", animalsValue.get("sound").toString());
                        map.put("index", animalsValue.get("index").toString());
                        animalsArrayList.add(map);
                    }
                    alphabetBean.setanimalsArrayList(animalsArrayList);
                }
                if (shapesArrayLen != 0) {
                    for (int k = 0; k < shapesArrayLen; k++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject shapesValue = shapesArray.getJSONObject(k);
                        map.put("word", shapesValue.get("word").toString());
                        map.put("image", shapesValue.get("img").toString());
                        map.put("sound", shapesValue.get("sound").toString());
                        map.put("index", shapesValue.get("index").toString());
                        shapesArrayList.add(map);
                    }
                    alphabetBean.setshapesArrayList(shapesArrayList);
                }
                if (colorsArrayLen != 0) {
                    for (int l = 0; l < colorsArrayLen; l++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject colorsValue = colorsArray.getJSONObject(l);
                        map.put("word", colorsValue.get("word").toString());
                        map.put("image", colorsValue.get("img").toString());
                        map.put("sound", colorsValue.get("sound").toString());
                        map.put("index", colorsValue.get("index").toString());
                        colorsArrayList.add(map);
                    }
                    alphabetBean.setcolorsArrayList(colorsArrayList);
                }
                if (fruitsArrayLen != 0) {
                    for (int m = 0; m < fruitsArrayLen; m++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject fruitsValue = fruitsArray.getJSONObject(m);
                        map.put("word", fruitsValue.get("word").toString());
                        map.put("image", fruitsValue.get("img").toString());
                        map.put("sound", fruitsValue.get("sound").toString());
                        map.put("index", fruitsValue.get("index").toString());
                        fruitsArrayList.add(map);
                    }
                    alphabetBean.setfruitsArrayList(fruitsArrayList);
                }
                if (vegArrayLen != 0) {
                    for (int n = 0; n < vegArrayLen; n++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject vegValue = vegArray.getJSONObject(n);
                        map.put("word", vegValue.get("word").toString());
                        map.put("image", vegValue.get("img").toString());
                        map.put("sound", vegValue.get("sound").toString());
                        map.put("index", vegValue.get("index").toString());
                        vegArrayList.add(map);
                    }
                    alphabetBean.setvegArrayList(vegArrayList);
                }
                if (monthsArrayLen != 0) {
                    for (int o = 0; o < monthsArrayLen; o++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject monthsValue = monthsArray.getJSONObject(o);
                        map.put("word", monthsValue.get("word").toString());
                        map.put("image", monthsValue.get("img").toString());
                        map.put("sound", monthsValue.get("sound").toString());
                        map.put("index", monthsValue.get("index").toString());
                        monthsArrayList.add(map);
                    }
                    alphabetBean.setmonthsArrayList(monthsArrayList);
                }
                if (daysArrayLen != 0) {
                    for (int p = 0; p < daysArrayLen; p++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject daysValue = daysArray.getJSONObject(p);
                        map.put("word", daysValue.get("word").toString());
                        map.put("image", daysValue.get("img").toString());
                        map.put("sound", daysValue.get("sound").toString());
                        map.put("index", daysValue.get("index").toString());
                        daysArrayList.add(map);
                    }
                    alphabetBean.setdaysArrayList(daysArrayList);
                }
                if (numbersArrayLen != 0) {
                    for (int q = 0; q < numbersArrayLen; q++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject numbersValue = numbersArray.getJSONObject(q);
                        map.put("word", numbersValue.get("word").toString());
                        map.put("image", numbersValue.get("img").toString());
                        map.put("sound", numbersValue.get("sound").toString());
                        map.put("index", numbersValue.get("index").toString());
                        numbersArrayList.add(map);
                    }
                    alphabetBean.setnumbersArrayList(numbersArrayList);
                }
                if (sightWordsArrayLen != 0) {
                    for (int r = 0; r < sightWordsArrayLen; r++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject sightWordsValue = sightWordsArray.getJSONObject(r);
                        map.put("word", sightWordsValue.get("word").toString());
                        map.put("sound", sightWordsValue.get("sound").toString());
                        map.put("index", sightWordsValue.get("index").toString());
                        sightWordsArrayList.add(map);
                    }
                    alphabetBean.setSightWordsArrayList(sightWordsArrayList);
                }
                if (bodyPartsArrayLen != 0) {
                    for (int s = 0; s < bodyPartsArrayLen; s++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject bodyPartsValue = bodyPartsArray.getJSONObject(s);
                        map.put("word", bodyPartsValue.get("word").toString());
                        map.put("image", bodyPartsValue.get("img").toString());
                        map.put("sound", bodyPartsValue.get("sound").toString());
                        map.put("index", bodyPartsValue.get("index").toString());
                        bodyPartsArrayList.add(map);
                    }
                    alphabetBean.setBodyPartsArrayList(bodyPartsArrayList);
                }

                if (solarSystemArrayLen != 0) {
                    for (int t = 0; t < solarSystemArrayLen; t++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject solarSystemValue = solarSystemArray.getJSONObject(t);
                        map.put("word", solarSystemValue.get("word").toString());
                        map.put("image", solarSystemValue.get("img").toString());
                        map.put("sound", solarSystemValue.get("sound").toString());
                        map.put("index", solarSystemValue.get("index").toString());
                        solarSystemArrayList.add(map);
                    }
                    alphabetBean.setSolarSystemArrayList(solarSystemArrayList);
                }

                if (factsArrayLen != 0) {
                    for (int u = 0; u < factsArrayLen; u++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject factsValue = factsArray.getJSONObject(u);
                        map.put("word", factsValue.get("word").toString());
                        map.put("image", factsValue.get("img").toString());
                        map.put("sound", factsValue.get("sound").toString());
                        map.put("index", factsValue.get("index").toString());
                        factsArrayList.add(map);
                    }
                    alphabetBean.setFactsArrayList(factsArrayList);
                }
                if (habitsArrayLen != 0) {
                    for (int v = 0; v < habitsArrayLen; v++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject habitsValue = habitsArray.getJSONObject(v);
                        map.put("word", habitsValue.get("word").toString());
                        map.put("image", habitsValue.get("img").toString());
                        map.put("sound", habitsValue.get("sound").toString());
                        map.put("index", habitsValue.get("index").toString());
                        habitsArrayList.add(map);
                    }
                    alphabetBean.setHabitsArrayList(habitsArrayList);
                }

                if (birdsArrayLen != 0) {
                    for (int v = 0; v < birdsArrayLen; v++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject birdsValue = birdsArray.getJSONObject(v);
                        map.put("word", birdsValue.get("word").toString());
                        map.put("image", birdsValue.get("img").toString());
                        map.put("sound", birdsValue.get("sound").toString());
                        map.put("index", birdsValue.get("index").toString());
                        birdsArrayList.add(map);
                    }
                    alphabetBean.setBirdsArrayList(birdsArrayList);
                }

                if (placesArrayLen != 0) {
                    for (int v = 0; v < placesArrayLen; v++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject placesValue = placesArray.getJSONObject(v);
                        map.put("word", placesValue.get("word").toString());
                        map.put("image", placesValue.get("img").toString());
                        map.put("sound", placesValue.get("sound").toString());
                        map.put("index", placesValue.get("index").toString());
                        placesArrayList.add(map);
                    }
                    alphabetBean.setPlacesArrayList(placesArrayList);
                }
                if (professionArrayLen != 0) {
                    for (int v = 0; v < professionArrayLen; v++) {
                        HashMap<String, String> map = new HashMap<>();
                        JSONObject professionValue = professionArray.getJSONObject(v);
                        map.put("word", professionValue.get("word").toString());
                        map.put("image", professionValue.get("img").toString());
                        map.put("sound", professionValue.get("sound").toString());
                        map.put("index", professionValue.get("index").toString());
                        professionsArrayList.add(map);
                    }
                    alphabetBean.setProfessionArrayList(professionsArrayList);
                }


            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

    }

    public String readJsonData() {
        String jsonString;

        StringBuilder bufferObj = new StringBuilder();
        BufferedReader bufferReader = null;

        try {
            String readJSON = "alphabet.json";
            bufferReader = new BufferedReader(new InputStreamReader(getAssets().open(readJSON)));
            String temp;
            while ((temp = bufferReader.readLine()) != null)
                bufferObj.append(temp);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            try {
                Objects.requireNonNull(bufferReader).close(); // stop reading
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        jsonString = bufferObj.toString();
        return jsonString;
    }

    public void AppVersionUpdateChecker() {
        if (NETWORK.equalsIgnoreCase("ONLINE")) {
            Log.e("MainActivity", "🌐 Network is ONLINE — calling AppUpdateRequest");
            AppUpdateRequest();
        } else {
            Log.e("MainActivity", "📴 Network is OFFLINE — skipping AppUpdateRequest");
        }
    }

    private void FlexibleUpdateCompleteListener() {

        if (appUpdateInfo != null) {
            appUpdateManager.getAppUpdateInfo().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    AppUpdateInfo appUpdateInfo = task.getResult();
                    if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                        popupSnackBarForCompleteUpdate();
                    }
                }
            });
        }
    }

    private void ImmediateUpdateCompleteListener() {

        if (appUpdateInfo != null) {

            appUpdateManager.getAppUpdateInfo().addOnCompleteListener(task -> {

                if (task.isSuccessful()) {
                    AppUpdateInfo appUpdateInfo = task.getResult();

                    if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                        try {
                            appUpdateManager.startUpdateFlowForResult(appUpdateInfo, AppUpdateType.IMMEDIATE, MainActivity.this, REQUEST_CODE);
                        } catch (IntentSender.SendIntentException e) {
                            e.printStackTrace();
//                            Log.e("AppUpdate", "Update failed: " + e.getMessage());
                        }
                    }
                }
            });


        }
    }

    public void AppUpdateRequest() {

        Log.e(TAG, "📞 AppUpdateRequest Function is called");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, SERVER_NEW_VERSION_URL,

                response -> {
                    //  Log.e("php response",response);

                    if (response != null) {
                        try {

                            JSONObject jsonObj = new JSONObject(response);

//                            Log.e("TAG", "JSONObject: " + jsonObj);

                            JSONObject app_config = jsonObj.getJSONObject("app_config");
                            AppVersionLatestCode = app_config.getInt("APP_CURRENT_VERSION");
                            String share_text = app_config.getString("shareText");
                            SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(MainActivity.this);
                            SharedPreferences.Editor editor = pref.edit();
                            if (!share_text.equalsIgnoreCase("")) {
                                editor.putString("APPSHARETEXT", share_text);
                            } else {
                                editor.putString("APPSHARETEXT", getResources().getString(R.string.app_promo_url));
                            }
                            editor.putString("appInstallId", app_config.getString("appInstallId"));
                            editor.putString("PS_UPDATE_IS_ON", app_config.getString("PS_UPDATE_IS_ON"));
                            editor.putString("PS_UPDATE_TYPE", app_config.getString("PS_UPDATE_TYPE"));
                            //  editor.putString("ADSETTINGS", app_config.getString("ADSETTINGS"));
                            editor.apply();


                            /*String installId = spref.getString("appInstallId", "0");
                            Log.e(TAG, "📲 appInstallId: " + installId);*/

                            PS_UPDATE_IS_ON = pref.getString("PS_UPDATE_IS_ON", "N");
                            PS_UPDATE_TYPE = pref.getString("PS_UPDATE_TYPE", "F");

//                            Log.e("PS_UPDATE_TYPE", "PS_UPDATE_TYPE: " + PS_UPDATE_TYPE);

                            if (PS_UPDATE_IS_ON.equalsIgnoreCase("Y") && Build.VERSION.SDK_INT >= 21) {
                                try {
                                    if (PS_UPDATE_TYPE.equalsIgnoreCase("M")) {

                                        ImmediateUpdate();
                                    } else {
                                        FlexibleUpdate();
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            } else if (AppVersionCode < AppVersionLatestCode) {
                                Intent update_intent = new Intent(MainActivity.this, UpdateActivity.class);
                                startActivity(update_intent);
                                //showAppUpdateDialog(content);
                            }

                            if (!spref.getString("appInstallId", "0").equalsIgnoreCase("0")) {
                                Activity activity = (Activity) context;

                                if (activity != null && !activity.isFinishing()) {
                                    checkPurchase = new CheckPurchase(MainActivity.this);
                                    checkPurchase.InitPurchaseValidation();
                                    checkPurchase.RestorePurchaseListener(new RestorePurchaseListener() {
                                        @Override
                                        public void RestorePurchaseSuccess() {
                                            if (!isFinishing()) {
                                                isUnlocked();
                                            }
                                        }

                                        @Override
                                        public void RestorePurchaseFailure() {

                                        }

                                        @Override
                                        public void RestorePurchaseError() {

                                        }

                                        @Override
                                        public void restoreNoItemAvailable() {

                                        }
                                    });
                                }
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                error -> {

                }) {
            @Override
            protected Map<String, String> getParams() {
                // Log.e("endIndex ",String.valueOf(endIndex));
                AppDetails appDetails = new AppDetails(MainActivity.this);
                Map<String, String> params = new HashMap<>();

                params.put("appDetails", appDetails.getAppDetails());
                // Log.e("php request",String.valueOf(params));
                return params;
            }
        };
        stringRequest.setRetryPolicy(new DefaultRetryPolicy(0, DefaultRetryPolicy.DEFAULT_MAX_RETRIES, DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        SingleTonNetworkRequest.getInstance(this).addToRequestQueue(stringRequest);
    }

    private void FlexibleUpdate() {


        appUpdateManager = AppUpdateManagerFactory.create(this);

        appUpdateInfo = appUpdateManager.getAppUpdateInfo();


        listener = installState -> {
            if (installState.installStatus() == InstallStatus.DOWNLOADED) {
                popupSnackBarForCompleteUpdate();
                appUpdateManager.unregisterListener(listener);
            }
        };

        appUpdateManager.registerListener(listener);

        appUpdateInfo.addOnSuccessListener(appUpdateInfo -> {

            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {
                try {
                    appUpdateManager.startUpdateFlowForResult(appUpdateInfo, AppUpdateType.FLEXIBLE, MainActivity.this, REQUEST_CODE_UPDATE);
                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                }
            }
        });

    }

    private void popupSnackBarForCompleteUpdate() {

        try {
            Snackbar snackbar = Snackbar.make(findViewById(android.R.id.content), "An update has just been downloaded.", Snackbar.LENGTH_LONG);
            snackbar.setAction("RESTART", view -> appUpdateManager.completeUpdate());
            snackbar.show();
        } catch (Exception e) {
        }

    }

    private void ImmediateUpdate() {


        appUpdateManager = AppUpdateManagerFactory.create(this);

        appUpdateInfo = appUpdateManager.getAppUpdateInfo();

        appUpdateInfo.addOnSuccessListener(appUpdateInfo -> {


            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE) {

                try {
                    appUpdateManager.startUpdateFlowForResult(
                            appUpdateInfo,
                            AppUpdateType.IMMEDIATE,
                            MainActivity.this,
                            REQUEST_CODE_UPDATE
                    );

                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                }
            }


            if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                // Request the update.
                try {
                    appUpdateManager.startUpdateFlowForResult(appUpdateInfo, AppUpdateType.IMMEDIATE, MainActivity.this, REQUEST_CODE_UPDATE);
                } catch (IntentSender.SendIntentException e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public void PlaySound(String sound) {

        isPlayPSound = spref.getBoolean("ALPHABET_PRONOUNCATION_SOUND", true);
//			Log.e("APPSOUND", String.valueOf(isPlayPSound));
        if (isPlayPSound) {
            try {
                if (mediaPlayer != null) {
                    mediaPlayer.reset();
                }
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build();
                mediaPlayer.setAudioAttributes(audioAttributes);
                // Objects.requireNonNull(mediaPlayer).setAudioStreamType(AudioManager.STREAM_MUSIC);
                int audioResourceId = getApplicationContext().getResources().getIdentifier("raw/" + sound, null, MainActivity.this.getPackageName());

                AssetFileDescriptor afd = getApplicationContext().getResources().openRawResourceFd(audioResourceId);

                mediaPlayer.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
                mediaPlayer.setOnPreparedListener(this);
                mediaPlayer.prepareAsync();
                afd.close();
            } catch (IllegalArgumentException e) {
                e.printStackTrace();
            } catch (SecurityException e) {
                e.printStackTrace();
            } catch (IllegalStateException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void registerAlarm() {

//        Log.e("MainActivity","AlarmReceived");
        AlarmOperation alarmOperation = new AlarmOperation(this);
        alarmOperation.ResetAlarm();
    }

  /*  @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        if (Visibility == 1) {
            if (keyCode == KeyEvent.KEYCODE_BACK) {
                AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
                alertDialogBuilder.setTitle("ABCD for kids - Cartoon Pack"); // set title
                alertDialogBuilder.setIcon(R.mipmap.ic_launcher);
                // set dialog message
                alertDialogBuilder
                        .setMessage("Do you want to close this app?")
                        .setCancelable(false)
                        .setPositiveButton("Yes", (dialog, id) -> {
                            // if this button is clicked, close
                            // current activity
                            MainActivity.this.finish();
                        })
                        .setNeutralButton("Rate Us", (dialogInterface, i) -> startActivity(new Intent("android.intent.action.VIEW").setData(Uri.parse("market://details?id=" + getApplicationContext().getPackageName()))))
                        .setNegativeButton("No", (dialog, id) -> dialog.cancel());
                alertDialog = alertDialogBuilder.create();
                alertDialog.show();
                Button pbutton = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
                pbutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
                Button nbutton = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
                nbutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
                Button neubutton = alertDialog.getButton(DialogInterface.BUTTON_NEUTRAL);
                neubutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
            }
        }
        return super.onKeyDown(keyCode, event);
    }*/

    public void AppCloseDialogPopUp() {

        androidx.appcompat.app.AlertDialog.Builder alertDialogBuilder = new androidx.appcompat.app.AlertDialog.Builder(this);
        alertDialogBuilder.setTitle(getResources().getString(R.string.app_name)); // set title
        alertDialogBuilder.setIcon(R.mipmap.ic_launcher);

        // set dialog message
        alertDialogBuilder
                .setMessage("Do you want to close this app?")
                .setCancelable(false)
                .setPositiveButton("Yes", (dialog, id) -> {
                    // if this button is clicked, close
                    // current activity
                    MainActivity.this.finish();
                })
                .setNeutralButton("Rate Us", (dialogInterface, i) -> {
                    try {
                        startActivity(new Intent("android.intent.action.VIEW").setData(Uri.parse("market://details?id=" + getApplicationContext().getPackageName())));
                    } catch (ActivityNotFoundException ignored) {
                        ignored.printStackTrace();
                    }
                })
                .setNegativeButton("No", (dialog, id) -> {
                    // if this button is clicked, just close
                    // the dialog box and do nothing
                    dialog.cancel();
                });
        androidx.appcompat.app.AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();
        Button pbutton = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
        pbutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
        Button nbutton = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        nbutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
        Button neubutton = alertDialog.getButton(DialogInterface.BUTTON_NEUTRAL);
        neubutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
    }

    private void showDonateInfoDialog() {
        androidx.appcompat.app.AlertDialog.Builder alertDialogBuilder = new androidx.appcompat.app.AlertDialog.Builder(this);
        alertDialogBuilder.setTitle("Child Lock");
        alertDialogBuilder.setIcon(R.mipmap.ic_launcher);
        // set dialog message
        alertDialogBuilder
                .setMessage("Long press to see the BUY PRO screen.")
                .setCancelable(false)
                .setNegativeButton("Ok", (dialog, id) -> dialog.cancel());
        androidx.appcompat.app.AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.show();
        Button nbutton = alertDialog.getButton(DialogInterface.BUTTON_NEGATIVE);
        nbutton.setTextColor(ContextCompat.getColor(this, R.color.colorPrimaryDark));
    }

    @Override
    public void onPrepared(MediaPlayer player) {
        player.start();
    }

    public void GotoSectionFromNotification(String categoryTagStr) {

        Log.e("TAG", "📞 GotoSectionFromNotification Function Called ");

        if (App.getCurrentActivity() != null) {
            for (Map.Entry<Integer, Activity> entry : App.getCurrentActivity().entrySet()) {
                if (entry.getValue() != null) {
                    entry.getValue().finish();
                }
            }
        }

       /* if (Visibility == 2) {
            setContentView(R.layout.activity_main);
            Visibility = 1;
            //BindHomeScreenData();
        }*/


        Log.e("TAG", "😺 categoryTagStr: " + categoryTagStr);

        if (!PremiumList.contains(categoryTagStr) || ISPREMIUM) {

            Log.e("TAG", "🫡 categoryTagStr: " + categoryTagStr + " isPremium");

            if (categoryTagStr.equalsIgnoreCase("ALPHABETS")) {
                alphabetActivity();
            } else if (categoryTagStr.equalsIgnoreCase("GAMES")) {
                Intent intent = new Intent(MainActivity.this, GameDashboard.class);
                startActivity(intent);
            } else if (
                    categoryTagStr.equalsIgnoreCase("MONTHS") ||
                            categoryTagStr.equalsIgnoreCase("DAYS") ||
                            categoryTagStr.equalsIgnoreCase("NUMBERS") ||
                            categoryTagStr.equalsIgnoreCase("BODYPARTS") ||
                            categoryTagStr.equalsIgnoreCase("SOLARSYSTEM") ||
                            categoryTagStr.equalsIgnoreCase("GOODHABITS") ||
                            categoryTagStr.equalsIgnoreCase("FACTS")) {

                Intent intent = new Intent(MainActivity.this, ViewPagerObjectActivity.class);
                intent.putExtra("LIST_TYPE", categoryTagStr);
                intent.putExtra("POSITION", "0");
                exitResultLauncher.launch(intent);

            } else if (categoryTagStr.equalsIgnoreCase("ANIMALS") ||
                    categoryTagStr.equalsIgnoreCase("BIRDS") ||
                    categoryTagStr.equalsIgnoreCase("FRUITS") ||
                    categoryTagStr.equalsIgnoreCase("VEGETABLES") ||
                    categoryTagStr.equalsIgnoreCase("COLORS") ||
                    categoryTagStr.equalsIgnoreCase("PLACES") ||
                    categoryTagStr.equalsIgnoreCase("SHAPES") ||
                    categoryTagStr.equalsIgnoreCase("VEHICLES") ||
                    categoryTagStr.equalsIgnoreCase("SIGHTWORDS") ||
                    categoryTagStr.equalsIgnoreCase("PROFESSIONS")

            ) {
                ObjectListActivity(categoryTagStr);
            } else if (categoryTagStr.equalsIgnoreCase("DONATEACTIVITY")) {
                Intent intent = new Intent(MainActivity.this, DonateActivity.class);
                donateActivityResultLauncher.launch(intent);
            }
        } else {

            Log.e("TAG", "🟢 categoryTagStr: " + categoryTagStr + " is not Premium");

            Intent intent = new Intent(MainActivity.this, DonateActivity.class);
            donateActivityResultLauncher.launch(intent);
        }
    }

    /**
     * The main purpose of onNewIntent is to handle new intents in an already running activity without creating a new instance of it.
     */

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        this.setIntent(intent);

        Log.e("TAG", "📞 onNewIntent function called");

        openDeepLinkingContent();
    }

    @Override
    protected void onPause() {
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        mediaPlayer.setOnPreparedListener(this);


        spref = PreferenceManager.getDefaultSharedPreferences(this);
        PS_UPDATE_IS_ON = spref.getString("PS_UPDATE_IS_ON", "N");
        PS_UPDATE_TYPE = spref.getString("PS_UPDATE_TYPE", "F");


        if (PS_UPDATE_IS_ON.equalsIgnoreCase("Y") && Build.VERSION.SDK_INT >= 21) {
            try {
                if (PS_UPDATE_TYPE.equalsIgnoreCase("M")) {
                    ImmediateUpdateCompleteListener();
                } else {
                    FlexibleUpdateCompleteListener();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

    }

    public void HideStatusBar() {
//        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        if (Build.VERSION.SDK_INT < 34) {
            this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (alertDialog != null) {
            alertDialog.dismiss();
            alertDialog = null;
        }
        if (isPlayPSound) {
            if (mediaPlayer != null) {

                mediaPlayer.stop();
                mediaPlayer.reset();
                mediaPlayer.release();
            }
            mediaPlayer = null;
        }
        if (checkPurchase != null) {
            checkPurchase.ClearPurchaseListener();
        }

        if (testMap != null) {
            testMap.clear();
        }

    }

    @Override
    public void onFragmentInteraction(String data) {
        try {
            if (data.equalsIgnoreCase("DonateActivity")) {
                Intent donateIntent = new Intent(this, DonateActivity.class);
                donateActivityResultLauncher.launch(donateIntent);
            } else if (data.equalsIgnoreCase("alphabetActivity")) {
                alphabetActivity();
            } else if (data.equalsIgnoreCase("OpenShare")) {
                OpenShare();
            } else if (data.equalsIgnoreCase("Opensetting")) {
                OpenSetting();
            } else if (data.equalsIgnoreCase("showDonateInfoDialog")) {
                showDonateInfoDialog();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void ViewPagerObjectActivityInteraction(String categoryTagStr) {

        try {
            Intent intent = new Intent(this, ViewPagerObjectActivity.class);
            intent.putExtra("LIST_TYPE", categoryTagStr);
            intent.putExtra("POSITION", "0");
            exitResultLauncher.launch(intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void ObjectListActivityInteraction(String categoryTagStr) {

        try {
            ObjectListActivity(categoryTagStr);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onAlphabetInteraction(View view) {

        try {
            getAlphabetPosition(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void homeActivityInteraction() {
        try {
            homeActivity();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public void MyListFragmentInteraction(View view, String listTypeStr) {
        if (!PremiumList.contains(listTypeStr) || ISPREMIUM) {
            TextView objectnameTextView = view.findViewById(R.id.objectname);
            Intent intent = new Intent(MainActivity.this, ViewPagerObjectActivity.class);
            intent.putExtra("LIST_TYPE", listType);
            intent.putExtra("POSITION", objectnameTextView.getTag().toString());
            exitResultLauncher.launch(intent);
        } else {
            Intent donateIntent = new Intent(getApplicationContext(), DonateActivity.class);
            donateActivityResultLauncher.launch(donateIntent);
        }
    }

    public void AskNotificationPermission() {
        //  Log.e("notification check ", String.valueOf(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !shouldShowRequestPermissionRationale(POST_NOTIFICATIONS)));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !shouldShowRequestPermissionRationale(POST_NOTIFICATIONS)) {
            ActivityCompat.requestPermissions(this, new String[]{POST_NOTIFICATIONS}, POST_NOTIFICATIONS_REQ_CODE);
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !NotificationManagerCompat.from(this).areNotificationsEnabled()) {

            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        try {
            if (requestCode == POST_NOTIFICATIONS_REQ_CODE && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}