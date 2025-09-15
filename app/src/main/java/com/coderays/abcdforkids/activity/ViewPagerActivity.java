package com.coderays.abcdforkids.activity;

import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.content.Context;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.content.res.Resources;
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
import com.coderays.abcdforkids.adapter.ViewPagerAdapter;
import com.coderays.abcdforkids.alarm.AlarmOperation;
import com.coderays.abcdforkids.alarm.AlarmReceiver;
import com.coderays.abcdforkids.alphabetBean;
import com.coderays.abcdforkids.utils.App;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;

public class ViewPagerActivity extends BaseActivity implements OnPreparedListener {

    private ViewPager viewPager;
    private ViewPagerAdapter adapter;
    private int itemPosition;
    private int currentItemPosition;
    // int totalItems; 
    private boolean isSlide;
    private boolean isPlayPSound;
    private final Handler mHandler = new Handler();
    private Runnable mFilterTask;
    private JSONArray alphabetArray;
    private ProgressBar progressBar;
    private JSONObject alphabetJsonObj;
    private MediaPlayer mediaPlayer;
    private String SLIDEON = "N";
    private ImageView soundbtn;
    private ImageView slideshow;
    private SharedPreferences spref;
    private int previousState, currentState;
    private String FirstSound = "";
    private boolean isFirstLaunch = true;
    AlarmReceiver alarmReceiver;

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HideStatusBar();
        setContentView(R.layout.viewpager_main);
        //  Log.e("ViewPgrAct","OnCreate()");
        isUnlocked();
        App.setCurrentActivity(0, this);
        spref = PreferenceManager.getDefaultSharedPreferences(this);

        isSlide = spref.getBoolean("ALPHABET_SLIDE_SHOW", false);
        isPlayPSound = spref.getBoolean("ALPHABET_PRONOUNCATION_SOUND", true);
        progressBar = findViewById(R.id.progressBar);
        mediaPlayer = new MediaPlayer();

        JSONObject alphabetObj;
        if (savedInstanceState != null) {
            try {
                alphabetBean.setAlphabetList(new JSONObject(savedInstanceState.getString("AlphabetList")));
            } catch (JSONException e) {

                e.printStackTrace();
            }
            alphabetObj = alphabetBean.getAlphabetList();
        } else {
            alphabetObj = alphabetBean.getAlphabetList();
        }

        try {
            alphabetArray = alphabetObj.getJSONArray("assets");
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Locate the ViewPager in viewpager_main.xml
        viewPager = findViewById(R.id.pager);


        Log.e("TAG", "alphabetArray: " + alphabetArray);

        // Pass results to ViewPagerAdapter Class
        adapter = new ViewPagerAdapter(ViewPagerActivity.this, alphabetArray);

        // Binds the Adapter to the ViewPager
        viewPager.setAdapter(adapter);

        adapter.setOnItemClickListener(this::PlayAgain);

        String values = getIntent().getStringExtra("POSITION");
        itemPosition = Integer.parseInt(values);
        setAlbhabetPosition(itemPosition);


        Button rightBtn = findViewById(R.id.Right);
        rightBtn.setOnClickListener(this::Rightclick);

        soundbtn = findViewById(R.id.soundbtn);
        slideshow = findViewById(R.id.slideshow);
        soundbtn.setOnClickListener(this::SoundFunction);
        slideshow.setOnClickListener(this::SliderFunction);

        Button homeBtn = findViewById(R.id.Home);
        homeBtn.setOnClickListener(this::Home);

        Button leftBtn = findViewById(R.id.Left);
        leftBtn.setOnClickListener(this::Leftclick);

        viewPager.addOnPageChangeListener(new OnPageChangeListener() {

            @Override
            public void onPageSelected(int pos) {

                try {

                    alphabetJsonObj = alphabetArray.getJSONObject(pos);
                    setProgressFun(Integer.parseInt(alphabetJsonObj.getString("progress")));
                    FirstSound = "N";
                    PlayAlphabetMedia(pos, FirstSound);
                    Log.e("PlayAlphabetMedia", "onPageSelected: ");
                    System.gc();

                } catch (NumberFormatException e) {
                    e.printStackTrace();
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onPageScrolled(int position, float arg1, int arg2) {
            }

            @Override
            public void onPageScrollStateChanged(int position) {
                int currentPage = viewPager.getCurrentItem();
                if (currentPage == 0 || currentPage == 285) {
                    previousState = currentState;
                    currentState = position;
                    if (previousState == 1 && currentState == 0) {
                        viewPager.setCurrentItem(currentPage == 0 ? 285 : 0, false);
                    }
                }
            }
        });
        viewPager.setOnTouchListener((v, event) -> {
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
            return false;
        });


        if (isPlayPSound) {
            PlayAlphabetMedia(itemPosition, FirstSound);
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
        outState.putString("AlphabetList", alphabetBean.getAlphabetList().toString());
    }

    public String getAlphabet(int alphabetPos) {
        String[] alphabetArray =
                {
                        "A", "B", "C", "D", "E", "F", "G", "H", "I", "J", "K", "L", "M", "N", "O", "P", "Q", "R", "S", "T", "U", "V", "W", "X", "Y", "Z"
                };
        return alphabetArray[alphabetPos].toLowerCase();
    }

    public void Leftclick(View v) {
        //TrackGoogleAnalyticsEvent("LEFT_BTN","button_press", "left_btn", 0);
        currentItemPosition = viewPager.getCurrentItem() - 1;
        if (currentItemPosition != -1) {
            viewPager.setCurrentItem(currentItemPosition, false);
        } else {
            if (isPlayPSound) {
                if (mediaPlayer != null)
                    mediaPlayer.stop();
            }

            viewPager.setCurrentItem(286, false);
        }

        if (isSlide) {
            slideshow.setBackgroundResource(R.drawable.play);
            spref.edit().putBoolean("ALPHABET_SLIDE_SHOW", false).apply();
            mHandler.removeCallbacks(mFilterTask);
        }
    }

    public void Rightclick(View v) {
        //TrackGoogleAnalyticsEvent("RIGHT_BTN","button_press", "right_btn", 0);
        currentItemPosition = viewPager.getCurrentItem() + 1;
        if (currentItemPosition != 286) {
            viewPager.setCurrentItem(currentItemPosition, false);
        } else {
            if (isPlayPSound) {
                if (mediaPlayer != null)
                    mediaPlayer.stop();
            }
            viewPager.setCurrentItem(0, false);
        }

        if (isSlide) {
            slideshow.setBackgroundResource(R.drawable.play);
            spref.edit().putBoolean("ALPHABET_SLIDE_SHOW", false).apply();
            mHandler.removeCallbacks(mFilterTask);
        }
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

    public void setAlbhabetPosition(int alphabetPosition) {
        switch (alphabetPosition) {
            case 0:
                viewPager.setCurrentItem(0, false);
                break;
            case 1:
                viewPager.setCurrentItem(11, false);
                break;
            case 2:
                viewPager.setCurrentItem(22, false);
                break;
            case 3:
                viewPager.setCurrentItem(33, false);
                break;
            case 4:
                viewPager.setCurrentItem(44, false);
                break;
            case 5:
                viewPager.setCurrentItem(55, false);
                break;
            case 6:
                viewPager.setCurrentItem(66, false);
                break;
            case 7:
                viewPager.setCurrentItem(77, false);
                break;
            case 8:
                viewPager.setCurrentItem(88, false);
                break;
            case 9:
                viewPager.setCurrentItem(99, false);
                break;
            case 10:
                viewPager.setCurrentItem(110, false);
                break;
            case 11:
                viewPager.setCurrentItem(121, false);
                break;
            case 12:
                viewPager.setCurrentItem(132, false);
                break;
            case 13:
                viewPager.setCurrentItem(143, false);
                break;
            case 14:
                viewPager.setCurrentItem(154, false);
                break;
            case 15:
                viewPager.setCurrentItem(165, false);
                break;
            case 16:
                viewPager.setCurrentItem(176, false);
                break;
            case 17:
                viewPager.setCurrentItem(187, false);
                break;
            case 18:
                viewPager.setCurrentItem(198, false);
                break;
            case 19:
                viewPager.setCurrentItem(209, false);
                break;
            case 20:
                viewPager.setCurrentItem(220, false);
                break;
            case 21:
                viewPager.setCurrentItem(231, false);
                break;
            case 22:
                viewPager.setCurrentItem(242, false);
                break;
            case 23:
                viewPager.setCurrentItem(253, false);
                break;
            case 24:
                viewPager.setCurrentItem(264, false);
                break;
            case 25:
                viewPager.setCurrentItem(275, false);
                break;
            case 26:
                viewPager.setCurrentItem(276, false);
                break;
            default:
                break;
        }
    }


    OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            if (isPlayPSound) {
                if (mediaPlayer != null) {
                    mediaPlayer.stop();
                    mediaPlayer.reset();
                    mediaPlayer.release();
                }
                mediaPlayer = null;
            }
            System.gc();
            ViewPagerActivity.this.finish();
        }
    };

    public void SlideShowTimer() {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        mFilterTask = () -> {
            int i = 0;
            currentItemPosition = viewPager.getCurrentItem() + 1;
            if (currentItemPosition != 286) {
                if (i <= adapter.getCount() - 1) {
                    viewPager.setCurrentItem(currentItemPosition, true);
                    mHandler.postDelayed(mFilterTask, 3000);
                    i++;
                }
            } else {
                if (isPlayPSound) {
                    if (mediaPlayer != null)
                        mediaPlayer.stop();
                }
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
        if (isSlide) {
            mHandler.removeCallbacks(mFilterTask);
        }
        App.removeCurrentActivity(0);
    }

    public void setProgressFun(int pValue) {
        progressBar.setProgress(pValue);
    }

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

    public void PlayAlphabetMedia(int pos, String firstSound) {
        Log.d("PlayAlphabetMedia", "PlayAlphabetMedia called");
        try {
            if (isPlayPSound) {
                if (pos != -1) {
                    if (mediaPlayer != null) {
                        mediaPlayer.reset();
                        try {
                            alphabetJsonObj = alphabetArray.getJSONObject(pos);
                            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build();
                            mediaPlayer.setAudioAttributes(audioAttributes);
                            //   mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                            int audioResourceId;
                            if (firstSound.equalsIgnoreCase("N")) {
                                audioResourceId = getApplicationContext().getResources().getIdentifier("raw/" + alphabetJsonObj.getString("sound"), null, ViewPagerActivity.this.getPackageName());
                                Log.d("audioResourceId", "PlayAlphabetMedia: " + audioResourceId);
                            } else {
                                audioResourceId = getApplicationContext().getResources().getIdentifier("raw/" + getAlphabet(itemPosition), null, ViewPagerActivity.this.getPackageName());
                                Log.d("audioResourceId", "PlayAlphabetMedia1: " + audioResourceId);
                            }
                            AssetFileDescriptor afd = getApplicationContext().getResources().openRawResourceFd(audioResourceId);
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
                        } catch (JSONException e1) {
                            e1.printStackTrace();
                        }

                    }
                }
            }
        } catch (Resources.NotFoundException e) {
            e.printStackTrace();
        }
    }


    public void SoundFunction(View v) {
        //TrackGoogleAnalyticsEvent("MUTE_BTN","button_press", "mute", 0);

        SoundSettings();
    }

    public void SoundSettings() {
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

        PlayAlphabetMedia(viewPager.getCurrentItem(), FirstSound);
    }

    public void SliderFunction(View v) {
        // TrackGoogleAnalyticsEvent("PLAY_BTN","button_press", "play", 0);
        SlideShowSettings();
    }

    public void SlideShowSettings() {

        isSlide = spref.getBoolean("ALPHABET_SLIDE_SHOW", false);

        if (isSlide) {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            slideshow.setBackgroundResource(R.drawable.play);
            spref.edit().putBoolean("ALPHABET_SLIDE_SHOW", false).apply();
            mHandler.removeCallbacks(mFilterTask);
        }
        if (!isSlide) {
            slideshow.setBackgroundResource(R.drawable.stop);
            spref.edit().putBoolean("ALPHABET_SLIDE_SHOW", true).apply();
            SlideShowTimer();
        }
        isSlide = spref.getBoolean("ALPHABET_SLIDE_SHOW", false);
    }

    public void PlayAgain(View v) {
        if (isPlayPSound) {
            PlayAlphabetMedia(viewPager.getCurrentItem(), FirstSound);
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