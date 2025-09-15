package com.coderays.abcdforkids.game;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;

import com.coderays.abcdforkids.R;
import com.coderays.abcdforkids.activity.BaseActivity;
import com.coderays.abcdforkids.alphabetBean;
import com.coderays.abcdforkids.utils.App;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Objects;

public class GameDashboard extends BaseActivity {


	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		HideStatusBar();
		setContentView(R.layout.game_dashboard);
		App.setCurrentActivity(0,this);

		AppCompatImageView home_btn=findViewById(R.id.home_btn);
		home_btn.setOnClickListener(this::homeActivity);

		ListView listView= findViewById(R.id.listView1);
		DashboardCustomList adapter=new DashboardCustomList(GameDashboard.this);
		listView.setAdapter(adapter);
		listView.setOnItemClickListener((arg0, arg1, arg2, arg3) -> {

			TextView gameName= arg1.findViewById(R.id.gameName);
			String gameTag=gameName.getTag().toString();
			Intent intent=new Intent(GameDashboard.this, GameActivity.class);
			intent.putExtra("gameTag", gameTag);
			startActivity(intent);
		});
		
		new GetGameJSONData().execute();
		
		}
	
	public String readJsonData(){
		String jsonString;
		
		StringBuilder bufferObj = new StringBuilder();
		BufferedReader bufferReader = null;
		
		try {
			String readJSON = "game.json";
			bufferReader = new BufferedReader(new InputStreamReader(getAssets().open(readJSON)));
			String temp;
			while ((temp = bufferReader.readLine()) != null)
				bufferObj.append(temp);
		} 
		catch (IOException e) {
			e.printStackTrace();
		} finally {
			try {
				Objects.requireNonNull(bufferReader).close(); // stop reading
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
		jsonString = bufferObj.toString();
		return jsonString;
	}

	private class GetGameJSONData extends AsyncTask<Void, Void, Void> {

	    @Override
	    protected void onPreExecute() {
	        super.onPreExecute();
	
	    }

	    @Override
	    protected Void doInBackground(Void... arg0) {
	        // Creating service handler class instance
	    	String jsonStr=readJsonData();
			try {
				JSONObject jsonObject=new JSONObject(jsonStr);
				JSONObject Obj=jsonObject.getJSONObject("data");
				
				JSONObject alphabetObj=Obj.getJSONObject("alphabets");
				JSONObject vehiclesObj=Obj.getJSONObject("vehicles");
				JSONObject animalsObj=Obj.getJSONObject("animals");
				JSONObject colorsObj=Obj.getJSONObject("colors");
				JSONObject shapesObj=Obj.getJSONObject("shapes");
				JSONObject fruitsObj=Obj.getJSONObject("fruits");
				JSONObject vegetablesObj=Obj.getJSONObject("vegetables");
				JSONObject numbersObj=Obj.getJSONObject("numbers");
				JSONObject birdsObj=Obj.getJSONObject("birds");


				JSONArray alphabetArray=alphabetObj.getJSONArray("assets");
				JSONArray vehiclesArray=vehiclesObj.getJSONArray("assets");
				JSONArray animalsArray=animalsObj.getJSONArray("assets");
				JSONArray colorsArray=colorsObj.getJSONArray("assets");
				JSONArray shapesArray=shapesObj.getJSONArray("assets");
				JSONArray fruitsArray=fruitsObj.getJSONArray("assets");
				JSONArray vegetablesArray=vegetablesObj.getJSONArray("assets");

				JSONArray numbersArray=numbersObj.getJSONArray("assets");

				JSONArray birdsArray=birdsObj.getJSONArray("assets");
				
				
				int alphabetArrayLen=alphabetArray.length();
				int vehiclesArrayLen=vehiclesArray.length();
				int animalsArrayLen=animalsArray.length();
				int colorsArrayLen=colorsArray.length();
				int shapesArrayLen=shapesArray.length();
				int fruitsArrayLen=fruitsArray.length();
				int vegetablesArrayLen=vegetablesArray.length();
				int numbersArrayLen=numbersArray.length();
				int birdsArrayLen=birdsArray.length();
				
				ArrayList<HashMap<String, String>> alphabetGameArrayList= new ArrayList<>();
				ArrayList<HashMap<String, String>> vehiclesGameArrayList=new ArrayList<>();
				ArrayList<HashMap<String, String>> animalsGameArrayList=new ArrayList<>();
				ArrayList<HashMap<String, String>> colorsGameArrayList=new ArrayList<>();
				ArrayList<HashMap<String, String>> shapesGameArrayList=new ArrayList<>();
				ArrayList<HashMap<String, String>> fruitsGameArrayList=new ArrayList<>();
				ArrayList<HashMap<String, String>> vegetablesGameArrayList=new ArrayList<>();
		    	ArrayList<HashMap<String, String>> numbersGameArrayList=new ArrayList<>();
				ArrayList<HashMap<String, String>>  birdsGameArrayList=new ArrayList<>();

				for (int i = 0; i < birdsArrayLen; i++) {
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= birdsArray.getJSONObject(i);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					birdsGameArrayList.add(map);
				}
				alphabetBean.setBirdsGame(birdsGameArrayList);
				
				for (int i = 0; i < alphabetArrayLen; i++) {					
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= alphabetArray.getJSONObject(i);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					alphabetGameArrayList.add(map); 				
				}			
				alphabetBean.setAlphabetGame(alphabetGameArrayList);
				for (int j = 0; j < vehiclesArrayLen; j++) {
					
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= vehiclesArray.getJSONObject(j);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					vehiclesGameArrayList.add(map);				
				}
				alphabetBean.setVehiclesGame(vehiclesGameArrayList);
				for (int k = 0; k < animalsArrayLen; k++) {
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= animalsArray.getJSONObject(k);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					animalsGameArrayList.add(map);				
				}
				alphabetBean.setAnimalsGame(animalsGameArrayList);
				for (int l = 0; l < colorsArrayLen; l++) {
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= colorsArray.getJSONObject(l);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					colorsGameArrayList.add(map);				
				}
				alphabetBean.setColorsGame(colorsGameArrayList);
				for (int m = 0; m < shapesArrayLen; m++) {
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= shapesArray.getJSONObject(m);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					shapesGameArrayList.add(map);				
				}
				alphabetBean.setShapesGame(shapesGameArrayList);
				for (int n = 0; n < fruitsArrayLen; n++) {
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= fruitsArray.getJSONObject(n);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					fruitsGameArrayList.add(map);				
				}
				alphabetBean.setFruitsGame(fruitsGameArrayList);
				for (int o = 0; o < vegetablesArrayLen; o++) {
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= vegetablesArray.getJSONObject(o);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					vegetablesGameArrayList.add(map);				
				}
				alphabetBean.setVegetablesGame(vegetablesGameArrayList);
				for (int r = 0; r < numbersArrayLen; r++) {
					HashMap<String,String> map=new HashMap<>();
					JSONObject obj= numbersArray.getJSONObject(r);
					String word=obj.getString("word");
					String img=obj.getString("img");
					String sound=obj.getString("sound");
					String type=obj.getString("type");
					String value=obj.getString("value");
					map.put("word", word);
					map.put("img", img);
					map.put("sound", sound);
					map.put("type", type);
					map.put("value", value);
					numbersGameArrayList.add(map);				
				}
				alphabetBean.setNumbersGame(numbersGameArrayList);
				
			} catch (JSONException e) {
				e.printStackTrace();
			}
	        return null;
	    }

	    @Override
	    protected void onPostExecute(Void result) {
	        super.onPostExecute(result);
	    }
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
		App.removeCurrentActivity(0);
	}

	public void homeActivity(View v) {
		this.finish();
	}



}
