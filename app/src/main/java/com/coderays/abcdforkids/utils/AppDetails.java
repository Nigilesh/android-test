package com.coderays.abcdforkids.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import androidx.preference.PreferenceManager;
import android.util.DisplayMetrics;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Objects;

/**
 * Created by coderays on 5/20/2016.
 */
public class AppDetails {


    SharedPreferences preferences;
    Context context;
    Calendar calendar;

    public AppDetails(Context ctx) {
        context=ctx;
        preferences = PreferenceManager.getDefaultSharedPreferences(ctx);
        calendar = Calendar.getInstance();
    }

    public  int getAppVersionCode()
    {
        try {
         return  context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return 0;
    }
    public String getAppInstallId()
    {
        return  preferences.getString("appInstallId", "0");
    }

    public String getNetworkType()
    {
        return "";
    }
    public String getCurrentDateAndTime()
    {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        return sdf.format(calendar.getTime());
    }
    public String getPremiumStatus()
    {
      return preferences.getBoolean("IS_PREMIUM",false)?"Y":"N";

    }
    public String getDonateStatus()
    {
        return preferences.getBoolean("IS_DONATED",false)?"Y":"N";

    }

    public int getApiLevel()
    {

        return  Build.VERSION.SDK_INT;

    }



    public String getAdDetails()
    {
        // Log.e("preference full",ads);
        return preferences.getString("ADSETTINGS","0");
    }

    public String getAppDetails()
    {
        JSONObject detailsJson=null;
        try {
            detailsJson=new JSONObject();
            detailsJson.put("isPremium",getPremiumStatus());
            detailsJson.put("isDonated",getDonateStatus());
            detailsJson.put("appVersion",getAppVersionCode());
            detailsJson.put("apiLevel",getApiLevel());
            detailsJson.put("networkType",getNetworkType());
            detailsJson.put("dateTime",getCurrentDateAndTime());
            detailsJson.put("deviceWidth",getDeviceScreenWidth());
            detailsJson.put("deviceHeight",getDeviceScreenHeight());
            detailsJson.put("deviceDensity",getDeviceDensity());
            detailsJson.put("appInstallId",getAppInstallId());

        }catch (Exception e)
        {
            e.printStackTrace();
        }

       // Log.e("preference details",detailsJson.toString());
        getAdDetails();
        return Objects.requireNonNull(detailsJson).toString();
    }

    public String getDeviceName()
    {
        String myString=Build.BRAND+" "+ Build.MODEL;
        return myString.substring(0,1).toUpperCase() + myString.substring(1);
    }
    public String getDeviceOsVersion()
    {
        return Build.VERSION.RELEASE;
    }
    public  String getAppVersionName()
    {
        try {
            return  context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return "";
    }

    public int getDeviceScreenWidth()
    {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        return displayMetrics.widthPixels;
    }

    public int getDeviceScreenHeight()
    {
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        return displayMetrics.heightPixels;
    }

    public float getDeviceDensity()
    {
        return context.getResources().getDisplayMetrics().density;
    }

    public String getAppDonationDetails() {

        return preferences.getString("DONATION_PURCHASED_JSON","");
    }


    public String getAppDonatedPId() {
        return preferences.getString("DONATION_PRODUCT_ID","");
    }
}
