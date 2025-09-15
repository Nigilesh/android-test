package com.coderays.abcdforkids.game;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnPreparedListener;
import android.os.Handler;
import androidx.preference.PreferenceManager;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewGroup.LayoutParams;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.alphabetBean;

import org.json.JSONException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Random;

public class CustomAdapter extends BaseAdapter implements OnPreparedListener {


    private final Context context;
    private HashMap<String, String> imageOneRes;
    private HashMap<String, String> imageTwoRes;
    private int cWidth;
    private int randomNum;
    private final String PLAY_FLAG;
    private ArrayList<HashMap<String, String>> gameArrayList;
    private MediaPlayer mediaPlayer;
    private Handler handler;
    private Runnable runnable;
    private boolean isPlayPSound;
    private final List<String> colors = new ArrayList<>();
    private Bitmap bitmap=null;
    Holder holder = new Holder();
    View rowView = null;
    ArrayList<ImageView> views=new ArrayList<>();

    public CustomAdapter(GameActivity mainActivity, int gridCount, HashMap<String, String> hashMap, HashMap<String, String> hashMap2) {
        //	gridCount=5;

        context = mainActivity;
        imageOneRes = hashMap;
        imageTwoRes = hashMap2;
        PLAY_FLAG = "O";
        GridSize(gridCount);
    }

    public CustomAdapter(GameActivity gameActivity, int gridCount, ArrayList<HashMap<String, String>> gameObjArrayList) {

        context = gameActivity;
        gameArrayList = gameObjArrayList;
        PLAY_FLAG = "P";
        GridSize(gridCount);
    }

    public CustomAdapter(GameActivity mainActivity, int gridCount, HashMap<String, String> hashMap, ArrayList<HashMap<String, String>> gameCatTwo) {

        context = mainActivity;
        imageOneRes = hashMap;
        gameArrayList = gameCatTwo;
        PLAY_FLAG = "L";
        GridSize(gridCount);
    }

    public void GridSize(int gridCount) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        int width = metrics.widthPixels;
        float logicalDensity = metrics.density;
        int px = (int) Math.ceil(8 * logicalDensity);
        width = (width - px) / gridCount;
        cWidth = width;
        randomNum = randInt(0, 3);
        mediaPlayer = new MediaPlayer();
        handler = new Handler();
        handler.removeCallbacks(runnable);
        if (mediaPlayer != null) {
            mediaPlayer.reset();
        }

        SharedPreferences spref = PreferenceManager.getDefaultSharedPreferences(context);
        isPlayPSound = spref.getBoolean("ALPHABET_PRONOUNCATION_SOUND", true);

        colors.add("#FF0000");
        colors.add("#009900");
        colors.add("#0066FF");
        colors.add("#FF1494");
        Collections.shuffle(colors);
    }


    @Override
    public int getCount() {
        
        return 4;
    }

    @Override
    public Object getItem(int position) {
        
        return position;
    }

    @Override
    public long getItemId(int position) {
        
        return position;
    }

    public class Holder {
        ImageView tv;
        FrameLayout layout;
        //ImageView img;
        TextView text;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        

        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        if (convertView == null) {
            rowView = inflater.inflate(R.layout.game_grid_list, null);
            holder.tv = rowView.findViewById(R.id.textView1);
            holder.text = rowView.findViewById(R.id.textView2);
            holder.layout = rowView.findViewById(R.id.container);

            LayoutParams params = holder.layout.getLayoutParams();
            params.height = cWidth;
            params.width = cWidth;
            if (PLAY_FLAG.equalsIgnoreCase("O")) {
                if (randomNum == position) {

                    if (Objects.requireNonNull(imageOneRes.get("type")).equalsIgnoreCase("N")) {
                        holder.text.setText(imageOneRes.get("value"));
                        holder.text.setTextColor(Color.parseColor(colors.get(position)));
                        holder.text.setVisibility(View.VISIBLE);
                    } else {
                        holder.text.setVisibility(View.GONE);
                    }

                    holder.tv.setImageBitmap(getBitmapFromAsset(imageOneRes.get("img")+".webp"));
                    views.add(holder.tv);
//                    holder.tv.setImageDrawable(null);
                    ClearBitMap();
                    // holder.tv.setText("D");
                    holder.tv.setTag("D");
                    runnable = () -> {
                        try {
                            PlayAlphabetMedia(imageOneRes.get("sound"));
                        } catch (JSONException e) {
                            
                            e.printStackTrace();
                        }
                    };
                    handler.postDelayed(runnable, 500);

                } else {
                    holder.tv.setImageBitmap(getBitmapFromAsset(imageTwoRes.get("img")+".webp"));
                    views.add(holder.tv);
//                    holder.tv.setImageDrawable(null);
                    ClearBitMap();
                    holder.tv.setTag("S");
                    if (Objects.requireNonNull(imageTwoRes.get("type")).equalsIgnoreCase("N")) {
                        holder.text.setText(imageTwoRes.get("value"));
                        holder.text.setTextColor(Color.parseColor(colors.get(position)));
                        holder.text.setVisibility(View.VISIBLE);
                    } else {
                        holder.text.setVisibility(View.GONE);
                    }
                }
            } else if (PLAY_FLAG.equalsIgnoreCase("P")) {
                HashMap<String, String> map;
                map = gameArrayList.get(position);
                String word = map.get("word");
                String img = map.get("img");
                String tag = map.get("tag");
                String type = map.get("type");
                final String sound = map.get("sound");
                if (Objects.requireNonNull(type).equalsIgnoreCase("N")) {
                    holder.text.setText(map.get("value"));
                    holder.text.setTextColor(Color.parseColor(colors.get(position)));
                    holder.text.setVisibility(View.VISIBLE);
                } else {
                    holder.text.setVisibility(View.GONE);
                }
                holder.tv.setImageBitmap(getBitmapFromAsset(img+".webp"));
                views.add(holder.tv);
//                holder.tv.setImageDrawable(null);
                ClearBitMap();
                holder.tv.setTag(tag);
                if (Objects.requireNonNull(tag).equalsIgnoreCase("D")) {
                    runnable = () -> {
                        try {
                            PlayAlphabetMedia(sound);
                        } catch (JSONException e) {
                            
                            e.printStackTrace();
                        }

                    };
                    handler.postDelayed(runnable, 500);
                }

            } else if (PLAY_FLAG.equalsIgnoreCase("L")) {
                HashMap<String, String> map;
                map = gameArrayList.get(position);
                String word = map.get("word");
                String img = map.get("img");
                String sound = map.get("sound");

                if (randomNum == position) {
                    if (Objects.requireNonNull(imageOneRes.get("type")).equalsIgnoreCase("N")) {
                        holder.text.setText(imageOneRes.get("value"));
                        holder.text.setTextColor(Color.parseColor(colors.get(position)));
                        holder.text.setVisibility(View.VISIBLE);
                    } else {
                        holder.text.setVisibility(View.GONE);
                    }

                    holder.tv.setImageBitmap(getBitmapFromAsset(imageOneRes.get("img")+".webp"));
                    views.add(holder.tv);
//                    holder.tv.setImageDrawable(null);
                    ClearBitMap();
                    // holder.tv.setText("D");
                    holder.tv.setTag("D");
                    runnable = () -> {
                        try {
                            PlayAlphabetMedia(imageOneRes.get("sound"));
                        } catch (JSONException e) {
                            
                            e.printStackTrace();
                        }

                    };
                    handler.postDelayed(runnable, 500);

                } else {
                    holder.tv.setImageBitmap(getBitmapFromAsset(img+".webp"));
                    views.add(holder.tv);
//                    holder.tv.setImageDrawable(null);
                    ClearBitMap();
                    holder.tv.setTag("S");
                    if (Objects.requireNonNull(map.get("type")).equalsIgnoreCase("N")) {
                        holder.text.setText(map.get("value"));
                        holder.text.setTextColor(Color.parseColor(colors.get(position)));
                        holder.text.setVisibility(View.VISIBLE);
                    } else {
                        holder.text.setVisibility(View.GONE);
                    }
                }
            }

            //holder.tv.setText(result.get(position));

        } else {
            rowView = convertView;
        }
        return rowView;
    }

    public static int randInt(int min, int max) {

        // NOTE: Usually this should be a field rather than a method
        // variable so that it is not re-seeded every call.
        Random rand = new Random();

        // nextInt is normally exclusive of the top value,
        // so add 1 to make it inclusive

        return rand.nextInt((max - min) + 1) + min;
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
        return bitmap;
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        
        mp.start();
    }

    public void PlayAlphabetMedia(String soundName) throws JSONException {

        alphabetBean.setSoundName(soundName);
        if (isPlayPSound) {
            if (mediaPlayer != null) {
                mediaPlayer.reset();
            }
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            mediaPlayer.setAudioAttributes(audioAttributes);
           // mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
            int audioResourceId;
            audioResourceId = context.getResources().getIdentifier("raw/" + soundName, null, context.getPackageName());

            AssetFileDescriptor afd = context.getResources().openRawResourceFd(audioResourceId);

            try {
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
    private void ClearBitMap(){
        if (bitmap!=null){
            bitmap=null;
        }
    }
    public void ReleaseAudio(){
        if (isPlayPSound) {
            if (mediaPlayer != null) {
                if (mediaPlayer.isPlaying()){
                    mediaPlayer.stop();
                }
                mediaPlayer.reset();
            }
        }
    }
    public void ReleaseMemory(){
        if (views!=null && views.size()!=0) {
            ImageView view;
            for (int i = 0; i < views.size(); i++) {
                view = views.get(i);
                view.setImageBitmap(null);
            }
            views.clear();
        }if (rowView!=null) {
            rowView = null;
        }if (holder!=null) {
            holder = null;
        }
    }
}
