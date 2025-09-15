package com.coderays.abcdforkids.adapter;

import java.util.ArrayList;
import java.util.HashMap;

import android.app.Activity;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.coderays.abcdforkids.R;

public class CustomList extends BaseAdapter{

		private final Activity context;	
		ArrayList<HashMap<String,String>> ObjectArrayList;
		ViewHolder viewHolder;
		public CustomList(Activity context,ArrayList<HashMap<String,String>> ObjectArray) {
		this.context = context;
	    this.ObjectArrayList=ObjectArray;

		}

		private static class ViewHolder {
			protected TextView objectName;
		}

		@Override
		public View getView(int position, View view, ViewGroup parent) {
			HashMap<String, String> map= ObjectArrayList.get(position);
			if(view == null){
				LayoutInflater inflater = context.getLayoutInflater();
				view= inflater.inflate(R.layout.custom_listview, null, true);
				viewHolder = new ViewHolder();
				viewHolder.objectName =  view.findViewById(R.id.objectname);
				viewHolder.objectName.setText(map.get("word"));
				viewHolder.objectName.setTag(map.get("index"));				
				viewHolder.objectName.setTextSize(35);
							
				view.setTag(viewHolder);
			}else {
				viewHolder =(ViewHolder) view.getTag();
				viewHolder.objectName.setText(map.get("word"));
				viewHolder.objectName.setTag(map.get("index"));
				viewHolder.objectName.setTextSize(35);
				
			}
			return view;
		}

		@Override
		public int getCount() {
			return ObjectArrayList.size();
		}

		@Override
		public Object getItem(int position) {
			return null;
		}

		@Override
		public long getItemId(int position) {
			return 0;
		}
}