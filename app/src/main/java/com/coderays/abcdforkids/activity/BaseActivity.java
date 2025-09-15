package com.coderays.abcdforkids.activity;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.preference.PreferenceManager;

import com.coderays.abcdforkids.R;

public class BaseActivity extends AppCompatActivity {

    public SharedPreferences preferences;
    public boolean ISPREMIUM;

    @Override

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_wrapper);
        isUnlocked();
    }

    public boolean isUnlocked() {

        preferences = PreferenceManager.getDefaultSharedPreferences(this);

        String adSettings = preferences.getString("ADSETTINGS", "");

        if (!adSettings.trim().isEmpty()) {
            preferences.edit().putBoolean("IS_OLD_USER", true).apply();
        } else {
            preferences.edit().putBoolean("IS_OLD_USER", false).apply();
        }

        ISPREMIUM = preferences.getBoolean("IS_PREMIUM", false);

        if (!ISPREMIUM) {
            ISPREMIUM = preferences.getBoolean("IS_DONATED", false);
        }

        if (!ISPREMIUM) {
            ISPREMIUM = preferences.getBoolean("IS_OLD_USER", false);
        }

        return ISPREMIUM;
    }

}
