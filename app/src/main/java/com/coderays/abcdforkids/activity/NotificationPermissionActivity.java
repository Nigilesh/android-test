package com.coderays.abcdforkids.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MenuItem;
import android.view.WindowManager;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationManagerCompat;

import com.coderays.abcdforkids.R;

public class NotificationPermissionActivity extends AppCompatActivity {

    boolean isNavigateToSetting = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_notification_permission);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        /**Enable fullscreen mode(hide status bar)*/
        if (Build.VERSION.SDK_INT < 34) {
            this.getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN
            );
        }

        Button allowBtn = findViewById(R.id.btn);

        allowBtn.setOnClickListener(v -> {
            openNotificationSettings();
            isNavigateToSetting = true;
        });

    }

    @Override
    protected void onResume() {
        super.onResume();

        if (isNavigateToSetting) {

            boolean isNotificationEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled();

            if (isNotificationEnabled) {
                Intent intent = new Intent(this, AlphabetSettingsActivity.class);
                startActivity(intent);
                finish();
            }

            isNavigateToSetting = false;
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void openNotificationSettings() {

        /*Settings.ACTION_APP_NOTIFICATION_SETTINGS was introduced in Android 8.0 (API level 26), but Our minSdkVersion is 21.*/

        Intent settingsIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settingsIntent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
            settingsIntent.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
        } else {
            settingsIntent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            settingsIntent.setData(Uri.parse("package:" + getPackageName()));
        }
        settingsIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(settingsIntent);
    }

}


