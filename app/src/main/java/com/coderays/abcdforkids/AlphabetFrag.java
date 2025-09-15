package com.coderays.abcdforkids;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AlphabetFrag extends Fragment {


    private AlphabetInteractionListener mListener;

    public interface AlphabetInteractionListener {
        void onAlphabetInteraction(View view);

        void homeActivityInteraction();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            mListener = (AlphabetInteractionListener) context;
        } catch (ClassCastException e) {
            Log.e("TAG", "🥴 AlphabetFrag onAttach: " + e);
            throw new ClassCastException(context + " must implement OnFragmentInteractionListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.alphabet, container, false);
        Log.e("TAG", "📌 AlphabetFrag onCreateView called");

        /*
        ImageView gotohome = view.findViewById(R.id.gotohome);
        gotohome.setOnClickListener(v -> homeActivity());


        TextView letterA = view.findViewById(R.id.letterA);
        letterA.setOnClickListener(this::getAlphabetPosition);

        TextView letterB = view.findViewById(R.id.letterB);
        letterB.setOnClickListener(this::getAlphabetPosition);

        TextView letterC = view.findViewById(R.id.letterC);
        letterC.setOnClickListener(this::getAlphabetPosition);

        TextView letterD = view.findViewById(R.id.letterD);
        letterD.setOnClickListener(this::getAlphabetPosition);

        TextView letterE = view.findViewById(R.id.letterE);
        letterE.setOnClickListener(this::getAlphabetPosition);

        TextView letterF = view.findViewById(R.id.letterF);
        letterF.setOnClickListener(this::getAlphabetPosition);

        TextView letterG = view.findViewById(R.id.letterG);
        letterG.setOnClickListener(this::getAlphabetPosition);

        TextView letterH = view.findViewById(R.id.letterH);
        letterH.setOnClickListener(this::getAlphabetPosition);

        TextView letterI = view.findViewById(R.id.letterI);
        letterI.setOnClickListener(this::getAlphabetPosition);

        TextView letterJ = view.findViewById(R.id.letterJ);
        letterJ.setOnClickListener(this::getAlphabetPosition);

        TextView letterK = view.findViewById(R.id.letterK);
        letterK.setOnClickListener(this::getAlphabetPosition);

        TextView letterL = view.findViewById(R.id.letterL);
        letterL.setOnClickListener(this::getAlphabetPosition);

        TextView letterM = view.findViewById(R.id.letterM);
        letterM.setOnClickListener(this::getAlphabetPosition);

        TextView letterN = view.findViewById(R.id.letterN);
        letterN.setOnClickListener(this::getAlphabetPosition);

        TextView letterO = view.findViewById(R.id.letterO);
        letterO.setOnClickListener(this::getAlphabetPosition);

        TextView letterP = view.findViewById(R.id.letterP);
        letterP.setOnClickListener(this::getAlphabetPosition);

        TextView letterQ = view.findViewById(R.id.letterQ);
        letterQ.setOnClickListener(this::getAlphabetPosition);

        TextView letterR = view.findViewById(R.id.letterR);
        letterR.setOnClickListener(this::getAlphabetPosition);

        TextView letterS = view.findViewById(R.id.letterS);
        letterS.setOnClickListener(this::getAlphabetPosition);

        TextView letterT = view.findViewById(R.id.letterT);
        letterT.setOnClickListener(this::getAlphabetPosition);

        TextView letterU = view.findViewById(R.id.letterU);
        letterU.setOnClickListener(this::getAlphabetPosition);

        TextView letterV = view.findViewById(R.id.letterV);
        letterV.setOnClickListener(this::getAlphabetPosition);

        TextView letterW = view.findViewById(R.id.letterW);
        letterW.setOnClickListener(this::getAlphabetPosition);

        TextView letterX = view.findViewById(R.id.letterX);
        letterX.setOnClickListener(this::getAlphabetPosition);

        TextView letterY = view.findViewById(R.id.letterY);
        letterY.setOnClickListener(this::getAlphabetPosition);

        TextView letterZ = view.findViewById(R.id.letterZ);
        letterZ.setOnClickListener(this::getAlphabetPosition);

        view.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @SuppressWarnings("deprecation")
                    @Override
                    public void onGlobalLayout() {
                        view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    }
                });*/

        Log.e("FRAG_DEBUG", "Inflated view: " + view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageView gotohome = view.findViewById(R.id.gotohome);
        TextView letterA = view.findViewById(R.id.letterA);
        TextView letterB = view.findViewById(R.id.letterB);
        TextView letterC = view.findViewById(R.id.letterC);
        TextView letterD = view.findViewById(R.id.letterD);
        TextView letterF = view.findViewById(R.id.letterF);
        TextView letterE = view.findViewById(R.id.letterE);
        TextView letterG = view.findViewById(R.id.letterG);
        TextView letterH = view.findViewById(R.id.letterH);
        TextView letterI = view.findViewById(R.id.letterI);
        TextView letterJ = view.findViewById(R.id.letterJ);
        TextView letterK = view.findViewById(R.id.letterK);
        TextView letterL = view.findViewById(R.id.letterL);
        TextView letterM = view.findViewById(R.id.letterM);
        TextView letterN = view.findViewById(R.id.letterN);
        TextView letterO = view.findViewById(R.id.letterO);
        TextView letterP = view.findViewById(R.id.letterP);
        TextView letterQ = view.findViewById(R.id.letterQ);
        TextView letterR = view.findViewById(R.id.letterR);
        TextView letterS = view.findViewById(R.id.letterS);
        TextView letterT = view.findViewById(R.id.letterT);
        TextView letterU = view.findViewById(R.id.letterU);
        TextView letterV = view.findViewById(R.id.letterV);
        TextView letterW = view.findViewById(R.id.letterW);
        TextView letterX = view.findViewById(R.id.letterX);
        TextView letterY = view.findViewById(R.id.letterY);
        TextView letterZ = view.findViewById(R.id.letterZ);

        gotohome.setOnClickListener(v -> homeActivity());

        letterA.setOnClickListener(this::getAlphabetPosition);
        letterB.setOnClickListener(this::getAlphabetPosition);
        letterC.setOnClickListener(this::getAlphabetPosition);
        letterD.setOnClickListener(this::getAlphabetPosition);
        letterE.setOnClickListener(this::getAlphabetPosition);
        letterF.setOnClickListener(this::getAlphabetPosition);
        letterG.setOnClickListener(this::getAlphabetPosition);
        letterH.setOnClickListener(this::getAlphabetPosition);
        letterI.setOnClickListener(this::getAlphabetPosition);
        letterJ.setOnClickListener(this::getAlphabetPosition);
        letterK.setOnClickListener(this::getAlphabetPosition);
        letterL.setOnClickListener(this::getAlphabetPosition);
        letterM.setOnClickListener(this::getAlphabetPosition);
        letterN.setOnClickListener(this::getAlphabetPosition);
        letterO.setOnClickListener(this::getAlphabetPosition);
        letterP.setOnClickListener(this::getAlphabetPosition);
        letterQ.setOnClickListener(this::getAlphabetPosition);
        letterR.setOnClickListener(this::getAlphabetPosition);
        letterS.setOnClickListener(this::getAlphabetPosition);
        letterT.setOnClickListener(this::getAlphabetPosition);
        letterU.setOnClickListener(this::getAlphabetPosition);
        letterV.setOnClickListener(this::getAlphabetPosition);
        letterW.setOnClickListener(this::getAlphabetPosition);
        letterX.setOnClickListener(this::getAlphabetPosition);
        letterY.setOnClickListener(this::getAlphabetPosition);
        letterZ.setOnClickListener(this::getAlphabetPosition);

        /*view.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    }
                }
        );*/

    }

    @Override
    public void onResume() {
        super.onResume();

    }

    private void homeActivity() {
        if (mListener != null) {
            mListener.homeActivityInteraction();
        }
    }

    public void getAlphabetPosition(View view) {
        if (mListener != null) {
            mListener.onAlphabetInteraction(view);
        }
    }
}
