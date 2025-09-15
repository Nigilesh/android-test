package com.coderays.abcdforkids.activity;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;

import com.coderays.abcdforkids.R;

/**
 * Created by coderays on 7/29/2016.
 */
public class UpdateActivity extends Activity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        HideStatusBar();
        setContentView(R.layout.update_layout);

        ImageView gotops=findViewById(R.id.gotoplaystore);
        gotops.setOnClickListener(this::GoToPlayStore);

        ImageView close=findViewById(R.id.close);
        close.setOnClickListener(this::CloseUpdate);
    }

    public void CloseUpdate(View v)
    {
        this.finish();
    }
    public void HideStatusBar() {
        this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);

    }
    public void GoToPlayStore(View v)
    {
        startActivity(new Intent("android.intent.action.VIEW").setData(Uri.parse("market://details?id="+getApplicationContext().getPackageName())));
    }
}
