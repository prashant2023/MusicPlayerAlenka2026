package com.alenkasmartaudioplayer.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.alenkasmartaudioplayer.R;
import com.alenkasmartaudioplayer.models.UnScheduledAdvertisements;

import java.util.ArrayList;


public class UnScheduleAdsAdapter extends RecyclerView.Adapter<UnScheduleAdsAdapter.FriendsAdapterHolder> {
    private final Context context;
    private final ArrayList<UnScheduledAdvertisements> dataBeanList;


    public UnScheduleAdsAdapter(Context context, ArrayList<UnScheduledAdvertisements> dataBeanList) {
        this.context = context;
        this.dataBeanList = dataBeanList;

    }

    @NonNull
    @Override
    public FriendsAdapterHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FriendsAdapterHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.unschedule_ads_list, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull FriendsAdapterHolder holder, int position) {
        UnScheduledAdvertisements receiverPlayerDataBean = dataBeanList.get(position);
        holder.textView.setText(receiverPlayerDataBean.getAdvtName());
    }


    @Override
    public int getItemCount() {
        return dataBeanList.size();
    }


    static class FriendsAdapterHolder extends RecyclerView.ViewHolder {
        private TextView textView;

        public FriendsAdapterHolder(@NonNull View itemView) {
            super(itemView);
            textView = (TextView) itemView.findViewById(R.id.advtname);
        }
    }
}
