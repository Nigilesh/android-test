package com.coderays.abcdforkids.game;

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

import android.util.DisplayMetrics;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.alphabetBean;
import com.coderays.abcdforkids.utils.App;

import org.json.JSONException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;


public class GameActivity extends AppCompatActivity implements OnPreparedListener {

    private GridView gv;
    private ArrayList<HashMap<String, String>> gameCatOne;
    private ArrayList<HashMap<String, String>> gameCatTwo;
    private ArrayList<HashMap<String, String>> oddGameCat;

    private ArrayList<HashMap<String, String>> masterGameArrayList;
    private ArrayList<HashMap<String, String>> answerGameArrayList;

    private final String[] gameGategory = {"ALPHABET", "BIRDS", "ANIMALS", "VEHICLES", "FRUITS", "VEGETABLES", "SHAPES", "COLORS", "NUMBERS"};
    private String isOdd = "N";
    private String isLogic = "N";
    private String gameTag;
    private MediaPlayer mediaPlayer;
    private boolean isPlayPSound;
    private Button soundbtn;
    private SharedPreferences spref;
    private final Handler handler = new Handler();
    private Runnable runnable;
    private final Handler shandler = new Handler();
    private Runnable srunnable;
    private CustomAdapter adapter;
    private int successSoundPos = -1;
    private String PLAYSUCCESS = "Y";
    boolean ISPREMIUM;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HideStatusBar();
        setContentView(R.layout.game_activity_main);
        App.setCurrentActivity(1, this);


        if (savedInstanceState != null) {
            this.finish();
        } else {
            soundbtn = findViewById(R.id.soundbtn);

            gameTag = getIntent().getStringExtra("gameTag");
//			Log.e(TAG,gameTag);
            isUnlocked();
            ArrayList<HashMap<String, String>> gameObjArrayList = new ArrayList<>();
            gameCatOne = new ArrayList<>();
            gameCatTwo = new ArrayList<>();
            oddGameCat = new ArrayList<>();

            mediaPlayer = new MediaPlayer();

            spref = PreferenceManager.getDefaultSharedPreferences(this);
            isPlayPSound = spref.getBoolean("ALPHABET_PRONOUNCATION_SOUND", true);
            //  Log.e("GameActivity banner",adBanner);


            if (gameTag.equalsIgnoreCase("ODD")) {
//			Log.e(TAG,"ODD");
                isOdd = "Y";
                isLogic = "N";
                //	 soundbtn.setVisibility(View.VISIBLE);
            } else if (gameTag.equalsIgnoreCase("ALPHABET")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getAlphabetGame();
                //	 soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("BIRDS")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getBirdsGame();
                //	 soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("ANIMALS")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getAnimalsGame();
                //	 soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("VEHICLES")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getVehiclesGame();
                //	 soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("FRUITS")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getFruitsGame();
                //	 soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("VEGETABLES")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getVegetablesGame();
                //	 soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("SHAPES")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getShapesGame();
                // soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("COLORS")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getColorsGame();
                // soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("NUMBERS")) {
                isOdd = "N";
                isLogic = "N";
                gameObjArrayList = alphabetBean.getNumbersGame();
                // soundbtn.setVisibility(View.INVISIBLE);
            } else if (gameTag.equalsIgnoreCase("LOGIC")) {
                isOdd = "N";
                isLogic = "Y";
                //soundbtn.setVisibility(View.VISIBLE);
            }

            if (isOdd.equalsIgnoreCase("N") && isLogic.equalsIgnoreCase("N")) {

                ArrayList<HashMap<String, String>> copy = (ArrayList<HashMap<String, String>>) gameObjArrayList.clone();

                alphabetBean.setMasterGameObjArrayList(copy);
                alphabetBean.setGameAnswerArrayList(copy);
                ArrayList<HashMap<String, String>> masterList = alphabetBean.getMasterGameObjArrayList();
                ArrayList<HashMap<String, String>> answerList = alphabetBean.getGameAnswerArrayList();

                masterGameArrayList = (ArrayList<HashMap<String, String>>) masterList.clone();
                answerGameArrayList = (ArrayList<HashMap<String, String>>) answerList.clone();
            }

            setAdapterFunction();
            gv.setOnItemClickListener((arg0, arg1, arg2, arg3) -> {

                ImageView textView = arg1.findViewById(R.id.textView1);
                if (textView.getTag().toString().equals("D")) {
                    if (PLAYSUCCESS.equalsIgnoreCase("Y")) {
                        try {
                            if (successSoundPos == -1 || successSoundPos == 9) {
                                successSoundPos = 0;
                            } else {
                                successSoundPos++;
                            }
                            PlayAlphabetMedia("S");
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                    if (isOdd.equalsIgnoreCase("N") && isLogic.equalsIgnoreCase("N")) {
                        if (answerGameArrayList.size() == 0) {
                            answerGameArrayList = (ArrayList<HashMap<String, String>>) masterGameArrayList.clone();
                        }
                    }
                    setAdapterAfterSuccess();
                } else {
                    try {
                        successSoundPos = -1;
                        PlayAlphabetMedia("D");
                        //replaySound();
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    return;
                }

            });

            if (isPlayPSound) {
                soundbtn.setBackgroundResource(R.drawable.speaker);
            } else {
                soundbtn.setBackgroundResource(R.drawable.speaker_mute);
            }
        }

        Button replay = findViewById(R.id.replay);
        replay.setOnClickListener(this::replaySound);

        Button dummyreplay = findViewById(R.id.dummyreplay);
        dummyreplay.setOnClickListener(this::replaySound);

        Button home = findViewById(R.id.Home);
        home.setOnClickListener(this::Home);

        Button soundbtn = findViewById(R.id.soundbtn);
        soundbtn.setOnClickListener(this::SoundFunction);

        Button randombtn = findViewById(R.id.randombtn);
        randombtn.setOnClickListener(this::GameRandomSet);
        getOnBackPressedDispatcher().addCallback(this, onBackPressedCallback);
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
    }

    private void LogicGame() {

        List<String> gameGategoryList = Arrays.asList(gameGategory);
        Collections.shuffle(gameGategoryList);
        String catOne = gameGategoryList.get(0);
        String catTwo = gameGategoryList.get(1);

        if (catOne.equalsIgnoreCase("ALPHABET")) {
            gameCatOne = alphabetBean.getAlphabetGame();
        } else if (catOne.equalsIgnoreCase("BIRDS")) {
            gameCatOne = alphabetBean.getBirdsGame();
        } else if (catOne.equalsIgnoreCase("ANIMALS")) {
            gameCatOne = alphabetBean.getAnimalsGame();
        } else if (catOne.equalsIgnoreCase("VEHICLES")) {
            gameCatOne = alphabetBean.getVehiclesGame();
        } else if (catOne.equalsIgnoreCase("FRUITS")) {
            gameCatOne = alphabetBean.getFruitsGame();
        } else if (catOne.equalsIgnoreCase("VEGETABLES")) {
            gameCatOne = alphabetBean.getVegetablesGame();
        } else if (catOne.equalsIgnoreCase("SHAPES")) {
            gameCatOne = alphabetBean.getShapesGame();
        } else if (catOne.equalsIgnoreCase("COLORS")) {
            gameCatOne = alphabetBean.getColorsGame();
        } else if (catOne.equalsIgnoreCase("NUMBERS")) {
            gameCatOne = alphabetBean.getNumbersGame();
        }

        if (catTwo.equalsIgnoreCase("ALPHABET")) {
            gameCatTwo = alphabetBean.getAlphabetGame();
        } else if (catTwo.equalsIgnoreCase("BIRDS")) {
            gameCatTwo = alphabetBean.getBirdsGame();
        } else if (catTwo.equalsIgnoreCase("ANIMALS")) {
            gameCatTwo = alphabetBean.getAnimalsGame();
        } else if (catTwo.equalsIgnoreCase("VEHICLES")) {
            gameCatTwo = alphabetBean.getVehiclesGame();
        } else if (catTwo.equalsIgnoreCase("FRUITS")) {
            gameCatTwo = alphabetBean.getFruitsGame();
        } else if (catTwo.equalsIgnoreCase("VEGETABLES")) {
            gameCatTwo = alphabetBean.getVegetablesGame();
        } else if (catTwo.equalsIgnoreCase("SHAPES")) {
            gameCatTwo = alphabetBean.getShapesGame();
        } else if (catTwo.equalsIgnoreCase("COLORS")) {
            gameCatTwo = alphabetBean.getColorsGame();
        } else if (catTwo.equalsIgnoreCase("NUMBERS")) {
            gameCatTwo = alphabetBean.getNumbersGame();
        }
    }

    private void OddGameLogic() {

        List<String> gameGategoryList = Arrays.asList(gameGategory);
        Collections.shuffle(gameGategoryList);
        String catOne = gameGategoryList.get(0);

        if (catOne.equalsIgnoreCase("ALPHABET")) {
            oddGameCat = alphabetBean.getAlphabetGame();
        } else if (catOne.equalsIgnoreCase("BIRDS")) {
            oddGameCat = alphabetBean.getBirdsGame();
        } else if (catOne.equalsIgnoreCase("ANIMALS")) {
            oddGameCat = alphabetBean.getAnimalsGame();
        } else if (catOne.equalsIgnoreCase("VEHICLES")) {
            oddGameCat = alphabetBean.getVehiclesGame();
        } else if (catOne.equalsIgnoreCase("FRUITS")) {
            oddGameCat = alphabetBean.getFruitsGame();
        } else if (catOne.equalsIgnoreCase("VEGETABLES")) {
            oddGameCat = alphabetBean.getVegetablesGame();
        } else if (catOne.equalsIgnoreCase("SHAPES")) {
            oddGameCat = alphabetBean.getShapesGame();
        } else if (catOne.equalsIgnoreCase("COLORS")) {
            oddGameCat = alphabetBean.getColorsGame();
        } else if (catOne.equalsIgnoreCase("NUMBERS")) {
            oddGameCat = alphabetBean.getNumbersGame();
        }

    }

    private void setAdapterFunction() {

        try {
            PlayAlphabetMedia("F");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        gv = findViewById(R.id.gridview);
        int gridCount = 2;
        gv.setNumColumns(gridCount);
        try {

            if (isOdd.equalsIgnoreCase("N") && isLogic.equalsIgnoreCase("N")) {

                ArrayList<HashMap<String, String>> GameArrayListData = new ArrayList<>();
                GameArrayListData.clear();
                int masterGameArrayListLen = masterGameArrayList.size();
                Collections.shuffle(answerGameArrayList);
                Collections.shuffle(masterGameArrayList);

                HashMap<String, String> hashMap = new HashMap<>();
                hashMap.put("word", answerGameArrayList.get(0).get("word"));
                hashMap.put("img", answerGameArrayList.get(0).get("img"));
                hashMap.put("sound", answerGameArrayList.get(0).get("sound"));
                hashMap.put("type", answerGameArrayList.get(0).get("type"));
                if (Objects.requireNonNull(answerGameArrayList.get(0).get("type")).equalsIgnoreCase("N")) {
                    hashMap.put("value", answerGameArrayList.get(0).get("value"));
                }

                hashMap.put("tag", "D");
                GameArrayListData.add(hashMap);

                for (int j = 0; j < masterGameArrayListLen; j++) {

                    if (!Objects.requireNonNull(answerGameArrayList.get(0).get("word")).equalsIgnoreCase(masterGameArrayList.get(j).get("word"))) {
                        if (GameArrayListData.size() != 4) {
                            HashMap<String, String> map = new HashMap<>();
                            map.put("word", masterGameArrayList.get(j).get("word"));
                            map.put("img", masterGameArrayList.get(j).get("img"));
                            map.put("sound", masterGameArrayList.get(j).get("sound"));
                            map.put("type", masterGameArrayList.get(j).get("type"));

                            if (Objects.requireNonNull(masterGameArrayList.get(j).get("type")).equalsIgnoreCase("N")) {
                                map.put("value", masterGameArrayList.get(j).get("value"));
                            }
                            map.put("tag", "S");
                            GameArrayListData.add(map);
                        } else {
                            break;
                        }
                    }
                }
                answerGameArrayList.remove(0);
                Collections.shuffle(GameArrayListData);
                if (adapter != null) {
                    adapter.ReleaseAudio();
                    adapter.ReleaseMemory();
                }
                adapter = new CustomAdapter(this, gridCount, GameArrayListData);
                gv.setAdapter(adapter);
            } else if (isLogic.equalsIgnoreCase("Y")) {
                LogicGame();
                Collections.shuffle(gameCatOne);
                Collections.shuffle(gameCatTwo);
                if (adapter != null) {
                    adapter.ReleaseAudio();
                    adapter.ReleaseMemory();
                }
                adapter = new CustomAdapter(this, gridCount, gameCatOne.get(0), gameCatTwo);
                gv.setAdapter(adapter);

            } else if (isOdd.equalsIgnoreCase("Y")) {
                OddGameLogic();
                Collections.shuffle(oddGameCat);
                if (adapter != null) {
                    adapter.ReleaseAudio();
                    adapter.ReleaseMemory();
                }
                adapter = new CustomAdapter(this, gridCount, oddGameCat.get(0), oddGameCat.get(1));
                gv.setAdapter(adapter);
            }

        } catch (ArrayIndexOutOfBoundsException e) {
            e.printStackTrace();
        }

        DisplayMetrics metrics = this.getResources().getDisplayMetrics();
        int width = metrics.widthPixels;

        ViewGroup.LayoutParams params = gv.getLayoutParams();
        params.height = width;
        gv.setLayoutParams(params);
        PLAYSUCCESS = "Y";
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mediaPlayer != null) {
            mediaPlayer.reset();
        }
        if (adapter != null) {
            adapter.ReleaseAudio();
        }
        //this.finish();

    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("gameTag", gameTag);
    }

    public void PlayAlphabetMedia(String type) throws JSONException {

        try {
            isPlayPSound = spref.getBoolean("ALPHABET_PRONOUNCATION_SOUND", true);
            if (isPlayPSound) {
                if (mediaPlayer != null) {
                    mediaPlayer.reset();
                }
                AudioAttributes audioAttributes = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build();
                mediaPlayer.setAudioAttributes(audioAttributes);
                //   mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                int audioResourceId = 0;

                if (type.equalsIgnoreCase("D"))
                    audioResourceId = this.getResources().getIdentifier("raw/tryagain", null, this.getPackageName());

                if (type.equalsIgnoreCase("F"))
                    audioResourceId = this.getResources().getIdentifier("raw/tapaudio", null, this.getPackageName());

                if (type.equalsIgnoreCase("R"))
                    audioResourceId = this.getResources().getIdentifier("raw/" + alphabetBean.getSoundName(), null, this.getPackageName());

                if (type.equalsIgnoreCase("S")) {
                    if (PLAYSUCCESS.equalsIgnoreCase("Y")) {
                        String[] successSounds = {"good", "excellent", "great", "welldone", "outstanding", "superb", "brilliant", "marvelous", "awesome", "doinggreat"};
                        audioResourceId = this.getResources().getIdentifier("raw/" + successSounds[successSoundPos], null, this.getPackageName());
                        PLAYSUCCESS = "N";
                    }
                }
                AssetFileDescriptor afd = this.getResources().openRawResourceFd(audioResourceId);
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
        } catch (Resources.NotFoundException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPrepared(MediaPlayer player) {

        player.start();
    }

    public void Home(View v) {
        if (mediaPlayer != null) {
            mediaPlayer.reset();
        }
        this.finish();
    }

    public void GameRandomSet(View v) {
        if (mediaPlayer != null) {
            mediaPlayer.reset();
        }
        if (handler != null) {
            handler.removeCallbacks(runnable);
        }
        runnable = () -> {
            if (isOdd.equalsIgnoreCase("N") && isLogic.equalsIgnoreCase("N")) {
                if (answerGameArrayList.size() == 0) {
                    answerGameArrayList = (ArrayList<HashMap<String, String>>) masterGameArrayList.clone();
                }
            }
            setAdapterFunction();
        };
        Objects.requireNonNull(handler).postDelayed(runnable, 300);
    }

    public void setAdapterAfterSuccess() {

        if (shandler != null) {
            shandler.removeCallbacks(srunnable);
        }
        srunnable = this::setAdapterFunction;
        Objects.requireNonNull(shandler).postDelayed(srunnable, 1100);
    }

    public void replaySound(View v) {

        try {
            if (!isPlayPSound) {
                Toast.makeText(getApplicationContext(), "Unmute Speaker", Toast.LENGTH_LONG).show();
            }
            PlayAlphabetMedia("R");
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    public void HideStatusBar() {
//        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        if (Build.VERSION.SDK_INT < 34) {
            this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        App.removeCurrentActivity(1);
        if (isPlayPSound) {
            if (mediaPlayer != null)
                mediaPlayer.reset();
        }
        if (shandler != null) {
            shandler.removeCallbacks(srunnable);
        }
        if (adapter != null) {
            adapter.ReleaseAudio();
            adapter.ReleaseMemory();
            adapter = null;
        }
    }


    OnBackPressedCallback onBackPressedCallback = new OnBackPressedCallback(true) {
        @Override
        public void handleOnBackPressed() {
            System.gc();
            GameActivity.this.finish();
        }
    };

    public void isUnlocked() {

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(this);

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

    }

}
