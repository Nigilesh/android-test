package com.coderays.abcdforkids.adapter;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import androidx.preference.PreferenceManager;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.coderays.abcdforkids.R;

public class ObjectHomeCustomList extends BaseAdapter {

    private boolean ISPREMIUM;
    private final Activity context;
    private final ArrayList<HashMap<String, String>> ObjectArrayList;
    public static final List<String> PremiumList = Arrays.asList("VEGETABLES", "COLORS", "SHAPES", "VEHICLES", "DAYS", "MONTHS", "NUMBERS", "BODYPARTS", "PLACES", "PROFESSIONS", "SOLARSYSTEM", "SIGHTWORDS", "GAMES", "GOODHABITS", "FACTS");

    private final String TAG = "ObjectHomeCustomList";

    public ObjectHomeCustomList(Activity context, ArrayList<HashMap<String, String>> ObjectArray) {
        this.context = context;
        this.ObjectArrayList = ObjectArray;
        isUnlocked(context);
    }

    private static class ViewHolder {
        TextView categoryName;
        ImageView categoryImage;
        ImageView lock_status_img;
        LinearLayout categoryContainer;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {
        HashMap<String, String> map;
        map = ObjectArrayList.get(position);
        ViewHolder viewHolder;

        /*SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        ISPREMIUM = preferences.getBoolean("IS_PREMIUM", false);*/

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        ISPREMIUM = preferences.getBoolean("IS_PREMIUM", false);

        if (view == null) {
            LayoutInflater inflater = context.getLayoutInflater();
            view = inflater.inflate(R.layout.homescreen_custom_list, null, true);
            viewHolder = new ViewHolder();
            viewHolder.categoryName = view.findViewById(R.id.categoryName);
            viewHolder.categoryContainer = view.findViewById(R.id.categoryContainer);
            viewHolder.categoryImage = view.findViewById(R.id.categoryImage);
            viewHolder.lock_status_img = view.findViewById(R.id.lock_status_img);
            viewHolder.categoryName.setText(map.get("ObjList"));
            viewHolder.categoryContainer.setTag(map.get("ObjTagList"));
            //viewHolder.categoryImage.setImageResource(context.getResources().getIdentifier(map.get("ObjLogoList"), "drawable", context.getPackageName()));
            viewHolder.categoryImage.setImageBitmap(getBitmapFromAsset(map.get("ObjLogoList") + ".webp"));
            viewHolder.categoryImage.setContentDescription(map.get("ObjList") + " " + context.getString(R.string.cat_img));

            if (!PremiumList.contains(map.get("ObjTagList")) || ISPREMIUM) {
                viewHolder.lock_status_img.setVisibility(View.GONE);
            } else {
                viewHolder.lock_status_img.setVisibility(View.VISIBLE);
                viewHolder.lock_status_img.setImageResource(R.drawable.baseline_lock_white_48);
                viewHolder.lock_status_img.setContentDescription(map.get("ObjList") + " " + context.getString(R.string.lock_image));
            }

            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
            viewHolder.categoryName.setText(map.get("ObjList"));
            viewHolder.categoryContainer.setTag(map.get("ObjTagList"));
            viewHolder.categoryImage.setImageBitmap(getBitmapFromAsset(map.get("ObjLogoList") + ".webp"));
            viewHolder.categoryImage.setContentDescription(map.get("ObjList") + " " + context.getString(R.string.cat_img));


            if (!PremiumList.contains(map.get("ObjTagList")) || ISPREMIUM) {
//                Log.e(TAG, "getView: " + map.get("ObjTagList") + " ISPREMIUM: " + ISPREMIUM + " " + "is Unlocked 🔓");
                viewHolder.lock_status_img.setVisibility(View.GONE);
            } else {
//                Log.e(TAG, "getView: " + map.get("ObjTagList") + " ISPREMIUM: " + ISPREMIUM + " " + "is Lock 🔒");
                viewHolder.lock_status_img.setVisibility(View.VISIBLE);
                viewHolder.lock_status_img.setImageResource(R.drawable.baseline_lock_white_48);
                viewHolder.lock_status_img.setContentDescription(map.get("ObjList") + " " + context.getString(R.string.lock_image));
            }

            //viewHolder.categoryImage.setImageResource(context.getResources().getIdentifier(map.get("ObjLogoList"), "drawable", context.getPackageName()));

        }
        return view;
    }

    @Override
    public int getCount() {
        return ObjectArrayList.size();
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return 0;
    }

    private Bitmap getBitmapFromAsset(String strName) {
        AssetManager assetManager = context.getAssets();
        InputStream istr = null;
        try {
            istr = assetManager.open(strName);
        } catch (IOException e) {
            e.printStackTrace();

        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inDither = false;                     //Disable Dithering mode
        opts.inPurgeable = true;                   //Tell to gc that whether it needs free memory, the Bitmap can be cleared
        opts.inInputShareable = true;              //Which kind of reference will be used to recover the Bitmap data after being clear, when it will be used in the future
        opts.inTempStorage = new byte[32 * 1024];
        return BitmapFactory.decodeStream(istr, null, opts);
    }

    public void isUnlocked(Context context) {

//        Log.e(TAG, "📞 isUnlocked is called");

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(context);
        String adSettings = preferences.getString("ADSETTINGS", "");

        if (!adSettings.trim().isEmpty()) {
            preferences.edit().putBoolean("IS_OLD_USER", true).apply();
        } else {
            preferences.edit().putBoolean("IS_OLD_USER", false).apply();
        }

        ISPREMIUM = preferences.getBoolean("IS_PREMIUM", false);

//        Log.e("ObjectHomeCustomList", "isUnlocked ISPREMIUM: " + ISPREMIUM);

        if (!ISPREMIUM) {
            ISPREMIUM = preferences.getBoolean("IS_DONATED", false);
        }
        if (!ISPREMIUM) {
            ISPREMIUM = preferences.getBoolean("IS_OLD_USER", false);
        }

    }
}