package com.alenka_smartmusicplayer.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.models.SmartPlaylist;

import java.util.ArrayList;

public class PlaylistGridAdapter extends BaseAdapter {
    private ArrayList<SmartPlaylist> listCountry;
    private Activity activity;

    public PlaylistGridAdapter(Activity activity, ArrayList<SmartPlaylist> listCountry) {
        super();
        this.listCountry = listCountry;
        this.activity = activity;
    }

    @Override
    public int getCount() {
        // TODO Auto-generated method stub
        return listCountry.size();
    }

    @Override
    public Object getItem(int position) {
        // TODO Auto-generated method stub
        return listCountry.get(position);
    }

    @Override
    public long getItemId(int position) {
        // TODO Auto-generated method stub
        return 0;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        // TODO Auto-generated method stub
        ViewHolder view;
        LayoutInflater inflator = activity.getLayoutInflater();

        if (convertView == null) {
            view = new ViewHolder();
            convertView = inflator.inflate(R.layout.predefinegridplaylistitems, null);

            view.txtViewTitle = (TextView) convertView.findViewById(R.id.grid_text);
            //view.imgViewFlag=
            convertView.setTag(view);
        } else {
            view = (ViewHolder) convertView.getTag();
        }

        view.txtViewTitle.setText(listCountry.get(position).getsplPlaylist_Name());
        //  view.imgViewFlag.setImageResource(listFlag.get(position));

        return convertView;
    }

    public static class ViewHolder {
        public ImageView imgViewFlag;
        public TextView txtViewTitle;
    }
}