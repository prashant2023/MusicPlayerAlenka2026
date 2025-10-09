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

import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.alenka_smartmusicplayer.models.Songs;
import com.baoyz.swipemenulistview.BaseSwipeListAdapter;
import com.baoyz.swipemenulistview.ContentViewWrapper;

import java.util.ArrayList;

public class SearchAdapter extends BaseSwipeListAdapter {
    ArrayList<Songs> SongsModal;
    Context context;

    public SearchAdapter(Context context, ArrayList<Songs> SongsModal) {
        this.context = context;
        this.SongsModal = SongsModal;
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

    @OptIn(markerClass = UnstableApi.class) @Override
    public ContentViewWrapper getViewAndReusable(final int i, View convertView, ViewGroup viewGroup) {
        final SearchAdapter.ViewHolder holder;

        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (convertView == null) {
            // get layout from list_item.xml ( Defined Below )
            convertView = inflater.inflate(R.layout.song_list_item, null);

            holder = new ViewHolder();
            holder.textview1 = (TextView) convertView.findViewById(R.id.songtitle);
            holder.textview3 = (TextView) convertView.findViewById(R.id.listsongduration);
            holder.textview2 = (TextView) convertView.findViewById(R.id.songArtist);
            holder.img1 = (ImageView) convertView.findViewById(R.id.playinlistselection);
            holder.img2 = (ImageView) convertView.findViewById(R.id.recyclebin);

            holder.rlBackground = (RelativeLayout) convertView.findViewById(R.id.background);

            holder.textview1.setTextColor(Color.BLACK);
            holder.textview2.setTextColor(Color.DKGRAY);
            holder.textview3.setTextColor(Color.BLACK);
            convertView.setTag(holder);

        } else {
            holder = (SearchAdapter.ViewHolder) convertView.getTag();
        }
        final Songs modal = (Songs) getItem(i);

        holder.textview1.setText(modal.getTitle());
        holder.textview2.setText(modal.getAr_Name());
        holder.textview3.setText(modal.getT_Time().substring(3));

        holder.rlBackground.setBackgroundColor(Color.TRANSPARENT);

        holder.img1.setOnClickListener(v -> ((HomeActivity) context).showDialogToPlayAnySong(i));

        holder.img2.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = context.getSharedPreferences("listviewdelete", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("TitleidDelete", modal.getTitle_Id());
            editor.putString("TitleDelete", modal.getTitle());
            editor.commit();
            ((HomeActivity) context).DeleteSongsListView(i);

        });
        return new ContentViewWrapper(convertView, true);
    }

    public static class ViewHolder {
        public TextView textview1, textview2, textview3;
        public ImageView img1, img2;
        RelativeLayout rlBackground;
    }
}
