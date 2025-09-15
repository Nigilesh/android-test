package com.coderays.abcdforkids.activity;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.core.app.NotificationManagerCompat;
import androidx.preference.PreferenceManager;

import android.util.Log;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.RelativeLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.donate.CheckPurchase;
import com.coderays.abcdforkids.donate.RestorePurchaseListener;
import com.coderays.abcdforkids.utils.App;
import com.coderays.abcdforkids.utils.AppDetails;
import com.coderays.abcdforkids.utils.NetworkUtil;

import java.util.List;
import java.util.Objects;

/**
 * Created by coderays on 8/31/2015.
 */
public class SettingsDashboard extends AppCompatActivity {

    private boolean SHOW_ALPHABET_TEMP;
    private boolean SHOW_WORD_TEMP;
    private SharedPreferences spref;

    public boolean ISPREMIUM;
    private String NETWORK = "OFFLINE";
    private CheckPurchase checkPurchase = null;
    private Context context;

    String TAG = "SettingsDashboard";

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HideStatusBar();
        setContentView(R.layout.settings_dashboard);
        context = this;
        Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
        App.setCurrentActivity(0, this);
        spref = PreferenceManager.getDefaultSharedPreferences(this);
        SHOW_ALPHABET_TEMP = spref.getBoolean("SHOW_ALPHABET_LETTER", true);
        SHOW_WORD_TEMP = spref.getBoolean("SHOW_WORDS", true);

        RelativeLayout settings = findViewById(R.id.opensettings);
        settings.setOnClickListener(v -> OpenSettings());

        RelativeLayout rateus = findViewById(R.id.openrateus);
        RelativeLayout feedback = findViewById(R.id.openfeedback);
        RelativeLayout shareapp = findViewById(R.id.shareapp);
        RelativeLayout privacypolicy = findViewById(R.id.openprivacypolicy);
        RelativeLayout restorePurchase = findViewById(R.id.restorePurchase);


        rateus.setOnClickListener(v -> OpenRateUs());
        feedback.setOnClickListener(v -> OpenFeedback());
        shareapp.setOnClickListener(v -> ShareApp());
        privacypolicy.setOnClickListener(v -> OpenPrivacyPolicy());
        restorePurchase.setOnClickListener(v -> {
            Log.e("SettingsDashboard", "👆🏻 restorePurchase is click");
            settingsRestorePurchase();
        });


        getOnBackPressedDispatcher().addCallback(this, onBackPressedCallback);
    }


    public void settingsRestorePurchase() {

        Log.e(TAG, "📞 settingsRestorePurchase is called ");

        spref = PreferenceManager.getDefaultSharedPreferences(this);
        NETWORK = NetworkUtil.getConnectivityStatusString(this);
        Log.e(TAG, "📡 Network Status: " + NETWORK);

        ISPREMIUM = spref.getBoolean("IS_PREMIUM", false);
        Log.e(TAG, "🦁 ISPREMIUM: " + ISPREMIUM);


        if (NETWORK.equalsIgnoreCase("ONLINE")) {

            String installId = spref.getString("appInstallId", "0");
            Log.e(TAG, "📲 appInstallId: " + installId);

//            if (!installId.equalsIgnoreCase("0")) {
            if (true) {

                boolean isCurrentActivityRunning = !this.isFinishing();
                Log.e(TAG, "🏃 isCurrentActivityRunning: " + isCurrentActivityRunning);

                if (isCurrentActivityRunning) {
                    Log.e(TAG, "✅ Starting CheckPurchase and setting listener");

                    checkPurchase = new CheckPurchase(SettingsDashboard.this);

                    Log.e(TAG, "🚀 Calling restorePurchaseValidation()");
                    checkPurchase.restorePurchaseValidation();

                    checkPurchase.RestorePurchaseListener(
                            new RestorePurchaseListener() {

                                @Override
                                public void RestorePurchaseSuccess() {
                                    Log.e(TAG, "✅ RestorePurchaseSuccess called");

                                    runOnUiThread(() -> Toast.makeText(getApplicationContext(), "Restore Successfully", Toast.LENGTH_SHORT).show());
                                    if (!SettingsDashboard.this.isFinishing()) {
                                        PackageManager packageManager = getPackageManager();
                                        Intent intent = packageManager.getLaunchIntentForPackage(getPackageName());

                                        if (intent != null) {
                                            Log.e(TAG, "🔄 Restarting app after successful restore");
                                            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                                            startActivity(intent);

                                        } else {
                                            Log.e(TAG, "🚫 Could not get launch intent for package");
                                        }
                                    }
                                }

                                @Override
                                public void RestorePurchaseFailure() {
                                    Log.e(TAG, "❌ RestorePurchaseFailure called");
                                    runOnUiThread(() ->
                                            Toast.makeText(getApplicationContext(), "Restore Failed", Toast.LENGTH_SHORT).show()
                                    );
                                }

                                @Override
                                public void RestorePurchaseError() {
                                    Log.e(TAG, "🚨 RestorePurchaseError called");
                                    runOnUiThread(() ->
                                            Toast.makeText(getApplicationContext(), "Error during Restore", Toast.LENGTH_SHORT).show()
                                    );
                                }

                                @Override
                                public void restoreNoItemAvailable() {
                                    Log.e(TAG, "📭 No Items to Restore");
                                    runOnUiThread(() ->
                                            Toast.makeText(getApplicationContext(), "No Items to Restore", Toast.LENGTH_SHORT).show()
                                    );
                                }
                            }
                    );
                } else {
                    Log.e(TAG, "⛔ Current activity is not running. Aborting restore.");
                }

            } else {
                Log.e(TAG, "❌ Invalid appInstallId. Aborting restore.");
            }

        } else {
            Log.e(TAG, "📴 Network is OFFLINE");
            Toast.makeText(this, "Please Check your Internet Connection", Toast.LENGTH_SHORT).show();
        }
    }


    public void OpenSettings() {

        /**Intent intent = new Intent(SettingsDashboard.this, AlphabetSettingsActivity.class);
         startActivity(intent);*/

        int currentApiLevel = Build.VERSION.SDK_INT;
        int apiLevel33 = Build.VERSION_CODES.TIRAMISU;
        boolean isNotificationEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled();

        Intent intent;
        if (apiLevel33 <= currentApiLevel && !isNotificationEnabled) {
            intent = new Intent(SettingsDashboard.this, NotificationPermissionActivity.class);
        } else {
            intent = new Intent(SettingsDashboard.this, AlphabetSettingsActivity.class);
        }
        this.startActivity(intent);

    }

    public void OpenFeedback() {
        AppDetails appDetails = new AppDetails(this);
        String deviceName = appDetails.getDeviceName();
        String deviceOsVersion = appDetails.getDeviceOsVersion();
        String appVersionCode = String.valueOf(appDetails.getAppVersionCode());
        String appVersionName = appDetails.getAppVersionName();
        String deviceWidth = String.valueOf(appDetails.getDeviceScreenWidth());
        String deviceHeight = String.valueOf(appDetails.getDeviceScreenHeight());
        String deviceDensity = String.valueOf(appDetails.getDeviceDensity());

        String extraText = "Device Name: " + deviceName
                + "\n" + "Android Version: " + deviceOsVersion
                + "\n" + "App Version: " + appVersionName
                + "\n" + "App Version Code: " + appVersionCode
                + "\n" + "Device Width: " + deviceWidth
                + "\n" + "Device Height: " + deviceHeight
                + "\n" + "Device Density: " + deviceDensity
                + "\n" + "-- Above details will help us to serve you better --"
                + "\n\n" + "Type your feedback here...";

        Intent Email = new Intent(Intent.ACTION_SEND);
        Email.setType("text/email");
        Email.putExtra(Intent.EXTRA_EMAIL, new String[]{"info@coderays.com"});
        Email.putExtra(Intent.EXTRA_SUBJECT, "Feedback on ABCD For Kids - Cartoon Pack - v" + appVersionName);
        Email.putExtra(Intent.EXTRA_TEXT, extraText);
        startActivity(Intent.createChooser(Email, "Send Feedback:"));
    }

    public void OpenRateUs() {
        try {
            startActivity(new Intent("android.intent.action.VIEW").setData(Uri.parse("market://details?id=" + getApplicationContext().getPackageName())));
        } catch (ActivityNotFoundException e) {
            e.printStackTrace();
        }

    }

    public void ShareApp() {
        String share_text = spref.getString("APPSHARETEXT", "");
        String referrerString;
        if (share_text.equalsIgnoreCase("")) {
            referrerString = getResources().getString(R.string.app_promo_url);
        } else {
            referrerString = share_text;
        }
        try {
            startActivity(new Intent("android.intent.action.SEND").setType("text/plain").putExtra("android.intent.extra.TEXT", referrerString));
        } catch (ActivityNotFoundException ignored) {
            ignored.printStackTrace();
        }
    }

    public void OpenPrivacyPolicy() {
        Intent intent_terms = new Intent(this, BrowserActivity.class);
        startActivity(intent_terms);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        App.removeCurrentActivity(0);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        if (menuItem.getItemId() == android.R.id.home) {
            SaveSettings();
        }
        return (super.onOptionsItemSelected(menuItem));
    }


    OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            SaveSettings();
        }
    };

    public void SaveSettings() {

        boolean isShowLetter = spref.getBoolean("SHOW_ALPHABET_LETTER", true);
        boolean isShowWord = spref.getBoolean("SHOW_WORDS", true);

        if ((SHOW_ALPHABET_TEMP && isShowLetter) || (!SHOW_ALPHABET_TEMP && !isShowLetter)) {
            this.finish();
        } else {
            Intent i = getBaseContext().getPackageManager()
                    .getLaunchIntentForPackage(getBaseContext().getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
        }

        if ((SHOW_WORD_TEMP && isShowWord) || (!SHOW_WORD_TEMP && !isShowWord)) {
            this.finish();
        } else {
            Intent i = getBaseContext().getPackageManager()
                    .getLaunchIntentForPackage(getBaseContext().getPackageName());
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
        }
    }

    public void HideStatusBar() {
//        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT < 34) {
            this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }
}
