package com.coderays.abcdforkids;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.coderays.abcdforkids.activity.DonateActivity;
import com.coderays.abcdforkids.activity.MainActivity;
import com.coderays.abcdforkids.activity.ViewPagerObjectActivity;
import com.coderays.abcdforkids.adapter.CustomList;

import java.util.ArrayList;
import java.util.HashMap;

public class MyListFragment extends Fragment {
    private MyListFragment.MyListFragmentListener mListener;

    public interface MyListFragmentListener {
        void MyListFragmentInteraction(View view, String listTypeStr);

        void homeActivityInteraction();
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        try {
            mListener = (MyListFragment.MyListFragmentListener) context;
        } catch (ClassCastException e) {
            throw new ClassCastException(context.toString() + " must implement OnFragmentInteractionListener");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.object_dashboard, container, false);

        Log.e("TAG", "📌 MyListFragment onCreateView" );
        ArrayList<HashMap<String, String>> objectArrayList = (ArrayList<HashMap<String, String>>) getArguments().getSerializable("dataList");
        String listTypeStr = getArguments().getString("listTypeStr");

        // Log.e("objectArrayList",listTypeStr+"_"+String.valueOf(objectArrayList));
        CustomList adapter = new CustomList(requireActivity(), objectArrayList);

        ListView listView = view.findViewById(R.id.listView1);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((arg0, arg1, arg2, arg3) -> {

            if (mListener != null) {
                mListener.MyListFragmentInteraction(arg1, listTypeStr);
            }
        });

        ImageView home_btn = view.findViewById(R.id.home_btn);
        home_btn.setOnClickListener(v -> {
            if (mListener != null) {
                mListener.homeActivityInteraction();
            }
        });

        return view;
    }
}
