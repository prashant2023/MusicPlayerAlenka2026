package com.alenka_smartmusicplayer.adapters;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.models.SubSmartPlaylist;

import java.util.ArrayList;

public class PlaylistlistAdapter extends ArrayAdapter<SubSmartPlaylist> {
    Context context;
    int layoutResourceId;
    ArrayList<SubSmartPlaylist> data = new ArrayList<SubSmartPlaylist>();

    public PlaylistlistAdapter(Context context, int layoutResourceId,
                               ArrayList<SubSmartPlaylist> data) {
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
            holder.txtTitle = (TextView) row.findViewById(R.id.smartplaylistcatname);
            holder.playicon = (ImageView) row.findViewById(R.id.play_icon);
            holder.downloadicon = (ImageView) row.findViewById(R.id.download_iconsmrt);

            row.setTag(holder);
        } else {
            holder = (RecordHolder) row.getTag();
        }

        SubSmartPlaylist item = data.get(position);
        holder.txtTitle.setText(item.getsplPlaylist_Name());


        holder.downloadicon.setOnClickListener(v -> {

            //       ((HomeActivity)context).sendsmartplaylisttoserver(position);

        });
        return row;

    }

    static class RecordHolder {
        TextView txtTitle;
        ImageView playicon;
        ImageView downloadicon;

    }
}
