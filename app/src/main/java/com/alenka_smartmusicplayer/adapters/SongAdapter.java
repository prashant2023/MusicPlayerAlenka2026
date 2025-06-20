package com.alenka_smartmusicplayer.adapters;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.alenka_smartmusicplayer.models.Songs;
import com.baoyz.swipemenulistview.BaseSwipeListAdapter;
import com.baoyz.swipemenulistview.ContentViewWrapper;

import java.util.ArrayList;

/**
 * Created by ParasMobile on 6/17/2016.
 */
public class SongAdapter extends BaseSwipeListAdapter {
    ArrayList<Songs> SongsModal;
    Context mContext;

    public SongAdapter(Context context, ArrayList<Songs> SongsModal) {
        this.mContext = context;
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
    public ContentViewWrapper getViewAndReusable(final int position, View convertView, ViewGroup parent) {
        final ViewHolder holder;

        LayoutInflater inflater = (LayoutInflater) mContext
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (convertView == null) {

            // get layout from list_item.xml ( Defined Below )
            convertView = inflater.inflate(R.layout.song_list_item, null);
            holder = new ViewHolder();
            holder.textview1 = (TextView) convertView.findViewById(R.id.songtitle);
            holder.textview3 = (TextView) convertView.findViewById(R.id.listsongduration);
            holder.textview2 = (TextView) convertView.findViewById(R.id.songArtist);
            holder.img1 = (ImageView) convertView.findViewById(R.id.music_icon);
            holder.img3 = (ImageView) convertView.findViewById(R.id.playinlistselection);
            holder.img2 = (ImageView) convertView.findViewById(R.id.recyclebin);
            holder.rlBackground = (RelativeLayout) convertView.findViewById(R.id.background);

            holder.textview1.setTextColor(Color.BLACK);
            holder.textview2.setTextColor(Color.DKGRAY);
            holder.textview3.setTextColor(Color.BLACK);
            convertView.setTag(holder);

        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Songs modal = (Songs) getItem(position);
        holder.textview1.setText(modal.getTitle());
        holder.textview2.setText(modal.getAr_Name());
        holder.textview3.setText(modal.getT_Time().substring(3));

        holder.rlBackground.setBackgroundColor(Color.TRANSPARENT);

        holder.img3.setOnClickListener(v -> ((HomeActivity) mContext).showDialogToPlayAnySong(position));

        holder.img2.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = mContext.getSharedPreferences("listviewdelete", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("TitleidDelete", modal.getTitle_Id());
            editor.putString("TitleDelete", modal.getTitle());
            editor.commit();
            ((HomeActivity) mContext).DeleteSongsListView(position);
        });

        return new ContentViewWrapper(convertView, true);
    }

   /* @Override
    public boolean isEnabled(int position) {
        return false;
    }*/

    public static class ViewHolder {

        public TextView textview1, textview2, textview3;
        public ImageView img1, img2, img3;
        RelativeLayout rlBackground;

    }

}