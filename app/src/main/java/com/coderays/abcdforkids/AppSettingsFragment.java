package com.coderays.abcdforkids;

import android.os.Bundle;
import android.preference.PreferenceFragment;

/**
 * Created by coderays on 12/9/2015.
 */
public class AppSettingsFragment extends PreferenceFragment {

    @Override
    public void onCreate(Bundle paramBundle) {
        super.onCreate(paramBundle);
        addPreferencesFromResource(R.xml.preferences);
    }


}
