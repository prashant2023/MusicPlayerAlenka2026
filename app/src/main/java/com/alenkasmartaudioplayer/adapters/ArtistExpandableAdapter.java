package com.alenkasmartaudioplayer.adapters;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.alenkasmartaudioplayer.R;
import com.alenkasmartaudioplayer.activities.HomeActivity;
import com.alenkasmartaudioplayer.models.Songs;

import java.util.ArrayList;
import java.util.HashMap;

public class ArtistExpandableAdapter extends BaseExpandableListAdapter {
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


    public boolean hasStableIds() {
        return true;
    }

    @Override
    public View getGroupView(int i, boolean b, View view, ViewGroup viewGroup) {
        String headerTitle = (String) getGroup(i);
        if (view == null) {
            LayoutInflater infalInflater = (LayoutInflater) context
                    .getSystemService(
                            Context.LAYOUT_INFLATER_SERVICE);
            view = infalInflater.inflate(R.layout.contentmenuparent,
                    null);
        }
        TextView item = (TextView)view.findViewById(R.id.textviewcontentmenuitem);
        //ImageView imgcv = (ImageView) convertView.findViewById(R.id.contentviewdifficons);
        item.setTypeface(null, Typeface.BOLD);
        item.setText(headerTitle);
        return view;
    }

    @Override
    public View getChildView(int i, int i1, boolean b, View view, ViewGroup viewGroup) {
        LayoutInflater inflater = context.getLayoutInflater();

        if (view == null) {
            view = inflater.inflate(R.layout.searchartistsongitem, null);
        }
        TextView item = (TextView)view.findViewById(R.id.songtitle);
        TextView duration = (TextView) view.findViewById(R.id.listsongduration);
        ImageView imgsong = (ImageView) view.findViewById(R.id.music_icon);
        ImageView imgplaydialog = (ImageView) view.findViewById(R.id.playinsearch);
        ImageView imgbin = (ImageView) view.findViewById(R.id.recyclebin);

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

        return view;
    }

    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }

}