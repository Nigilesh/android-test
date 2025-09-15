package com.coderays.abcdforkids.utils;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import androidx.preference.PreferenceManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.activity.BrowserActivity;


public class GdprHelper {

    private final Context context;
    private final SharedPreferences pref;

    public GdprHelper(Context context) {
        this.context = context;
        pref = PreferenceManager.getDefaultSharedPreferences(context);

    }
    public void initialise() {
        // Log.e("ConsentStatus","UNKNOWN");

        try {
            if (!getIsGdprAgreed()) {
               // GoogleAnalytics.getInstance(context).setAppOptOut(true);
                if ( context instanceof Activity) {
                    Activity activity = (Activity)context;
                    if (activity!=null && !activity.isFinishing() ) {
                        TermsDialog();
                    }
                }
            }
        }catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    private void TermsDialog() {
        String terms_dialog_desc_en = context.getString(R.string.terms_dialog_desc_en);
        String terms_positive_en = context.getString(R.string.terms_positive_en);
        String terms_neutral_en = context.getString(R.string.terms_neutral_en);

        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(context);
        LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        // LayoutInflater inflater = context.getClass().getLayoutInflater();
        final View dialogView = inflater.inflate(R.layout.custom_exit_dialog, null);
        dialogBuilder.setView(dialogView);
//        dialogBuilder.setIcon(R.mipmap.ic_launcher);
        dialogBuilder.setCancelable(true);
//        dialogBuilder.setTitle(R.string.app_terms);

        final TextView textView = dialogView.findViewById(R.id.exitview);

        textView.setText(terms_dialog_desc_en);
        dialogBuilder.setCancelable(false);

        dialogBuilder.setPositiveButton(terms_positive_en, (dialog, whichButton) -> {
            agreedGdprTerms();
            dialog.cancel();
        });
        dialogBuilder.setNeutralButton(terms_neutral_en, (dialogInterface, i) -> {

            Intent intent_terms = new Intent(context, BrowserActivity.class);
            context.startActivity(intent_terms);

            if (context instanceof Activity) {
                Activity activity = (Activity) context;
                if (activity != null && !activity.isFinishing()) {
                    TermsDialog();
                }
            }
        });
        final AlertDialog alertDialog = dialogBuilder.create();
        alertDialog.show();

        Button pbutton = alertDialog.getButton(DialogInterface.BUTTON_POSITIVE);
        pbutton.setTextColor(ContextCompat.getColor(context, R.color.colorPrimaryDark));
        Button neubutton = alertDialog.getButton(DialogInterface.BUTTON_NEUTRAL);
        neubutton.setTextColor(ContextCompat.getColor(context, R.color.colorPrimaryDark));
    }

    private void agreedGdprTerms() {
        setIsGdprAgreed(true);
    }


    public boolean getIsGdprAgreed() {
        return pref.getBoolean("isGdprAgreed", false);
    }

    public void setIsGdprAgreed(boolean value) {
        pref.edit().putBoolean("isGdprAgreed", value).apply();
    }

}

