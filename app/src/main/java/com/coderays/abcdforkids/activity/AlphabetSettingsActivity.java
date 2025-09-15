package com.coderays.abcdforkids.activity;

import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.MenuItem;
import android.view.WindowManager;

import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.utils.App;
import com.coderays.abcdforkids.AppSettingsFragment;

import java.util.Objects;

public class AlphabetSettingsActivity extends AppCompatActivity {


	@Override
	  public void onCreate(Bundle savedInstanceState) {
	    super.onCreate(savedInstanceState);
		HideStatusBar();
		setContentView(R.layout.settings_fragment);
		App.setCurrentActivity(1,this);
		Objects.requireNonNull(getSupportActionBar()).setDisplayHomeAsUpEnabled(true);
		getFragmentManager().beginTransaction().replace(R.id.fragment_place, new AppSettingsFragment()).commit();
	    }

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		if (item.getItemId() == android.R.id.home) {
			finish();
			return true;
		}
		return super.onOptionsItemSelected(item);
	}
	public void HideStatusBar() {
//		this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
		if (Build.VERSION.SDK_INT < 34) {
			this.getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
		}
	}
	@Override
	protected void onDestroy() {
		super.onDestroy();
		App.removeCurrentActivity(1);
	}
	
	}