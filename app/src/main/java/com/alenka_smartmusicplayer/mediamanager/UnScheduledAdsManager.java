package com.alenka_smartmusicplayer.mediamanager;

import android.content.Context;


import com.alenka_smartmusicplayer.database.UnScheduledAdsDataSource;
import com.alenka_smartmusicplayer.models.UnScheduledAdvertisements;

import java.sql.SQLException;
import java.util.ArrayList;

/**
 * Created by love on 12/6/17.
 */
public class UnScheduledAdsManager {

    private final Context context;

    private UnScheduledAdsDataSource advertisementDataSource = null;

    public UnScheduledAdsManager(Context context) {

        this.context = context;

        this.advertisementDataSource = new UnScheduledAdsDataSource(this.context);
    }

    public ArrayList<UnScheduledAdvertisements> getUnScheduledAdsToBeDownloaded() {

        try {
            advertisementDataSource.open();
            return advertisementDataSource.getUnScheduledAdsThoseAreNotDownloaded();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            advertisementDataSource.close();
        }
        return null;
    }

    public ArrayList<UnScheduledAdvertisements> getUnScheduledAdsThatAreDownloaded() {

        try {
            advertisementDataSource.open();
            return advertisementDataSource.getAllUnScheduledAds();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            advertisementDataSource.close();
        }
        return null;
    }

    public ArrayList<UnScheduledAdvertisements> getUnScheduledAds(String name) {

        try {
            advertisementDataSource.open();
            return advertisementDataSource.getUnScheduledAds(name);

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            advertisementDataSource.close();
        }
        return null;
    }

    public void UnScheduledAdsDownloaded(UnScheduledAdvertisements advertisements) {
        try {

            advertisementDataSource.open();
            advertisementDataSource.UpdateUnScheduledAdsDownloadStatusAndPath(advertisements);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public ArrayList<UnScheduledAdvertisements> getAUnScheduledAdsForComingTime() {

        try {
            advertisementDataSource.open();
            ArrayList<UnScheduledAdvertisements> allAds = advertisementDataSource.getAllUnScheduledAds();

            if (allAds.size() > 0) {

                ArrayList<UnScheduledAdvertisements> adsForComingTime = new ArrayList<>();

                for (UnScheduledAdvertisements ad : allAds) {
                   // if (ad.getStart_Adv_Time_Millis() >= System.currentTimeMillis()) {
                        adsForComingTime.add(ad);
                 //   }
                }

                return adsForComingTime;
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            advertisementDataSource.close();
        }
        return null;
    }
}
