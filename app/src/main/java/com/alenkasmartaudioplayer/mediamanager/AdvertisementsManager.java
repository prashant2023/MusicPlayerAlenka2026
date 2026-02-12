package com.alenkasmartaudioplayer.mediamanager;

import android.content.Context;
import android.os.Build;

import com.alenkasmartaudioplayer.database.AdvertisementDataSource;
import com.alenkasmartaudioplayer.models.Advertisements;
import com.alenkasmartaudioplayer.utils.Utilities;

import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Locale;

/**
 * Created by love on 12/6/17.
 */
public class AdvertisementsManager {

    private final Context context;

    private AdvertisementDataSource advertisementDataSource = null;

    public AdvertisementsManager(Context context) {

        this.context = context;

        this.advertisementDataSource = new AdvertisementDataSource(this.context);
    }

    public ArrayList<Advertisements> getAdvertisementsToBeDownloaded() {

        try {
            advertisementDataSource.open();
            return advertisementDataSource.getAdvThoseAreNotDownloaded();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            advertisementDataSource.close();
        }
        return null;
    }

    public ArrayList<Advertisements> getAdvertisementsThatAreDownloaded() {

        try {
            advertisementDataSource.open();
            return advertisementDataSource.getAllAdv();

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            advertisementDataSource.close();
        }
        return null;
    }

    public ArrayList<Advertisements> getAdvSchd(String name) {

        try {
            advertisementDataSource.open();
            return advertisementDataSource.getAdvSchd(name);

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            advertisementDataSource.close();
        }
        return null;
    }

    public void advertisementDownloaded(Advertisements advertisements) {
        try {

            advertisementDataSource.open();
            advertisementDataSource.UpdateDownloadStatusAndPath(advertisements);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public long millicheckerads()
    {
        String timeStamp = new SimpleDateFormat("hh:mm aa", Locale.US).format(Calendar.getInstance().getTime());
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat format = new SimpleDateFormat("dd-MMM-yyyy");
        String strDate = format.format(calendar.getTime());
        String play_Adv_Time = strDate + " " + timeStamp;
        String formated_time = Utilities.changeDateFormatForPrayer(play_Adv_Time);
        long timeInMilli = Utilities.getTimeInMilliSecForPrayer(formated_time);
        return timeInMilli;
    }

    public ArrayList<Advertisements> getAdvertisementsForComingTime() {

        try {
            advertisementDataSource.open();
            ArrayList<Advertisements> allAds = advertisementDataSource.getAllAdvstarttime();
            if (allAds.size() > 0) {
                ArrayList<Advertisements> adsForComingTime = new ArrayList<>();
                ArrayList<String> Time = new ArrayList<String>();
                for (Advertisements ad : allAds) {
                    if (ad.getIsTime().equals("1")) {
                        if (ad.getStart_Adv_Time_Millis() >= millicheckerads()) {
                            adsForComingTime.add(ad);
                            Time.add(ad.getsTime());
                        }
                    }
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
                    Collections.sort(adsForComingTime, Comparator.comparing(str -> LocalTime.parse(str.getsTime(), formatter)));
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
