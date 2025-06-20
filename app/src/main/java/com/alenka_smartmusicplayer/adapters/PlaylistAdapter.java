package com.alenka_smartmusicplayer.adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.alenka_smartmusicplayer.api_manager.DownloadService;
import com.alenka_smartmusicplayer.application.AlenkaMedia;
import com.alenka_smartmusicplayer.mediamanager.PlaylistManager;
import com.alenka_smartmusicplayer.models.Playlist;
import com.alenka_smartmusicplayer.models.Songs;
import com.baoyz.swipemenulistview.BaseSwipeListAdapter;
import com.baoyz.swipemenulistview.ContentViewWrapper;

import java.util.ArrayList;

/**
 * Created by ParasMobile on 6/17/2016.
 */
public class PlaylistAdapter extends BaseSwipeListAdapter {
    public static String cmpplaylistid = "";
    public int t = 0;
    public int currentlyPlayingAt = 0;
    ArrayList<Playlist> playlistModal;
    Context context;
    boolean isSideMenu;
    ListView mListView;

    public PlaylistAdapter(Context context, ArrayList<Playlist> playlistModal, boolean isSideMenu, ListView listView) {
        this.context = context;
        this.playlistModal = playlistModal;
        this.isSideMenu = isSideMenu;
        this.mListView = listView;
    }

    public void setOnClickListener(AdapterView.OnItemClickListener listener) {

        this.mListView.setOnItemClickListener(listener);
    }

    @Override
    public int getCount() {
        return playlistModal.size();
    }

    @Override
    public Object getItem(int position) {
        return playlistModal.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public ContentViewWrapper getViewAndReusable(final int position, View convertView, final ViewGroup viewGroup) {
        final ViewHolder holder;

        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (convertView == null) {
            // get layout from list_item.xml ( Defined Below )
            convertView = inflater.inflate(R.layout.predefineplaylistitem, null);
            holder = new ViewHolder();
            holder.textview = (TextView) convertView.findViewById(R.id.grid_item_label);
            holder.circularpb = (ProgressBar) convertView.findViewById(R.id.pbcircularProcessing);
            holder.playIcon = (ImageView) convertView.findViewById(R.id.play_icon);
            holder.pblayout = (RelativeLayout) convertView.findViewById(R.id.pblayout);
            holder.layout = (LinearLayout) convertView.findViewById(R.id.wholelayout);
            holder.tvDownloadPer = (TextView) convertView.findViewById(R.id.tvDownloadPer);

            convertView.setTag(holder);
            convertView.setSelected(true);
            convertView.setPressed(true);

        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        final Playlist modal = (Playlist) getItem(position);
        if (HomeActivity.arrPlaylists.size() > 0) {
            if (modal.getsplPlaylist_Id().equals(HomeActivity.arrPlaylists.get(0).getsplPlaylist_Id())) {
                holder.layout.setBackground(ContextCompat.getDrawable(context, R.drawable.currentplaylist));
            } else {
                holder.layout.setBackground(ContextCompat.getDrawable(context, R.drawable.mylistshape));
            }
        }

        if (AlenkaMedia.getInstance().isDownloadServiceRunning) {

            if ((DownloadService.songsToBeDownloaded != null) && (DownloadService.songsToBeDownloaded.size() > 0)) {
                String downloadplaylistid = DownloadService.songsToBeDownloaded.get(DownloadService.downloadingFileAtIndex).getSpl_PlaylistId();

                if (modal.getsplPlaylist_Id().equals(downloadplaylistid)) {
                    cmpplaylistid = downloadplaylistid;
                    holder.pblayout.setVisibility(View.VISIBLE);
                    holder.circularpb.setVisibility(View.VISIBLE);
                    holder.tvDownloadPer.setVisibility(View.VISIBLE);
                    holder.playIcon.setVisibility(View.INVISIBLE);
                    holder.circularpb.setProgress((int) HomeActivity.progressvalue);
                    holder.tvDownloadPer.setText(String.format("%d %%", HomeActivity.progressvalue));

                }

                if (!modal.getsplPlaylist_Id().equals(downloadplaylistid)) {
                    PlaylistManager playlistManager = new PlaylistManager(this.context, null);
                    ArrayList<Songs> arrayList = playlistManager.getDownloadedSongsForPlaylist(modal.getsplPlaylist_Id());
                    if (arrayList != null && arrayList.size() > 0) {
                        holder.pblayout.setVisibility(View.INVISIBLE);
                        holder.playIcon.setVisibility(View.VISIBLE);
                        holder.tvDownloadPer.setVisibility(View.INVISIBLE);
                        holder.playIcon.setImageResource(R.drawable.listplaylistplay);
                    } else {
                        holder.playIcon.setImageResource(R.drawable.download);
                        holder.playIcon.setVisibility(View.VISIBLE);
                        holder.circularpb.setVisibility(View.INVISIBLE);
                        holder.tvDownloadPer.setVisibility(View.INVISIBLE);
                    }
                }

            } else {
                PlaylistManager playlistManager = new PlaylistManager(this.context, null);
                ArrayList<Songs> arrayList = playlistManager.getDownloadedSongsForPlaylist(modal.getsplPlaylist_Id());
                if (arrayList != null && arrayList.size() > 0) {
                    holder.pblayout.setVisibility(View.INVISIBLE);
                    holder.playIcon.setVisibility(View.VISIBLE);
                    holder.tvDownloadPer.setVisibility(View.INVISIBLE);
                    holder.playIcon.setImageResource(R.drawable.listplaylistplay);
                } else {
                    holder.playIcon.setImageResource(R.drawable.download);
                    holder.playIcon.setVisibility(View.VISIBLE);
                    holder.circularpb.setVisibility(View.INVISIBLE);
                    holder.tvDownloadPer.setVisibility(View.INVISIBLE);
                }

            }
        } else {
            PlaylistManager playlistManager = new PlaylistManager(this.context, null);
            ArrayList<Songs> arrayList = playlistManager.getDownloadedSongsForPlaylist(modal.getsplPlaylist_Id());
            if (arrayList != null && arrayList.size() > 0) {
                holder.pblayout.setVisibility(View.INVISIBLE);
                holder.playIcon.setVisibility(View.VISIBLE);
                holder.tvDownloadPer.setVisibility(View.INVISIBLE);
                holder.playIcon.setImageResource(R.drawable.listplaylistplay);
            } else {
                holder.playIcon.setImageResource(R.drawable.download);
                holder.playIcon.setVisibility(View.VISIBLE);
                holder.circularpb.setVisibility(View.INVISIBLE);
                holder.tvDownloadPer.setVisibility(View.INVISIBLE);
            }
        }

        holder.textview.setText(modal.getsplPlaylist_Name());

        holder.playIcon.setOnClickListener(v -> {
            Drawable.ConstantState constantState = context.getDrawable(R.drawable.download).getConstantState();
            if (holder.playIcon.getDrawable().getConstantState().equals(constantState)) {
                holder.playIcon.setVisibility(View.INVISIBLE);
                holder.circularpb.setVisibility(View.VISIBLE);
                holder.tvDownloadPer.setVisibility(View.VISIBLE);
                ((HomeActivity) context).startDownloadingManualPlayList(position);
            } else {
                ((HomeActivity) context).showDialogToPlayAnyPlaylist(position);
            }
        });

        return new ContentViewWrapper(convertView, true);
    }

    public static class ViewHolder {
        TextView textview, tvDownloadPer;
        ImageView playIcon;
        ProgressBar circularpb;
        RelativeLayout pblayout;
        LinearLayout layout;
    }
}