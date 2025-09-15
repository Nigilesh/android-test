package com.coderays.abcdforkids.game;

import android.app.Activity;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.coderays.abcdforkids.R;

import java.io.IOException;
import java.io.InputStream;

public class DashboardCustomList extends BaseAdapter {

    private final Activity context;
    private final String[] img = {"g_odd.webp", "g_alphabets.webp", "g_birds.webp", "g_animals.webp", "g_vehicles.webp", "g_fruits.webp", "g_vegetables.webp", "g_shapes.webp", "g_color.webp", "g_numbers.webp", "g_logic.webp"};
    private final String[] name = {"Choose the odd", "Play with alphabets", "Play with  birds", "Play with  animals", "Play with vehicles",
            "Play with fruits", "Play with vegetables", "Play with shapes", "Play with  colors", "Play with numbers", "Logic"};
    private final String[] tag = {"ODD", "ALPHABET", "BIRDS", "ANIMALS", "VEHICLES", "FRUITS", "VEGETABLES", "SHAPES", "COLORS", "NUMBERS", "LOGIC"};


    public DashboardCustomList(Activity context) {
        this.context = context;
    }

    private static class ViewHolder {
        protected TextView objectName;
        protected ImageView objectImage;
    }

    @Override
    public View getView(int position, View view, ViewGroup parent) {

        ViewHolder viewHolder;
        if (view == null) {
            LayoutInflater inflater = context.getLayoutInflater();
            view = inflater.inflate(R.layout.game_list_item, null, true);
            viewHolder = new ViewHolder();
            viewHolder.objectName = view.findViewById(R.id.gameName);
            viewHolder.objectName.setText(name[position]);
            viewHolder.objectName.setTag(tag[position]);

            viewHolder.objectImage = view.findViewById(R.id.gameImage);
            viewHolder.objectImage.setImageBitmap(getBitmapFromAsset(img[position]));

            view.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) view.getTag();
            viewHolder.objectName.setText(name[position]);
            viewHolder.objectImage.setImageBitmap(getBitmapFromAsset(img[position]));
            viewHolder.objectName.setTag(tag[position]);

        }
        return view;
    }

    @Override
    public int getCount() {
        
        return name.length;
    }

    @Override
    public Object getItem(int position) {
        
        return null;
    }

    @Override
    public long getItemId(int position) {
        
        return 0;
    }
    private Drawable getImageFromAsset(String strName) {
        Drawable d = null;
        // load image from asset folder
        try {
            // get input stream
            InputStream ims = context.getAssets().open(strName);
            // load image as Drawable
            d = Drawable.createFromStream(ims, null);
            // set image to ImageView
        }
        catch(IOException e) {
            e.printStackTrace();
        }
        return d;
    }
    private Bitmap getBitmapFromAsset(String strName) {
        AssetManager assetManager = context.getAssets();
        InputStream istr = null;
        try {
            istr = assetManager.open(strName);
        } catch (IOException e) {
            e.printStackTrace();

        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inDither = false;                     //Disable Dithering mode
        opts.inPurgeable = true;                   //Tell to gc that whether it needs free memory, the Bitmap can be cleared
        opts.inInputShareable = true;              //Which kind of reference will be used to recover the Bitmap data after being clear, when it will be used in the future
        opts.inTempStorage = new byte[32 * 1024];
        return BitmapFactory.decodeStream(istr, null, opts);
    }
}