package com.coderays.abcdforkids.activity;


import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.MediaPlayer.OnPreparedListener;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;

import androidx.activity.OnBackPressedCallback;
import androidx.preference.PreferenceManager;

import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;

import androidx.annotation.NonNull;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager.widget.ViewPager.OnPageChangeListener;

import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.adapter.ViewPagerObjectAdapter;
import com.coderays.abcdforkids.alphabetBean;
import com.coderays.abcdforkids.game.GameActivity;
import com.coderays.abcdforkids.utils.App;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;

public class ViewPagerObjectActivity extends BaseActivity implements OnPreparedListener {

    // Declare Variables
    private ViewPager viewPager;
    private ViewPagerObjectAdapter adapter;
    private int itemPosition;
    private final Handler mHandler = new Handler();
    private Runnable mFilterTask;
    private int LASTOBJECT = 0;
    private int LASTBEFOREOBJECT = 0;
    private int ObjectListLen = 0;
    private ArrayList<HashMap<String, String>> ObjectList;
    private ProgressBar progressBar;
    private boolean isSlide;
    private boolean isPlayPSound;
    private MediaPlayer mediaPlayer;
    private String SLIDEON = "N";
    private ImageView soundbtn;
    private ImageView slideshow;
    private SharedPreferences spref;
    private String listType = "";
    private int previousState, currentState;


    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onCreate(Bundle savedInstanceState) {
//		Log.e("categoryTagStr", "ONCREATE");
        super.onCreate(savedInstanceState);
        HideStatusBar();
        // Get the view from viewpager_main.xml
        setContentView(R.layout.viewpager_main);
        isUnlocked();
        App.setCurrentActivity(0, this);
        spref = PreferenceManager.getDefaultSharedPreferences(this);


        isSlide = spref.getBoolean("ALPHABET_SLIDE_SHOW", false);
        isPlayPSound = spref.getBoolean("ALPHABET_PRONOUNCATION_SOUND", true);

        if (savedInstanceState != null) {

            listType = savedInstanceState.getString("listType");
            ArrayList<HashMap<String, String>> ObjList = (ArrayList<HashMap<String, String>>) savedInstanceState.getSerializable("ObjList");

            if (listType.equalsIgnoreCase("VEHICLES")) {
                alphabetBean.setvehiclesArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("ANIMALS")) {
                alphabetBean.setanimalsArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("BIRDS")) {
                alphabetBean.setBirdsArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("PLACES")) {
                alphabetBean.setPlacesArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("PROFESSIONS")) {
                alphabetBean.setProfessionArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("COLORS")) {
                alphabetBean.setcolorsArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("SHAPES")) {
                alphabetBean.setshapesArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("FRUITS")) {
                alphabetBean.setfruitsArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("VEGETABLES")) {
                alphabetBean.setvegArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("MONTHS")) {
                alphabetBean.setmonthsArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("DAYS")) {
                alphabetBean.setdaysArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("NUMBERS")) {
                alphabetBean.setnumbersArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("SIGHTWORDS")) {
                alphabetBean.setSightWordsArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("GAMES")) {
                alphabetBean.setfruitsArrayList(ObjList);
            } else if (listType.equals("BODYPARTS")) {
                alphabetBean.setBodyPartsArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("SOLARSYSTEM")) {
                alphabetBean.setSolarSystemArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("FACTS")) {
                alphabetBean.setFactsArrayList(ObjList);
            } else if (listType.equalsIgnoreCase("GOODHABITS")) {
                alphabetBean.setHabitsArrayList(ObjList);
            }

        } else {
            listType = getIntent().getStringExtra("LIST_TYPE");

        }


        // Locate the ViewPager in viewpager_main.xml
        viewPager = findViewById(R.id.pager);
        progressBar = findViewById(R.id.progressBar);
        mediaPlayer = new MediaPlayer();


        Button rightBtn= findViewById(R.id.Right);
        rightBtn.setOnClickListener(this::Rightclick);

        soundbtn = findViewById(R.id.soundbtn);
        slideshow = findViewById(R.id.slideshow);

        soundbtn.setOnClickListener(this::SoundFunction);
        slideshow.setOnClickListener(this::SliderFunction);

        Button homeBtn=  findViewById(R.id.Home);
        homeBtn.setOnClickListener(this::Home);

        Button leftBtn=  findViewById(R.id.Left);
        leftBtn.setOnClickListener(this::Leftclick);

        // Pass results to ViewPagerAdapter Class
        if (listType.equalsIgnoreCase("VEHICLES")) {

            ObjectList = alphabetBean.getVehiclesArrayList();
            if(ObjectList!=null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getVehiclesArrayList(), "VEHICLES");
            }
        }
        if (listType.equalsIgnoreCase("ANIMALS")) {
            ObjectList = alphabetBean.getAnimalsArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getAnimalsArrayList(), "ANIMALS");
            }
        }
        if (listType.equalsIgnoreCase("BIRDS")) {
            ObjectList = alphabetBean.getBirdsArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getBirdsArrayList(), "BIRDS");
            }
        }
        if (listType.equalsIgnoreCase("PLACES")) {

            ObjectList = alphabetBean.getPlacesArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getPlacesArrayList(), "PLACES");
            }
        }
        if (listType.equalsIgnoreCase("PROFESSIONS")) {

            ObjectList = alphabetBean.getProfessionArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getProfessionArrayList(), "PROFESSIONS");
            }
        }
        if (listType.equalsIgnoreCase("COLORS")) {

            ObjectList = alphabetBean.getColorsArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getColorsArrayList(), "COLORS");
            }
        }
        if (listType.equalsIgnoreCase("SHAPES")) {

            ObjectList = alphabetBean.getShapesArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getShapesArrayList(), "SHAPES");
            }
        }
        if (listType.equalsIgnoreCase("FRUITS")) {

            ObjectList = alphabetBean.getFruitsArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getFruitsArrayList(), "FRUITS");
            }
        }
        if (listType.equalsIgnoreCase("VEGETABLES")) {
            ObjectList = alphabetBean.getVegArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getVegArrayList(), "VEGETABLES");
            }
        }
        if (listType.equalsIgnoreCase("MONTHS")) {
            ObjectList = alphabetBean.getMonthsArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getMonthsArrayList(), "MONTHS");
            }
        }
        if (listType.equalsIgnoreCase("DAYS")) {
            ObjectList = alphabetBean.getDaysArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getDaysArrayList(), "DAYS");
            }
        }
        if (listType.equalsIgnoreCase("NUMBERS")) {
            ObjectList = alphabetBean.getNumbersArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getNumbersArrayList(), "NUMBERS");
            }
        }
        if (listType.equalsIgnoreCase("BODYPARTS")) {
            ObjectList = alphabetBean.getBodyPartsArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getBodyPartsArrayList(), "BODYPARTS");
            }
        }
        if (listType.equalsIgnoreCase("SOLARSYSTEM")) {
            ObjectList = alphabetBean.getSolarSystemArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getSolarSystemArrayList(), "SOLARSYSTEM");
            }
        }
        if (listType.equalsIgnoreCase("GOODHABITS")) {
            isSlide = false;
            ObjectList = alphabetBean.getHabitsArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getHabitsArrayList(), "GOODHABITS");
            }
        }
        if (listType.equalsIgnoreCase("FACTS")) {
            isSlide = false;
            ObjectList = alphabetBean.getFactsArrayList();
            if (ObjectList != null) {
                String dateStr = spref.getString("FACTS_DATE", null);
                int days_count = spref.getInt("FACTS_DAYS_COUNT", 0);
                Calendar c = Calendar.getInstance();
                SimpleDateFormat df = new SimpleDateFormat("dd-MM-yyyy");
                String formattedDate = df.format(c.getTime());

                if (dateStr == null) {
                    SharedPreferences.Editor editor = spref.edit();
                    editor.putString("FACTS_DATE", formattedDate);
                    editor.apply();
                }
                if (dateStr != null) {
                    if (!dateStr.equals(formattedDate)) {
                        SharedPreferences.Editor editor = spref.edit();
                        editor.putInt("FACTS_DAYS_COUNT", days_count + 1);
                        editor.putString("FACTS_DATE", formattedDate);
                        if (days_count == 15) {
                            editor.putInt("FACTS_DAYS_COUNT", 0);
                        }
                        editor.apply();
                        days_count = spref.getInt("FACTS_DAYS_COUNT", 0);
                    }
                }
                int factsCount = (days_count * 4) + 3;
//			Log.e("factsCount",String.valueOf(factsCount));

                ArrayList<HashMap<String, String>> factsArray = new ArrayList<>();


                for (int i = 0; i < 4; i++) {
                    if (ObjectList.get(factsCount) != null) {
                        factsArray.add(ObjectList.get(factsCount));
                        factsCount--;
                    }
                }
                Collections.reverse(factsArray);
                ObjectListLen = factsArray.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, factsArray, "FACTS");

            }
        }
        if (listType.equalsIgnoreCase("SIGHTWORDS")) {
            ObjectList = alphabetBean.getSightWordsArrayList();
            if (ObjectList != null) {
                ObjectListLen = ObjectList.size();
                LASTOBJECT = ObjectListLen;
                LASTBEFOREOBJECT = ObjectListLen - 1;
                adapter = new ViewPagerObjectAdapter(ViewPagerObjectActivity.this, alphabetBean.getSightWordsArrayList(), "SIGHTWORDS");
            }
        }

        viewPager.setAdapter(adapter);

        adapter.setOnItemClickListener(this::PlayAgain);
        String indexValues = getIntent().getStringExtra("POSITION");
        viewPager.setCurrentItem(Integer.parseInt(indexValues), false);

        setProgressFun();
        viewPager.addOnPageChangeListener(new OnPageChangeListener() {
            @Override
            public void onPageSelected(int pos) {
                try {
                    setProgressFun();
                    PlayAlphabetMedia(pos);
                }catch (Exception e){
                    e.printStackTrace();
                }
            }

            @Override
            public void onPageScrolled(int position, float arg1, int arg2) {

            }

            @Override
            public void onPageScrollStateChanged(int position) {
               
                int currentPage = viewPager.getCurrentItem();
                if (currentPage == 0 || currentPage == LASTBEFOREOBJECT) {
                    previousState = currentState;
                    currentState = position;
                    if (previousState == 1 && currentState == 0) {
                        viewPager.setCurrentItem(currentPage == 0 ? LASTBEFOREOBJECT : 0, false);
                    }
                }
            }
        });
        viewPager.setOnTouchListener((v, event) -> {
            try {
            int eventaction = event.getAction();
            int mStartDragX = 0;
            switch (eventaction) {
                case MotionEvent.ACTION_DOWN:
                    mStartDragX = eventaction;
                    break;

                case MotionEvent.ACTION_MOVE:
                    if (event.getX() > mStartDragX) {

                        if (isSlide) {
                            slideshow.setBackgroundResource(R.drawable.play);
                            spref.edit().putBoolean("ALPHABET_SLIDE_SHOW", false).apply();
                            mHandler.removeCallbacks(mFilterTask);
                        }
                    } else if (event.getX() < mStartDragX) {

                        if (isSlide) {
                            slideshow.setBackgroundResource(R.drawable.play);
                            spref.edit().putBoolean("ALPHABET_SLIDE_SHOW", false).apply();
                            mHandler.removeCallbacks(mFilterTask);
                        }
                    }
                    break;
            }
            }catch (Exception e)
            {
                e.printStackTrace();
            }

            return false;
        });



        if (listType.equalsIgnoreCase("FACTS") || listType.equalsIgnoreCase("GOODHABITS")) {
            soundbtn.setVisibility(View.INVISIBLE);
            slideshow.setVisibility(View.INVISIBLE);
        }

        if (isPlayPSound) {
            PlayAlphabetMedia(Integer.parseInt(indexValues));
            soundbtn.setBackgroundResource(R.drawable.speaker);
        } else {
            soundbtn.setBackgroundResource(R.drawable.speaker_mute);
        }
        if (isSlide) {
            SlideShowTimer();
            slideshow.setBackgroundResource(R.drawable.stop);
        } else {
            slideshow.setBackgroundResource(R.drawable.play);
        }
        getOnBackPressedDispatcher().addCallback(this, onBackPressedCallback);
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("listType", listType);
//        outState.putSerializable("ObjList", ObjectList);
    }

    public void Leftclick(View v) {
        //TrackGoogleAnalyticsEvent("LEFT_BTN","button_press", "left_btn", 0);
        itemPosition = viewPager.getCurrentItem() - 1;
        if (itemPosition != -1) {
            viewPager.setCurrentItem(itemPosition, false);
        } else {
            viewPager.setCurrentItem(LASTBEFOREOBJECT, false);
            //this.finish();
        }
        SharedPreferences.Editor editor = spref.edit();
        if (isSlide) {
            slideshow.setBackgroundResource(R.drawable.play);
            editor.putBoolean("ALPHABET_SLIDE_SHOW", false);
            mHandler.removeCallbacks(mFilterTask);
        }
        editor.apply();
    }

    public void Rightclick(View v) {
        //TrackGoogleAnalyticsEvent("RIGHT_BTN","button_press", "right_btn", 0);
        itemPosition = viewPager.getCurrentItem() + 1;
        if (itemPosition != LASTOBJECT) {
            viewPager.setCurrentItem(itemPosition, false);
        } else {
            viewPager.setCurrentItem(0, false);
        }
        SharedPreferences.Editor editor = spref.edit();
        if (isSlide) {
            slideshow.setBackgroundResource(R.drawable.play);
            editor.putBoolean("ALPHABET_SLIDE_SHOW", false);
            mHandler.removeCallbacks(mFilterTask);
        }
        editor.apply();
    }

    public void Home(View v) {

        System.gc();
        if (isPlayPSound) {
            if (mediaPlayer != null) {
                mediaPlayer.stop();
//                mediaPlayer.reset();
                mediaPlayer.release();
            }
            mediaPlayer = null;
        } else {
            if (mediaPlayer != null) {
//                mediaPlayer.reset();
                mediaPlayer.release();
            }
        }
        this.finish();
    }




    OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            if (isPlayPSound) {
                if (mediaPlayer != null) {
                    mediaPlayer.stop();
//                mediaPlayer.reset();
                    mediaPlayer.release();
                }
                mediaPlayer = null;
            }


            System.gc();
            ViewPagerObjectActivity.this.finish();
        }
    };

    @Override
    public void onPause() {
        super.onPause();
        if (isPlayPSound) {
            if (mediaPlayer != null)
                mediaPlayer.reset();
        }
        if (isSlide) {
            mHandler.removeCallbacks(mFilterTask);
        }
        SLIDEON = "Y";

    }

    @Override
    public void onResume() {
        super.onResume();
        if (isSlide && SLIDEON.equals("Y")) {
            SlideShowTimer();
        }
    }

    public void SlideShowTimer() {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        mFilterTask = () -> {
            int i = 0;
            itemPosition = viewPager.getCurrentItem() + 1;
            if (itemPosition != LASTOBJECT) {
                if (i <= adapter.getCount() - 1) {
                    viewPager.setCurrentItem(itemPosition, true);
                    mHandler.postDelayed(mFilterTask, 3000);
                    i++;
                }
            } else {
                if (mediaPlayer != null)
                    mediaPlayer.stop();

                viewPager.setCurrentItem(0, false);
                mHandler.removeCallbacks(mFilterTask);
                SlideShowTimer();
            }
        };
        mHandler.removeCallbacks(mFilterTask);
        mHandler.postDelayed(mFilterTask, 3000);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mHandler.removeCallbacks(mFilterTask);
        App.removeCurrentActivity(0);
    }

    public void setProgressFun() {
        int pValue = (int) (((viewPager.getCurrentItem() + 1) / (float) ObjectListLen) * 100);
        progressBar.setProgress(Math.round(pValue));
    }

    public void PlayAlphabetMedia(int pos) {

        try {
            if (pos!=-1) {
                String sndStr = ObjectList.get(pos).get("sound");
                if (sndStr!=null && !sndStr.isEmpty()) {
                    if (isPlayPSound) {
                        if (mediaPlayer != null) {
                            mediaPlayer.reset();
                            try {
                                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                                        .setUsage(AudioAttributes.USAGE_MEDIA)
                                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                        .build();
                                mediaPlayer.setAudioAttributes(audioAttributes);
                               // mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                                int audioResourceId = getApplicationContext().getResources().getIdentifier("raw/" + sndStr, null, ViewPagerObjectActivity.this.getPackageName());
                                Log.d("audioResourceId", "PlayAlphabetMedia: " + audioResourceId);

                                AssetFileDescriptor afd = getApplicationContext().getResources().openRawResourceFd(audioResourceId);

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
                }
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            e.printStackTrace();
        }
    }

    public void SoundFunction(View v) {
        //TrackGoogleAnalyticsEvent("MUTE_BTN","button_press", "mute", 0);
        SoundSettings();
    }

    public void SoundSettings() {

        try {

            isPlayPSound = spref.getBoolean("ALPHABET_PRONOUNCATION_SOUND", true);

            if (isPlayPSound) {
                if (mediaPlayer != null) {
                    mediaPlayer.stop();
                }
                soundbtn.setBackgroundResource(R.drawable.speaker_mute);
                spref.edit().putBoolean("ALPHABET_PRONOUNCATION_SOUND", false).apply();
            }
            if (!isPlayPSound) {
                soundbtn.setBackgroundResource(R.drawable.speaker);
                spref.edit().putBoolean("ALPHABET_PRONOUNCATION_SOUND", true).apply();
            }
            isPlayPSound = spref.getBoolean("ALPHABET_PRONOUNCATION_SOUND", true);
            PlayAlphabetMedia(viewPager.getCurrentItem());
        }catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public void SliderFunction(View v) {
        //TrackGoogleAnalyticsEvent("PLAY_BTN","button_press", "play", 0);
        SlideShowSettings();
    }

    public void SlideShowSettings() {
       
        isSlide = spref.getBoolean("ALPHABET_SLIDE_SHOW", false);
        SharedPreferences.Editor editor = spref.edit();
        if (isSlide) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            slideshow.setBackgroundResource(R.drawable.play);
            editor.putBoolean("ALPHABET_SLIDE_SHOW", false);
            mHandler.removeCallbacks(mFilterTask);
        }
        if (!isSlide) {
            slideshow.setBackgroundResource(R.drawable.stop);
            editor.putBoolean("ALPHABET_SLIDE_SHOW", true);
            SlideShowTimer();
        }
        editor.apply();
        isSlide = spref.getBoolean("ALPHABET_SLIDE_SHOW", false);
    }

    public void PlayAgain(View v) {
        if (isPlayPSound) {
            PlayAlphabetMedia(viewPager.getCurrentItem());
        }
    }

    public void HideStatusBar() {
//        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

        if (Build.VERSION.SDK_INT < 34) {
            this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }

    @Override
    public void onPrepared(MediaPlayer player) {
       
        player.start();
    }

}