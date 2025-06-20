package com.alenka_smartmusicplayer.interfaces;

import com.alenka_smartmusicplayer.models.Advertisements;
import com.alenka_smartmusicplayer.models.Songs;
import com.alenka_smartmusicplayer.models.UnScheduledAdvertisements;

/**
 * Created by love on 31/5/17.
 */
public interface DownloadListener {

    void onUpdate(long value);

    void downloadCompleted(boolean shouldPlay, Songs songs);

    void advertisementDownloaded(Advertisements advertisements);

    void unScheduledAdvertisementDownloaded(UnScheduledAdvertisements advertisements);

    void startedCopyingSongs(int currentSong, int totalSongs, boolean isFinished);

    void showOfflineDownloadingAlert();

    void finishedDownloadingSongs(int totalSongs);
}
