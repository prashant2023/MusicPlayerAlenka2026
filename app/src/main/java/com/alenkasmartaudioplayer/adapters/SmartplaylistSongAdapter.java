package com.alenkasmartaudioplayer.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alenkasmartaudioplayer.R;
import com.alenkasmartaudioplayer.activities.HomeActivity;
import com.alenkasmartaudioplayer.models.Songs;


import java.util.ArrayList;
public class SmartplaylistSongAdapter extends BaseAdapter {
    ArrayList<Songs> SongsModal;
    Context context;

    public SmartplaylistSongAdapter(Context context, ArrayList<Songs> SongsModal) {
        this.context = context;
        this.SongsModal = SongsModal;
    }

    public void remove(int position) {
        SongsModal.remove(position);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return SongsModal.size();
    }

    @Override
    public Object getItem(int position) {
        return SongsModal.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        final SmartplaylistSongAdapter.ViewHolder holder;

        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (view == null) {
            view= inflater.inflate(R.layout.smartsong_list_item, null);
            holder = new SmartplaylistSongAdapter.ViewHolder();
            holder.textview1 = (TextView) view.findViewById(R.id.songtitlesmrt);
            holder.textview3 = (TextView) view.findViewById(R.id.listsongdurationsmrt);
            holder.textview2 = (TextView) view.findViewById(R.id.songArtistsmrt);
            holder.img1 = (ImageView) view.findViewById(R.id.music_icon);
            holder.img3 = (ImageView) view.findViewById(R.id.playinlistselectionsmrt);
            holder.img2 = (ImageView) view.findViewById(R.id.recyclebin);
            holder.rlBackground = (RelativeLayout) view.findViewById(R.id.background);

            holder.textview1.setTextColor(Color.BLACK);
            holder.textview2.setTextColor(Color.DKGRAY);
            holder.textview3.setTextColor(Color.BLACK);
            view.setTag(holder);

        } else {
            holder = (SmartplaylistSongAdapter.ViewHolder) view.getTag();
        }
        final Songs modal = (Songs) getItem(i);

        holder.textview1.setText(modal.getTitle());
        holder.textview2.setText(modal.getAr_Name());
        holder.textview3.setText(modal.getT_Time().substring(3));

        holder.rlBackground.setBackgroundColor(Color.TRANSPARENT);

        holder.img3.setOnClickListener(v -> ((HomeActivity) context).showDialogToPlayAnySong(i));

        holder.img2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // SharedPreferences sharedPreferences = context.getSharedPreferences("listviewdelete", Context.MODE_PRIVATE);
                // SharedPreferences.Editor editor = sharedPreferences.edit();
                // editor.putString("TitleidDelete", modal.getTitle_Id());
                // editor.putString("TitleDelete", modal.getTitle());
                // editor.commit();
                // ((HomeActivity)context).deletesongslistview(position);

            }
        });
        return view;
    }



   /* @Override
    public boolean isEnabled(int position) {
        return false;
    }*/

    public class ViewHolder {

        public TextView textview1, textview2, textview3;
        public ImageView img1, img2, img3;
        RelativeLayout rlBackground;

    }
}
