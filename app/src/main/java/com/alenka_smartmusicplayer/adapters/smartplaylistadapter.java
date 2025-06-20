package com.alenka_smartmusicplayer.adapters;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.models.SmartPlaylist;

import java.util.ArrayList;

public class smartplaylistadapter extends ArrayAdapter<SmartPlaylist> {
    Context context;
    int layoutResourceId;
    ArrayList<SmartPlaylist> data = new ArrayList<SmartPlaylist>();

    public smartplaylistadapter(Context context, int layoutResourceId,
                                ArrayList<SmartPlaylist> data) {
        super(context, layoutResourceId, data);
        this.layoutResourceId = layoutResourceId;
        this.context = context;
        this.data = data;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        View row = convertView;
        RecordHolder holder = null;

        if (row == null) {
            LayoutInflater inflater = ((Activity) context).getLayoutInflater();
            row = inflater.inflate(layoutResourceId, parent, false);

            holder = new RecordHolder();
            holder.txtTitle = (TextView) row.findViewById(R.id.txtplaylistdisp);


            row.setTag(holder);
        } else {
            holder = (RecordHolder) row.getTag();
        }

        SmartPlaylist item = data.get(position);
        holder.txtTitle.setText(item.getsplPlaylist_Name());


        return row;

    }

    static class RecordHolder {
        TextView txtTitle;


    }
}
