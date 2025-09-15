package com.coderays.abcdforkids.adapter;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;

import androidx.preference.PreferenceManager;

import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.PagerAdapter;

import com.coderays.abcdforkids.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;


public class ViewPagerAdapter extends PagerAdapter {

    private final Context context;
    private final LayoutInflater inflater;
    private final boolean isShowLetter;
    private final boolean isShowWord;
    private final JSONArray alphabetArray;
    private Bitmap bitmap;
    private InteractionListener listener;

    // private static Hashtable<String, Typeface> fontCache = new Hashtable<String, Typeface>();
    public ViewPagerAdapter(Context context, JSONArray alphabetJsonArray) {

        this.context = context;
        alphabetArray = alphabetJsonArray;
        SharedPreferences spref = PreferenceManager.getDefaultSharedPreferences(context);
        isShowLetter = spref.getBoolean("SHOW_ALPHABET_LETTER", true);
        isShowWord = spref.getBoolean("SHOW_WORDS", true);
        inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

    }

    public void setOnItemClickListener(InteractionListener listener) {
        this.listener = listener;
    }

    @Override
    public int getCount() {
        return alphabetArray.length();
    }

    @Override
    public boolean isViewFromObject(@NonNull View view, @NonNull Object object) {
        return view == object;
    }

    @NonNull
    @Override
    public Object instantiateItem(@NonNull ViewGroup container, int position) {

        View itemView = inflater.inflate(R.layout.viewpager_item, container, false);
        TextView calphabet = itemView.findViewById(R.id.calphabet);

        try {
            JSONObject alphabetObj = alphabetArray.getJSONObject(position);
            ClearBitMap();
            if (!alphabetObj.getString("u").isEmpty()) {
                calphabet.setText(alphabetObj.getString("u"));
                if (isShowLetter) {
                    calphabet.setVisibility(View.VISIBLE);
                } else {
                    calphabet.setVisibility(View.INVISIBLE);
                }
            }
            if (!alphabetObj.getString("u").isEmpty()) {
                TextView salphabet = itemView.findViewById(R.id.salphabet);
                salphabet.setText(alphabetObj.getString("l"));
                if (isShowLetter) {
                    salphabet.setVisibility(View.VISIBLE);
                } else {
                    salphabet.setVisibility(View.INVISIBLE);
                }
            }
            if (!alphabetObj.getString("u").isEmpty()) {

                SpannableString SentenceListStr = new SpannableString(alphabetObj.getString("word"));
                SentenceListStr.setSpan(new ForegroundColorSpan(Color.RED), 0, 1, 0);
                TextView sentence = itemView.findViewById(R.id.sentences);
                if (isShowWord) {
                    sentence.setText(SentenceListStr);
                    sentence.setVisibility(View.VISIBLE);
                    sentence.setTextSize(35);
                } else {
                    sentence.setVisibility(View.INVISIBLE);
                }
            }
            // Locate the ImageView in viewpager_item.xml
            ImageView imgview = itemView.findViewById(R.id.imageContainer);
            imgview.setOnClickListener(v -> {
                if (listener != null) {
                    listener.PlayMediaAction(v);
                }
            });
            imgview.setImageBitmap(getBitmapFromAsset(alphabetObj.getString("img") + ".webp"));


        } catch (JSONException e) {
            e.printStackTrace();
        }

        container.addView(itemView);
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
            istr = assetManager.open(strName);
        } catch (IOException e) {
            e.printStackTrace();
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inDither = false;                     //Disable Dithering mode
        opts.inPurgeable = true;                   //Tell to gc that whether it needs free memory, the Bitmap can be cleared
        opts.inInputShareable = true;              //Which kind of reference will be used to recover the Bitmap data after being clear, when it will be used in the future
        opts.inTempStorage = new byte[32 * 1024];

        bitmap = BitmapFactory.decodeStream(istr, null, opts);
        try {
            Objects.requireNonNull(istr).close();
            istr = null;
        } catch (IOException e) {
            e.printStackTrace();
        }

        return bitmap;
    }

    private void ClearBitMap() {
        if (bitmap != null) {
            bitmap = null;
        }
    }

    public interface InteractionListener {
        void PlayMediaAction(View v);
    }
}
