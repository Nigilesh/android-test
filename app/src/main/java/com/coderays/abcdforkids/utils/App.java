package com.coderays.abcdforkids.utils;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.StrictMode;

import androidx.multidex.BuildConfig;
import androidx.multidex.MultiDex;


import java.util.HashMap;

public class App extends Application {
	public static HashMap<Integer, Activity> testMap = new HashMap<>();

	@Override
	public void onCreate(){
		super.onCreate();
	}

	public static void setCurrentActivity(int key, Activity activity) {
		testMap.put(key, activity);
	}
	public static void removeCurrentActivity(int key) {
		if (testMap.size()!=0 && !testMap.isEmpty()) {
            testMap.remove(key);
		}
	}

	public static HashMap<Integer, Activity> getCurrentActivity() {
		if (testMap.size() != 0 && !testMap.isEmpty()) {
			return testMap;
		} else {
			return null;
		}
	}

	@Override
	protected void attachBaseContext(Context base) {
		super.attachBaseContext(base);
		MultiDex.install(this);
	}
}
