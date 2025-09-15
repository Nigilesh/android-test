package com.coderays.abcdforkids;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.preference.PreferenceManager;


import com.coderays.abcdforkids.adapter.ObjectHomeCustomList;
import com.coderays.abcdforkids.donate.CheckPurchase;
import com.coderays.abcdforkids.donate.RestorePurchaseListener;
import com.coderays.abcdforkids.game.GameDashboard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

public class MainFragment extends Fragment {

    public boolean ISPREMIUM;

    ObjectHomeCustomList homeCustomList;
    public static final List<String> PremiumList = Arrays.asList("VEGETABLES", "COLORS", "SHAPES", "VEHICLES", "DAYS", "MONTHS", "NUMBERS", "BODYPARTS", "PLACES", "PROFESSIONS", "SOLARSYSTEM", "SIGHTWORDS", "GAMES", "GOODHABITS", "FACTS");

    String TAG = "MainFragment";

    // Define the interface
    public interface OnFragmentInteractionListener {
        void onFragmentInteraction(String data);

        void ViewPagerObjectActivityInteraction(String data);

        void ObjectListActivityInteraction(String data);
    }

    private OnFragmentInteractionListener mListener;

    // Make sure the Activity implements the interface
    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            mListener = (OnFragmentInteractionListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString() + " must implement OnFragmentInteractionListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.activity_main, container, false);
        Log.e(TAG, "📌 MainFragment onCreateView called ");

        BindHomeScreenData(view);

        if (ISPREMIUM) {

//            Log.e("MainFragment", "🛒 ISPREMIUM is true, initializing CheckPurchase...");

            CheckPurchase checkPurchase = new CheckPurchase(requireActivity());
            checkPurchase.InitPurchaseValidation();
//            Log.e("MainFragment", "🛠️ InitPurchaseValidation called");


            checkPurchase.RestorePurchaseListener(
                    new RestorePurchaseListener() {
                        @Override
                        public void RestorePurchaseSuccess() {

//                            Log.e("MainFragment", "✅ RestorePurchaseSuccess callback triggered");

                            if (homeCustomList != null) {
                                if (!requireActivity().isFinishing()) {
//                                    Log.e("MainFragment", "🔓 Purchase validated, unlocking features...");
                                    isUnlocked();
                                    homeCustomList.isUnlocked(requireActivity());
                                    homeCustomList.notifyDataSetChanged();
                                    RemoveBuyProButton(view);
//                                    Log.e("MainFragment", "🧹 BuyProButton removed, UI updated");

                                }
                            }else {
//                                Log.e("MainFragment", "⚠️ homeCustomList is null in RestorePurchaseSuccess");
                            }
                        }

                        @Override
                        public void RestorePurchaseFailure() {
//                            Log.e("MainFragment", "❌ RestorePurchaseFailure callback triggered");
                        }

                        @Override
                        public void RestorePurchaseError() {
//                            Log.e("MainFragment", "❌ RestorePurchaseFailure callback triggered");
                        }

                        @Override
                        public void restoreNoItemAvailable() {
//                            Log.e("MainFragment", "ℹ️ No purchases found to restore");
                        }
                    }
            );

        }else {
//            Log.e("MainFragment", "🚫 ISPREMIUM is false — skipping purchase validation");
        }

        return view;
    }

    public void BindHomeScreenData(View view) {
        ArrayList<HashMap<String, String>> ObjectHomeScreenList = new ArrayList<>();

        String[] ObjList = {"Alphabets", "Animals", "Birds", "Fruits", "Vegetables", "Colors", "Shapes", "Vehicles", "Days", "Months", "Numbers", "Body Parts", "Places", "Professions", "Solar System", "Sight\nWords", "Games", "Good\nHabits", "Interesting\nFacts"};
        String[] ObjTagList = {"ALPHABETS", "ANIMALS", "BIRDS", "FRUITS", "VEGETABLES", "COLORS", "SHAPES", "VEHICLES", "DAYS", "MONTHS", "NUMBERS", "BODYPARTS", "PLACES", "PROFESSIONS", "SOLARSYSTEM", "SIGHTWORDS", "GAMES", "GOODHABITS", "FACTS"};
        String[] ObjLogoList = {"alphabets_btn", "animals_btn", "birds_btn", "fruits_btn", "vegetables_btn", "colors_btn", "shapes_btn", "vehicles_btn", "weeks_btn", "months_btn", "numbers_btn", "bodyparts_btn", "places_btn", "profession_btn", "solar_btn", "sightwords_btn", "games_btn", "habits_btn", "facts_btn"};

        int ObjListLen = ObjList.length;
        for (int i = 0; i < ObjListLen; i++) {
            HashMap<String, String> map = new HashMap<>();
            map.put("ObjList", ObjList[i]);
            map.put("ObjTagList", ObjTagList[i]);
            map.put("ObjLogoList", ObjLogoList[i]);
            ObjectHomeScreenList.add(map);
        }

        homeCustomList = new ObjectHomeCustomList(this.requireActivity(), ObjectHomeScreenList);

        ListView homeListView = view.findViewById(R.id.homeListView);

        ImageView appshare = view.findViewById(R.id.appshare);
        appshare.setOnClickListener(v -> sendDataToActivity("OpenShare"));

        ImageView settingsbtn = view.findViewById(R.id.settingsbtn);
        settingsbtn.setOnClickListener(v -> sendDataToActivity("Opensetting"));

        homeListView.setAdapter(homeCustomList);

//        Log.e("MainFragment", "homeCustomList: " + ObjectHomeScreenList);

        homeListView.setOnItemClickListener((arg0, arg1, arg2, arg3) -> {
            // setSelectedIndex = arg2;
            LinearLayout categoryLayout = arg1.findViewById(R.id.categoryContainer);
            String categoryTagStr = categoryLayout.getTag().toString().trim();

            Log.e("MainFragment", categoryTagStr +" is Click");

            if (!PremiumList.contains(categoryTagStr) || ISPREMIUM) {

                if (categoryTagStr.equalsIgnoreCase("alphabets")) {
                    sendDataToActivity("alphabetActivity");
                } else if (categoryTagStr.equalsIgnoreCase("GAMES")) {
                    Intent intent = new Intent(this.requireActivity(), GameDashboard.class);
                    startActivity(intent);
                } else if (
                        categoryTagStr.equals("MONTHS") ||
                                categoryTagStr.equals("DAYS") ||
                                categoryTagStr.equals("NUMBERS") ||
                                categoryTagStr.equals("BODYPARTS") ||
                                categoryTagStr.equals("SOLARSYSTEM") ||
                                categoryTagStr.equals("GOODHABITS") ||
                                categoryTagStr.equals("FACTS")
                ) {
                    if (mListener != null) {
                        mListener.ViewPagerObjectActivityInteraction(categoryTagStr);
                    }
                } else {
                    if (mListener != null) {
                        mListener.ObjectListActivityInteraction(categoryTagStr);
                    }
                }
            } else {
                sendDataToActivity("DonateActivity");
            }
        });

        BindDonateAction(view);
    }

    public void BindDonateAction(View view) {

        final ImageView donateBtn = view.findViewById(R.id.removeads);

        donateBtn.setOnLongClickListener(arg0 -> {
            sendDataToActivity("DonateActivity");
            return true;
        });
        donateBtn.setOnClickListener(v -> {
            sendDataToActivity("showDonateInfoDialog");

        });

        RemoveBuyProButton(view);
    }

    public void RemoveBuyProButton(View view) {
        isUnlocked();
        sendDataToActivity("isUnlocked");
        ImageView removeads = view.findViewById(R.id.removeads);
        if (removeads != null) {
            if (ISPREMIUM) {
                removeads.setVisibility(View.INVISIBLE);
            } else {
                removeads.setVisibility(View.VISIBLE);
            }
        }
    }

    private void sendDataToActivity(String section) {
        if (mListener != null) {
            mListener.onFragmentInteraction(section);
        }
    }

    public void isUnlocked() {

//        Log.e(TAG, "📞 isUnlocked function is called");

        SharedPreferences preferences = PreferenceManager.getDefaultSharedPreferences(requireContext());

        String adSettings = preferences.getString("ADSETTINGS", "");

        if (!adSettings.trim().isEmpty()) {
            preferences.edit().putBoolean("IS_OLD_USER", true).apply();
        } else {
            preferences.edit().putBoolean("IS_OLD_USER", false).apply();
        }

        ISPREMIUM = preferences.getBoolean("IS_PREMIUM", false);
//        Log.e("MainFragment", "isUnlocked ISPREMIUM: " + ISPREMIUM);

        if (!ISPREMIUM) {
            ISPREMIUM = preferences.getBoolean("IS_DONATED", false);
        }
        if (!ISPREMIUM) {
            ISPREMIUM = preferences.getBoolean("IS_OLD_USER", false);
        }

    }

}