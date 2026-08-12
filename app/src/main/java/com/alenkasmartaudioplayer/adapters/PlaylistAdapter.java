package com.alenkasmartaudioplayer.adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.alenkasmartaudioplayer.R;
import com.alenkasmartaudioplayer.activities.HomeActivity;
import com.alenkasmartaudioplayer.api_manager.DownloadService;
import com.alenkasmartaudioplayer.application.AlenkaMedia;
import com.alenkasmartaudioplayer.mediamanager.PlaylistManager;
import com.alenkasmartaudioplayer.models.Playlist;
import com.alenkasmartaudioplayer.models.Songs;
import java.util.ArrayList;

/**
 * Created by ParasMobile on 6/17/2016.
 */
public class PlaylistAdapter extends BaseAdapter {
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



    @Override
    public int getCount() {
        return playlistModal.size();
    }

    @Override
    public Object getItem(int i) {
        return playlistModal.get(i);
    }


    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        final ViewHolder holder;

        LayoutInflater inflater = (LayoutInflater) context
                .getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        if (view == null) {
            // get layout from list_item.xml ( Defined Below )
            view = inflater.inflate(R.layout.predefineplaylistitem, null);
            holder = new ViewHolder();
            holder.textview = (TextView) view.findViewById(R.id.grid_item_label);
            holder.circularpb = (ProgressBar) view.findViewById(R.id.pbcircularProcessing);
            holder.playIcon = (ImageView) view.findViewById(R.id.play_icon);
            holder.pblayout = (RelativeLayout) view.findViewById(R.id.pblayout);
            holder.layout = (LinearLayout) view.findViewById(R.id.wholelayout);
            holder.tvDownloadPer = (TextView) view.findViewById(R.id.tvDownloadPer);

            view.setTag(holder);
            view.setSelected(true);
            view.setPressed(true);

        } else {
            holder = (ViewHolder) view.getTag();
        }

        final Playlist modal = (Playlist) getItem(i);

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
                ((HomeActivity) context).startDownloadingManualPlayList(i);
            } else {
                ((HomeActivity) context).showDialogToPlayAnyPlaylist(i);
            }
        });
        return view;
    }

    public static class ViewHolder {
        TextView textview, tvDownloadPer;
        ImageView playIcon;
        ProgressBar circularpb;
        RelativeLayout pblayout;
        LinearLayout layout;
    }
}