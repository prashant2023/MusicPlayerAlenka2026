package com.alenka_smartmusicplayer.adapters;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.alenka_smartmusicplayer.models.Songs;
import com.baoyz.expandablelistview.BaseSwipeMenuExpandableListAdapter;
import com.baoyz.swipemenulistview.ContentViewWrapper;

import java.util.ArrayList;
import java.util.HashMap;

public class ArtistExpandableAdapter extends BaseSwipeMenuExpandableListAdapter {
    private final Activity context;
    private final HashMap<String, ArrayList<Songs>> laptopCollections;
    private final ArrayList<String> laptops;

    public ArtistExpandableAdapter(Activity context, ArrayList<String> laptops,
                                   HashMap<String, ArrayList<Songs>> laptopCollections) {
        this.context = context;
        this.laptopCollections = laptopCollections;
        this.laptops = laptops;
    }

    public Object getChild(int groupPosition, int childPosition) {

        return laptopCollections.get(laptops.get(groupPosition)).get(childPosition);
    }

    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public ContentViewWrapper getGroupViewAndReUsable(int i, boolean b, View convertView, ViewGroup viewGroup) {
        String headerTitle = (String) getGroup(i);
        // final Songs modal = (Songs)getGroup(groupPosition);
        if (convertView == null) {
            LayoutInflater infalInflater = (LayoutInflater) context
                    .getSystemService(
                            Context.LAYOUT_INFLATER_SERVICE);
            convertView = infalInflater.inflate(R.layout.contentmenuparent,
                    null);
        }
        TextView item = (TextView) convertView.findViewById(R.id.textviewcontentmenuitem);
        //ImageView imgcv = (ImageView) convertView.findViewById(R.id.contentviewdifficons);
        item.setTypeface(null, Typeface.BOLD);
        item.setText(headerTitle);
        return new ContentViewWrapper(convertView, true);
    }

    @Override
    public ContentViewWrapper getChildViewAndReUsable(final int i, final int i1, boolean b, View convertView, ViewGroup viewGroup) {

        LayoutInflater inflater = context.getLayoutInflater();

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.searchartistsongitem, null);
        }
        TextView item = (TextView) convertView.findViewById(R.id.songtitle);
        TextView duration = (TextView) convertView.findViewById(R.id.listsongduration);
        ImageView imgsong = (ImageView) convertView.findViewById(R.id.music_icon);
        ImageView imgplaydialog = (ImageView) convertView.findViewById(R.id.playinsearch);
        ImageView imgbin = (ImageView) convertView.findViewById(R.id.recyclebin);

        Songs modal = (Songs) getChild(i, i1);

        item.setText(modal.getTitle());
        duration.setText(modal.getT_Time().substring(3));

        item.setTextColor(Color.BLACK);
        duration.setTextColor(Color.BLACK);
        imgplaydialog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                ((HomeActivity) context).showDialogToPlayAnySongFromExpand(i, i1);

            }
        });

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
    }

    public int getGroupCount() {
        return laptops.size();
    }

    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public boolean isGroupSwipable(int i) {
        return false;
    }

    @Override
    public boolean isChildSwipable(int i, int i1) {
        return true;
    }

    public boolean hasStableIds() {
        return true;
    }

    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

}