package com.coderays.abcdforkids.adapter;


import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import androidx.preference.PreferenceManager;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.coderays.abcdforkids.R;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;

public class ViewPagerObjectAdapter extends PagerAdapter {
    // Declare Variables
    private final Context context;
    private final LayoutInflater inflater;
    private final ArrayList<HashMap<String, String>> objectArrayList;
    private final boolean isShowWord;
    private final String listType;
    private Bitmap bitmap;
    private InteractionListener listener;

    public ViewPagerObjectAdapter(Context context, ArrayList<HashMap<String, String>> objectArray, String listTypeName) {
        this.context = context;
        this.objectArrayList = objectArray;
        this.listType = listTypeName;
        SharedPreferences spref = PreferenceManager.getDefaultSharedPreferences(context);
        isShowWord = spref.getBoolean("SHOW_WORDS", true);
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
    }

    @Override
    public int getCount() {
        return objectArrayList.size();
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {
        HashMap<String, String> map;
        map = objectArrayList.get(position);
        TextView Sentence;
        ClearBitMap();
        View itemView;
        if (listType.equalsIgnoreCase("sightwords")) {
            itemView = inflater.inflate(R.layout.viewpager_sightwords_item, container, false);
            Sentence = itemView.findViewById(R.id.sentences);
            Sentence.setOnClickListener(v -> {
                if(listener!=null)
                {
                    listener.PlayMediaAction(v);
                }
            });
            Sentence.setText(map.get("word"));
            container.addView(itemView);

        } else {
            itemView = inflater.inflate(R.layout.viewpager_object_item, container, false);
            LinearLayout letterContainer = itemView.findViewById(R.id.letterContainer);
//            letterContainer.setVisibility(View.GONE);
            if (listType.equalsIgnoreCase("numbers")) {
                letterContainer.setVisibility(View.GONE);
            } else if (listType.equalsIgnoreCase("days")) {
                letterContainer.setVisibility(View.GONE);
            } else if (listType.equalsIgnoreCase("months")) {
                letterContainer.setVisibility(View.GONE);
            } else if (listType.equalsIgnoreCase("bodyparts")) {
                letterContainer.setVisibility(View.GONE);
            } else if (listType.equalsIgnoreCase("solarsystem")) {
                letterContainer.setVisibility(View.GONE);
            } else if (listType.equalsIgnoreCase("facts")) {
                letterContainer.setVisibility(View.GONE);
            } else if (listType.equalsIgnoreCase("goodhabits")) {
                letterContainer.setVisibility(View.GONE);
            }

            Sentence = itemView.findViewById(R.id.sentences);
            if (isShowWord) {
                Sentence.setText(map.get("word"));
                if (!listType.equalsIgnoreCase("facts") && !listType.equalsIgnoreCase("goodhabits")) {
                    Sentence.setTextSize(35);
                }
                if (listType.equalsIgnoreCase("goodhabits")) {
                    Sentence.setTextSize(25);
                }
            } else {
                if (listType.equalsIgnoreCase("facts")){
                    Sentence.setText(map.get("word"));
                    Sentence.setVisibility(View.VISIBLE);
                }else {
                    Sentence.setVisibility(View.INVISIBLE);
                }

            }

            // Locate the ImageView in viewpager_item.xml
            ImageView imgview = itemView.findViewById(R.id.imageContainer);
            imgview.setOnClickListener(v -> {
                if(listener!=null)
                {
                    listener.PlayMediaAction(v);
                }
            });
            Bitmap bitmap = getBitmapFromAsset(map.get("image") + ".webp");
            // Capture position and set to the ImageView
            imgview.setImageBitmap(bitmap);
            container.addView(itemView);
        }
        return itemView;
    }


    @Override
    public void destroyItem(@NonNull ViewGroup container, int position, @NonNull Object object) {
        View mview = (View) object;
        // Remove viewpager_item.xml from ViewPager
        container.removeView(mview);
        mview = null;
    }

    private Bitmap getBitmapFromAsset(String strName) {
        AssetManager assetManager = context.getAssets();
        InputStream istr = null;
        try {
            istr = assetManager.open(strName.trim());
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

    private void ClearBitMap() {
        if (bitmap != null) {
            bitmap = null;
        }
    }

    public interface InteractionListener{
        void PlayMediaAction(View v);
    }

    public void setOnItemClickListener(InteractionListener listener) {
        this.listener = listener;
    }
}
