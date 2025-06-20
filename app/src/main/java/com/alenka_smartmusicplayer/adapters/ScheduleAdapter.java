package com.alenka_smartmusicplayer.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.models.ViewSchedulePlaylist;
import com.baoyz.swipemenulistview.BaseSwipeListAdapter;
import com.baoyz.swipemenulistview.ContentViewWrapper;

import java.util.ArrayList;

public class ScheduleAdapter extends BaseSwipeListAdapter {
    Context context;
    int layoutResourceId;
    ArrayList<ViewSchedulePlaylist> data = new ArrayList<ViewSchedulePlaylist>();

    public ScheduleAdapter(Context context, int layoutResourceId,
                           ArrayList<ViewSchedulePlaylist> data) {

        this.layoutResourceId = layoutResourceId;
        this.context = context;
        this.data = data;
    }

    @Override
    public int getCount() {
        return data.size();
    }

    @Override
    public Object getItem(int position) {
        return data.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public ContentViewWrapper getViewAndReusable(final int position, View convertView, final ViewGroup viewGroup) {

        RecordHolder holder;

        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (convertView == null) {
            convertView = inflater.inflate(layoutResourceId, null);
            holder = new RecordHolder();
            holder.txtTitle = (TextView) convertView.findViewById(R.id.viewplaylistdisp);
            holder.txtStarttime = (TextView) convertView.findViewById(R.id.viewsttime);
            holder.txtEndTime = (TextView) convertView.findViewById(R.id.viewettime);
            holder.txtweekid = (TextView) convertView.findViewById(R.id.viewweekday);

            convertView.setTag(holder);
        } else {
            holder = (RecordHolder) convertView.getTag();
        }

        ViewSchedulePlaylist item = data.get(position);
        holder.txtTitle.setText(item.getsplPlaylist_Name());
        holder.txtStarttime.setText("Start:" + item.getStartTime());
        holder.txtEndTime.setText("End:" + item.getEndTime());
        holder.txtweekid.setText("Day:" + item.getweekid());


        return new ContentViewWrapper(convertView, true);
    }

    public static class RecordHolder {
        TextView txtTitle, txtStarttime, txtEndTime, txtweekid;
    }

}
