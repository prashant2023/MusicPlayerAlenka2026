package com.alenka_smartmusicplayer.adapters;

import android.app.Activity;
import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.alenka_smartmusicplayer.R;

import java.util.List;
import java.util.Map;

public class ContentmenuExpandablelistAdapter extends BaseExpandableListAdapter {
    private Activity context;
    private Map<String, List<String>> laptopCollections;
    private List<String> laptops;

    public ContentmenuExpandablelistAdapter(Activity context, List<String> laptops,
                                            Map<String, List<String>> laptopCollections) {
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


    public View getChildView(final int groupPosition, final int childPosition,
                             boolean isLastChild, View convertView, ViewGroup parent) {
        final String laptop = (String) getChild(groupPosition, childPosition);
        LayoutInflater inflater = context.getLayoutInflater();

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.contentmenuchild, null);
        }
        TextView item = (TextView) convertView.findViewById(R.id.contentmenusubitem);
        item.setText(laptop);
        return convertView;
    }

    public int getChildrenCount(int groupPosition) {
        if (laptopCollections.get(laptops.get(groupPosition)) == null) {
            return 0;
        } else {
            return laptopCollections.get(laptops.get(groupPosition)).size();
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

    public View getGroupView(int groupPosition, boolean isExpanded,
                             View convertView, ViewGroup parent) {

        String laptopName = (String) getGroup(groupPosition);
        if (convertView == null) {
            LayoutInflater infalInflater = (LayoutInflater) context
                    .getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            convertView = infalInflater.inflate(R.layout.contentmenuparent,
                    null);
        }
        TextView item = (TextView) convertView.findViewById(R.id.textviewcontentmenuitem);
        ImageView imgcv = (ImageView) convertView.findViewById(R.id.contentviewdifficons);
        ImageView imgicn = (ImageView) convertView.findViewById(R.id.expdropicon);
        imgicn.setVisibility(View.VISIBLE);
        item.setTypeface(null, Typeface.BOLD);
        item.setText(laptopName);

        if (laptopName.equals("Playlists")) {
            imgcv.setImageResource(R.drawable.myplaylist);
        } else if (laptopName.equals("Schedules")) {
            imgcv.setImageResource(R.drawable.myschedule);
        } else if (laptopName.equals("Songs")) {
            imgcv.setImageResource(R.drawable.mysongs);
        } else if (laptopName.equals("Artists")) {
            imgcv.setImageResource(R.drawable.myaccount);
        } else {
            imgcv.setImageResource(R.drawable.advs);
        }

        if (isExpanded) {
            if (laptopName.equals("Songs") || laptopName.equals("Artists") || laptopName.equals("Ads")) {
                imgicn.setImageResource(R.drawable.more);
            } else {
                imgicn.setImageResource(R.drawable.dwnexp);
            }
        } else {
            imgicn.setImageResource(R.drawable.more);
        }
        return convertView;
    }

    public boolean hasStableIds() {
        return true;
    }


    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return true;
    }
}