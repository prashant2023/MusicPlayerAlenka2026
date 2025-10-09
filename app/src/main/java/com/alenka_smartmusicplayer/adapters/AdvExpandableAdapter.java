package com.alenka_smartmusicplayer.adapters;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.alenka_smartmusicplayer.models.Advertisements;
import com.baoyz.expandablelistview.BaseSwipeMenuExpandableListAdapter;
import com.baoyz.swipemenulistview.ContentViewWrapper;

import java.util.ArrayList;
import java.util.HashMap;

public class AdvExpandableAdapter extends BaseSwipeMenuExpandableListAdapter {
    private final Activity context;
    private final HashMap<Advertisements, ArrayList<Advertisements>> laptopCollections;
    private final ArrayList<Advertisements> laptops;

    public AdvExpandableAdapter(Activity context, ArrayList<Advertisements> laptops,
                                HashMap<Advertisements, ArrayList<Advertisements>> laptopCollections) {
        this.context = context;
        this.laptopCollections = laptopCollections;
        this.laptops = laptops;
    }

    public Object getChild(int groupPosition, int childPosition) {
        return laptopCollections.get(getGroup(groupPosition)).get(childPosition);
        // return laptopCollections.get(laptops.get(groupPosition)).get(childPosition);
        /*if (childPosition < laptopCollections.get(getGroup(groupPosition)).size()) {
            return laptopCollections.get(getGroup(groupPosition)).get(childPosition);
        } else {
            return laptops.get(childPosition - laptopCollections.get(getGroup(groupPosition)).size());
        }*/
    }

    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @OptIn(markerClass = UnstableApi.class) @Override
    public ContentViewWrapper getGroupViewAndReUsable(int i, boolean b, View convertView, ViewGroup viewGroup) {
        if (convertView == null) {
            LayoutInflater inflater = (LayoutInflater) context
                    .getSystemService(
                            Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.advertisementlistitem,
                    null);
        }

        Advertisements modal = (Advertisements) getGroup(i);
        TextView item = (TextView) convertView.findViewById(R.id.advtname);
        // TextView advttype = (TextView) convertView.findViewById(R.id.txt3songs);
        ImageView imgplaydialog = (ImageView) convertView.findViewById(R.id.playadvt);

        item.setText(modal.getAdvtName());
        //  advttype.setText(modal.getPlayingType());
        item.setTextColor(Color.BLACK);
        imgplaydialog.setOnClickListener(v -> ((HomeActivity) context).showDialogForAds(i));

        return new ContentViewWrapper(convertView, true);
    }

    @Override
    public ContentViewWrapper getChildViewAndReUsable(int i, int i1, boolean b, View convertView, ViewGroup groupPosition) {
        if (convertView == null) {

            LayoutInflater inflater = (LayoutInflater) context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = inflater.inflate(R.layout.advertisementschdedit,
                    null);

            TextView tvAdName = (TextView) convertView.findViewById(R.id.tvAdName);
            TextView tvStartDate = (TextView) convertView.findViewById(R.id.tvStartDate);
            TextView tvEndDate = (TextView) convertView.findViewById(R.id.tvEndDate);
            TextView tvCategory = (TextView) convertView.findViewById(R.id.tvCategory);
            TextView tvPlayingType = (TextView) convertView.findViewById(R.id.tvPlayingType);
            TextView tvPlayingSequence = (TextView) convertView.findViewById(R.id.tvPlayingSequence);

            Advertisements modal = (Advertisements) getChild(i, i1);
            tvAdName.setText(modal.getAdvtName());
            tvStartDate.setText(modal.getsDate());
            tvEndDate.setText(modal.geteDate());
            tvPlayingType.setText(modal.getPlayingType());

            if (modal.getIsSong().equals("1")) {
                tvCategory.setText("Play Every X Song");
                tvPlayingSequence.setText("Play After " + modal.getTotalSongs() + " Song");
            } else if (modal.getIsMinute().equals("1")) {
                tvCategory.setText("Play Every X Minute");
                tvPlayingSequence.setText("Play After " + modal.getTotalMinutes() + " Minute");
            } else if (modal.getIsTime().equals("1")) {
                tvCategory.setText("Play At");
                tvPlayingSequence.setText("Play At " + modal.getsTime());
            }
        }

        return new ContentViewWrapper(convertView, true);
    }

    public int getChildrenCount(int groupPosition) {
        try {
            return laptopCollections.get(laptops.get(groupPosition)).size();
        } catch (Exception e) {
            e.getCause();
            e.getLocalizedMessage();
            return 0;
        }
    }

    public Object getGroup(int groupPosition) {
        return laptops.get(groupPosition);
        //  return   (Advertisements) laptopCollections.keySet().toArray()[groupPosition];
    }

    public int getGroupCount() {
        return laptopCollections.size();
    }

    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public boolean isGroupSwipable(int i) {
        return true;
    }

    @Override
    public boolean isChildSwipable(int i, int i1) {
        return true;
    }

    public boolean hasStableIds() {
        return false;
    }

    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

}

