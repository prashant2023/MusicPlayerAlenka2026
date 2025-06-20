package com.alenka_smartmusicplayer.alarm_manager;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;

import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;

import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.alenka_smartmusicplayer.application.AlenkaMedia;
import com.alenka_smartmusicplayer.database.PrayerDataSource;
import com.alenka_smartmusicplayer.interfaces.PlaylistLoaderListener;
import com.alenka_smartmusicplayer.mediamanager.AdvertisementsManager;
import com.alenka_smartmusicplayer.mediamanager.PlaylistManager;
import com.alenka_smartmusicplayer.models.Advertisements;
import com.alenka_smartmusicplayer.models.Playlist;
import com.alenka_smartmusicplayer.models.Prayers;
import com.alenka_smartmusicplayer.utils.AlenkaMediaPreferences;
import com.alenka_smartmusicplayer.utils.SharedPreferenceUtil;
import com.alenka_smartmusicplayer.utils.Utilities;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Created by love on 3/6/17.
 */
public class PlaylistWatcher implements PlaylistLoaderListener {
    public static final int NO_PLAYLIST = 0;
    public static final int PLAYLIST_PRESENT = 1;

    public static final int PLAYLIST_CHANGE = 2;
    /******************currentPlaylistID***********************
     * ID of the playlist currently playing.
     **********************************************************/
    public static String currentPlaylistID = "";
    /*******************ADVERTISEMENT_TIME_COUNTER*******************
     * ADVERTISEMENT_TIME_COUNTER is used to check the time for an ad
     * to play. Initial value is 0 and after every 10 seconds the value
     * is increased to 10 seconds(in milliseconds). When the value becomes
     * equal to TIME_AFTER_ADVERTISEMENT_SHOULD_PLAY we play the advertisement.
     ****************************************************************/
    public static long ADVERTISEMENT_TIME_COUNTER = 0;
    /******************PLAY_AD_AFTER_SONGS****************************
     * This variable is used when ADVERTISEMENT_TYPE is of type 2
     * that is when advertisement is to be played after a number
     * songs have played.
     *****************************************************************/
    public static int PLAY_AD_AFTER_SONGS = -1;
    /****************PLAY_AD_AFTER_SONGS_COUNTER************************
     * This variable is used to keep track the number of songs that have been
     * played. After value of this variable reaches PLAY_AD_AFTER_SONGS we play
     * an ad and this value is reset to 0.
     *******************************************************************/
    public static int PLAY_AD_AFTER_SONGS_COUNTER = 0;
    /****************PLAYLIST_TIMER_CHECK_TIMER************************
     * This is the value in seconds in which the handler runs every mentioned
     * seconds.
     *******************************************************************/
    public static long PLAYLIST_TIMER_CHECK_TIMER = 1;
    /****************ADVERTISEMENT_PLAY_TIME************************
     * When advertisement is of type isTime. This variable will keep
     * track of the time on which the next song advertisement is to be
     * played.
     ******************************************************************/
    public static String ADVERTISEMENT_PLAY_TIME = "";
    public static long Prayer_PLAY_TIME = 0;
    public static long END_Pray = 0;
    public static String STOP_MUSIC_ADHAN = "";
    public static String Prayer_END_TIME = "";
    /*****************currentDayOfTheWeek************************
     * This variable indicates the current day of week as an integer.
     * For ex 1 for Monday 2 for Tuesday and so on.
     ***********************************************************/
    private static int currentDayOfTheWeek = -1;
    private static int UPDATE_PLAYER_STATUS_TIME = 600 * 1000; //15 minutes 900
    private static long UPDATE_PLAYER_STATUS_TIMER = 0;
    private static int CHECK_PENDING_DOWNLOADS_TIME = 600 * 1000; //15 minutes 900
    private static long CHECK_PENDING_DOWNLOADS_TIMER = 0;
    private static String ADVERTISEMENT_TYPE1 = "";
    private static String ADVERTISEMENT_TYPE2 = "";
    private static String ADVERTISEMENT_TYPE3 = "";
    private static int TIME_AFTER_ADVERTISEMENT_SHOULD_PLAY = -1;
    /*************************ADVERTISEMENT_TIME********************
     * ADVERTISEMENT_TIME indicates the number of minutes(in milliseconds)
     * after which the ad will play. Default value is 1 and actual value we
     * get from server.
     ****************************************************************/
    private static int ADVERTISEMENT_TIME = 1;
    private static int currentlyPlayingAdAtIndex = 0;
    private static int currentlyPlayingPrayAtIndex = 0;
    private static int currentlyEndPrayAtIndex = 0;
    public long milliSec;
    public String formattedDate = "";

    public int t = 0;
    public String playlistId = "";
    Context context;
    ArrayList<Advertisements> advertisements;
    ArrayList<Prayers> prayers;
    ArrayList<Prayers> prayersEndTime;
    private String isplayazaan = "";
    /**********************************************************
     * Handler that checks the playlists time. This runs every
     * 10 second
     ***********************************************************/
    private Handler mHandler = null;
    /***********************************************************
     * This handler is used to run the mHandler in background.
     ************************************************************/
    private HandlerThread mHandlerThread = null;
    private long IsPlaylistFind = 0;

    private String cTime = "";
    private String cDate = "";
    private PlaylistStatusListener playlistStatusListener;
    private ArrayList<Playlist> playlistsAll = new ArrayList<>();
    private boolean isPaused = false;

    public void setContext(Context context) {
        this.context = context;
        setAdvertisements();
        setPrayersStartTime();
        setPrayersEndTime();
    }

    public void setPlaylistStatusListener(PlaylistStatusListener playlistStatusListener) {
        this.playlistStatusListener = playlistStatusListener;
    }

    @Override
    public void startedGettingPlaylist() {

    }

    @Override
    public void finishedGettingPlaylist() {

    }

    @Override
    public void errorInGettingPlaylist(Exception exception) {

    }

    @Override
    public void recordSaved(boolean isSaved) {

    }

    @Override
    public void tokenUpdatedOnServer() {

    }

    private String changeDateFormat(String startTime) {
        DateFormat readFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss aa", Locale.US);
        DateFormat writeFormat = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US);
        Date date = null;
        try {
            date = readFormat.parse(startTime);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        if (date != null) {
            formattedDate = writeFormat.format(date);
        }
        return formattedDate;
    }

    public long getTimeInMilliSec(String startTime) {
        SimpleDateFormat sdf1 = new SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale.US);
        try {
            Date mDate = sdf1.parse(startTime);
            milliSec = mDate.getTime();
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(mDate);

        } catch (ParseException e) {
            e.printStackTrace();
        }

        return milliSec;
    }

    public void setWatcher() {
        mHandlerThread = new HandlerThread("HandlerThread");
        mHandlerThread.start();
        mHandler = new Handler(mHandlerThread.getLooper());
        mHandler.postDelayed(runnable, 1000 * PLAYLIST_TIMER_CHECK_TIMER);
    }

    public void pausePlaylistWatcher() {
        isPaused = true;
    }

    public void resumePlaylistWatcher() {
        isPaused = false;
        mHandler.postDelayed(runnable, 1000 * PLAYLIST_TIMER_CHECK_TIMER);
    }

    public void cancelWatcher() {

        if (mHandler != null)
            mHandler.removeCallbacks(runnable);
    }

    Runnable runnable = new Runnable() {
        @OptIn(markerClass = UnstableApi.class) @Override
        public void run() {

            if (PlaylistWatcher.this.playlistStatusListener != null) {
                PlaylistWatcher.this.playlistStatusListener.refreshPlayerControls();
            }

            if (ADVERTISEMENT_TYPE1.equals("1")) { //isMinuteAdvertisement
                ADVERTISEMENT_TIME_COUNTER = ADVERTISEMENT_TIME_COUNTER + (500 * PLAYLIST_TIMER_CHECK_TIMER);

                long minutes = TimeUnit.MILLISECONDS.toMinutes(ADVERTISEMENT_TIME_COUNTER);
                long seconds = TimeUnit.MILLISECONDS.toSeconds(ADVERTISEMENT_TIME_COUNTER);

                long totalMinutes = TimeUnit.MILLISECONDS.toMinutes(ADVERTISEMENT_TIME);

               /* Logger.e("Total time = " + totalMinutes);
                Logger.e("Current time in seconds = " + seconds);
                Logger.e("Current time in minutes = " + minutes);
*/
                if (ADVERTISEMENT_TIME_COUNTER == ADVERTISEMENT_TIME) {
                    SimpleDateFormat sdf = new SimpleDateFormat("hh:mm aa", Locale.US);
                    String currentTime = sdf.format(new Date());

                    String betweenStartTime = SharedPreferenceUtil.getStringPreference(context,
                            AlenkaMediaPreferences.total_minute_start_time);

                    String betweenEndTime = SharedPreferenceUtil.getStringPreference(context,
                            AlenkaMediaPreferences.total_minute_end_time);

                    long currentTimeMillis = convertAMPMtoMilliseconds(currentTime);
                    long startTimeInMillis = convertAMPMtoMilliseconds(betweenStartTime);
                    long endTimeInMillis = convertAMPMtoMilliseconds(betweenEndTime);

                    if (PlaylistWatcher.this.playlistStatusListener != null) {
                        if (currentTimeMillis >= startTimeInMillis && currentTimeMillis <= endTimeInMillis) {
                            HomeActivity.getInstance().gblTypetag = "Min";
                            PlaylistWatcher.this.playlistStatusListener.playAdvertisement(HomeActivity.arrAdvertisementsMin, "1");
                        }
                    }
                }
            }

            if (ADVERTISEMENT_TYPE3.equals("3")) {// Play At

                String timeStamp = new SimpleDateFormat("hh:mm aa", Locale.US).format(Calendar.getInstance().getTime());

                if (timeStamp.equals(ADVERTISEMENT_PLAY_TIME)) {
                    SimpleDateFormat sdf = new SimpleDateFormat("hh:mm aa", Locale.US);
                    String currentTime = sdf.format(new Date());

                    String betweenStartTime = SharedPreferenceUtil.getStringPreference(context,
                            AlenkaMediaPreferences.total_playAt_start_time);

                    String betweenEndTime = SharedPreferenceUtil.getStringPreference(context,
                            AlenkaMediaPreferences.total_playAt_end_time);

                    long currentTimeMillis = convertAMPMtoMilliseconds(currentTime);
                    long startTimeInMillis = convertAMPMtoMilliseconds(betweenStartTime);
                    long endTimeInMillis = convertAMPMtoMilliseconds(betweenEndTime);

                    if (currentTimeMillis >= startTimeInMillis && currentTimeMillis <= endTimeInMillis) {
                        if (PlaylistWatcher.this.playlistStatusListener != null) {
                            HomeActivity.getInstance().gblTypetag = "Fixed";
                            PlaylistWatcher.this.playlistStatusListener.playAdvertisement(HomeActivity.arrAdvertisementsFixed, "3");
                        }

                        currentlyPlayingAdAtIndex++;

                        if (advertisements.size() - 1 >= currentlyPlayingAdAtIndex) {

                            String playAdAtTime = advertisements.get(currentlyPlayingAdAtIndex).getsTime();

                            if (playAdAtTime != null) {
                                ADVERTISEMENT_PLAY_TIME = playAdAtTime;
                            }
                        } else {
                            ADVERTISEMENT_PLAY_TIME = "";
                        }
                    }
                }
            }

            try {
                if (!STOP_MUSIC_ADHAN.equals("") && !STOP_MUSIC_ADHAN.equals("At the Adhan")) {
                    String timeStampoffmusic = new SimpleDateFormat("hh:mm aa", Locale.US).format(Calendar.getInstance().getTime());
                    if (timeStampoffmusic.equals(STOP_MUSIC_ADHAN)) {
                        if (PlaylistWatcher.this.playlistStatusListener != null) {
                            ((HomeActivity) context).pauseplayer();
                            STOP_MUSIC_ADHAN = "";
                        }
                    }
                }
            } catch (Exception e) {
                e.getCause();
            }

            String timeStamppraystart = new SimpleDateFormat("hh:mm aa", Locale.US).format(Calendar.getInstance().getTime());
            String strDate = "01-Jan-1900";
            String play_Pry_Time = strDate + " " + timeStamppraystart;
            String formated_time = Utilities.changeDateFormatForPrayer(play_Pry_Time);
            long timeStampprayerStart = Utilities.getTimeInMilliSecForPrayer(formated_time);

            if (HomeActivity.pryStrtCounter == 0) {
                if (Prayer_PLAY_TIME != 0) {
                    if ((timeStampprayerStart >= Prayer_PLAY_TIME) && (timeStampprayerStart < END_Pray)) {
                        if (PlaylistWatcher.this.playlistStatusListener != null) {
                            isplayazaan = SharedPreferenceUtil.getStringPreference(context, AlenkaMediaPreferences.Is_PlayAzan);

                            HomeActivity.pryStrtCounter = 1;
                            if (isplayazaan.equals("1")) {
                                try {
                                    TimeUnit.SECONDS.sleep(1);
                                } catch (InterruptedException e) {
                                    e.getCause();
                                }
                                if (HomeActivity.pryStrtCounter == 1) {
                                    ((HomeActivity) context).playAzaan();
                                }
                            } else {
                                PlaylistWatcher.this.playlistStatusListener.playprayer();
                            }
                        }
                    }
                }
            }

            if (prayers != null && prayers.size() > 0) {
                if (Prayer_PLAY_TIME != 0) {
                    if (prayers.get(currentlyPlayingPrayAtIndex).getEnd_time_in_milli_prayer() < timeStampprayerStart) {
                        currentlyPlayingPrayAtIndex++;
                        Long playPrayAtTime = null;
                        Long endtime = null;
                        if (prayers.size() - 1 >= currentlyPlayingPrayAtIndex) {
                            playPrayAtTime = prayers.get(currentlyPlayingPrayAtIndex).getStart_time_in_milli_prayer();
                            endtime = prayers.get(currentlyPlayingPrayAtIndex).getEnd_time_in_milli_prayer();
                            String stopmusbfadhan = prayers.get(currentlyPlayingPrayAtIndex).getBeforeStart_Prayer_Time();
                            if (playPrayAtTime != null) {
                                Prayer_PLAY_TIME = playPrayAtTime;
                                STOP_MUSIC_ADHAN = stopmusbfadhan;
                                END_Pray = endtime;
                            }
                        } else {
                            Prayer_PLAY_TIME = 0;
                            END_Pray = 0;
                            STOP_MUSIC_ADHAN = "";
                        }
                        HomeActivity.pryStrtCounter = 0;
                    }
                }
            }

            String timeStampprayend = new SimpleDateFormat("hh:mm aa", Locale.US).format(Calendar.getInstance().getTime());

            if (timeStampprayend.equals(Prayer_END_TIME)) {

                if (PlaylistWatcher.this.playlistStatusListener != null) {
                    PlaylistWatcher.this.playlistStatusListener.stopprayer();
                }

                currentlyEndPrayAtIndex++;
                if (prayersEndTime.size() - 1 >= currentlyEndPrayAtIndex) {

                    String endPrayAtTime = prayersEndTime.get(currentlyEndPrayAtIndex).getEnd_Prayer_Time();

                    if (endPrayAtTime != null) {
                        Prayer_END_TIME = endPrayAtTime;
                    }
                } else {
                    Prayer_END_TIME = "";
                }
            }

            UPDATE_PLAYER_STATUS_TIMER = UPDATE_PLAYER_STATUS_TIMER + (1000 * PLAYLIST_TIMER_CHECK_TIMER);

            if (UPDATE_PLAYER_STATUS_TIMER == UPDATE_PLAYER_STATUS_TIME) {

                if (PlaylistWatcher.this.playlistStatusListener != null) {
                    PlaylistWatcher.this.playlistStatusListener.shouldUpdateTimeOnServer();
                }

                UPDATE_PLAYER_STATUS_TIMER = 0;
            }

            CHECK_PENDING_DOWNLOADS_TIMER = CHECK_PENDING_DOWNLOADS_TIMER + 1000 * PLAYLIST_TIMER_CHECK_TIMER;

            if (CHECK_PENDING_DOWNLOADS_TIME == CHECK_PENDING_DOWNLOADS_TIMER) {

                if (PlaylistWatcher.this.playlistStatusListener != null) {
                    PlaylistWatcher.this.playlistStatusListener.checkForPendingDownloads();
                }

                CHECK_PENDING_DOWNLOADS_TIMER = 0;
            }

            if (currentDayOfTheWeek == -1) {
                currentDayOfTheWeek = Utilities.getCurrentDayNumber();
            }

            String currentDate = Utilities.currentDate();
            int playlistStatus = -1;

            if (!cDate.equals(currentDate)) {
                cDate = currentDate;
                playlistsAll = new PlaylistManager(context, null).getAllTempPlaylistInPlayingOrderfrCurrentDay();
                if ((playlistsAll != null) && (!playlistsAll.isEmpty())) {
                    int g = playlistsAll.size();
                    Utilities.showToast(context, "Temp" + g);
                } else {
                    playlistsAll = new PlaylistManager(context, null).getAllPlaylistInPlayingOrderfrCurrentDay();
                    Utilities.showToast(context, "Normal");
                }
            }

            Calendar calender = Calendar.getInstance();
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss aaa", Locale.US);
            String time = simpleDateFormat.format(calender.getTime());

            String array[] = time.split("\\s+");
            time = array[1] + " " + array[2];

            String plcurrentTime = changeDateFormat("1/1/1900" + " " + time);
            long currenttimeinmilli = getTimeInMilliSec(plcurrentTime);

            if ((playlistsAll != null) && (!playlistsAll.isEmpty())) {
                for (int ipl = 0; ipl < playlistsAll.size(); ipl++) {
                    long currentStarttimeinmilli = playlistsAll.get(ipl).getStart_Time_In_Milli();

                    if ((currenttimeinmilli == currentStarttimeinmilli)) {
                        currentDayOfTheWeek = Utilities.getCurrentDayNumber();
                        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
                        List<ActivityManager.RunningAppProcessInfo> runningAppProcessInfo = am.getRunningAppProcesses();
                        for (int i = 0; i < runningAppProcessInfo.size(); i++) {
                            if (runningAppProcessInfo.get(i).processName.equals("com.alenka_smartmusicplayer")) {
                                android.os.Process.killProcess(runningAppProcessInfo.get(i).pid);
                                break;
                            }
                        }
                    }
                }
            }

            String currentTime = Utilities.currentTimeHHMM();
            Calendar calender1;
            SimpleDateFormat simpleDateFormat1;
            String time1;
            if (!cTime.equals(currentTime)) {
                cTime = currentTime;
                if ((playlistsAll == null) || (playlistsAll.size() == 0)) {
                    cDate = "";
                    Utilities.showToast(context, "Showing Null Playlist");

                } else if (playlistsAll.size() > 0) {

                    calender1 = Calendar.getInstance();
                    simpleDateFormat1 = new SimpleDateFormat("dd/MM/yyyy hh:mm:ss aaa", Locale.US);
                    time1 = simpleDateFormat1.format(calender1.getTime());

                    String array1[] = time1.split("\\s+");
                    time1 = array1[1] + " " + array1[2];

                    String plcurrentTime1 = changeDateFormat("1/1/1900" + " " + time1);

                    // Here change the Date & Time in Milliseconds

                    long currenttimeinmilli1 = getTimeInMilliSec(plcurrentTime1);
                   // Log.e("Current", "Time: " + currenttimeinmilli1);

                    for (int ipl = 0; ipl < playlistsAll.size(); ipl++) {
                        long currentStartTimeInMilli = playlistsAll.get(ipl).getStart_Time_In_Milli();
                        long currentEndTimeInMilli = playlistsAll.get(ipl).getEnd_Time_In_Milli();

                       /* Log.e("Current", "Start Time: " + playlistsAll.get(ipl).getStart_time());
                        Log.e("Current", "End Time: " + playlistsAll.get(ipl).getEnd_time());
                        Log.e("Current", "Start Time Milli: " + currentStartTimeInMilli);
                        Log.e("Current", "End Time Milli: " + currentEndTimeInMilli);
*/
                        //RR 8 Dec
                        if ((currenttimeinmilli1 != playlistsAll.get(ipl).getStart_Time_In_Milli())) {
                            playlistId = playlistsAll.get(ipl).getsplPlaylist_Id();
                            break;
                        } else {
                            playlistId = "";
                        }
                    }
                }

                if (playlistId.equals("")) {
                    playlistStatus = NO_PLAYLIST;
                    IsPlaylistFind = 0;
                    currentPlaylistID = "";
                    AlenkaMedia.playlistStatus = NO_PLAYLIST;
                    if (playlistStatusListener != null) {
                        playlistStatusListener.onPlaylistStatusChanged(NO_PLAYLIST);
                    }
                } else {

                    if (currentPlaylistID.equals("")) {
                        currentPlaylistID = playlistId;
                    }

                    if (!currentPlaylistID.equals(playlistId)) {
                        if (playlistStatusListener != null) {
                            currentPlaylistID = playlistId;
                            playlistStatusListener.onPlaylistStatusChanged(PLAYLIST_CHANGE);
                        }
                        playlistStatus = PLAYLIST_PRESENT;
                    }

                    if (IsPlaylistFind == 0) {
                        IsPlaylistFind = 1;
                        playlistStatus = PLAYLIST_PRESENT;
                        AlenkaMedia.playlistStatus = playlistStatus;
                        if (playlistStatusListener != null) {
                            playlistStatusListener.onPlaylistStatusChanged(playlistStatus);
                        }
                    }
                }
                if (AlenkaMedia.playlistStatus == -12) {
                    AlenkaMedia.playlistStatus = playlistStatus;
                }
            }

            if (!isPaused)
                mHandler.postDelayed(runnable, 1000 * PLAYLIST_TIMER_CHECK_TIMER);
        }
    };

    private long convertAMPMtoMilliseconds(String time) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm aa", Locale.US);
            Date date = sdf.parse(time);
            if (date != null) {
                return date.getTime();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0; // Return 0 in case of parsing error or invalid time format
    }

    public void setAdvertisements() {

        String advertisementTypeMinute = SharedPreferenceUtil.getStringPreference(this.context,
                AlenkaMediaPreferences.is_Minute_Adv);

        String advertisementTypeSong = SharedPreferenceUtil.getStringPreference(this.context,
                AlenkaMediaPreferences.is_song_Adv);

        String advertisementTypeTime = SharedPreferenceUtil.getStringPreference(this.context,
                AlenkaMediaPreferences.is_Time_Adv);


        if (advertisementTypeMinute != null && !advertisementTypeMinute.equals("")) {
            ADVERTISEMENT_TYPE1 = "1";

            String timeAfterAdvertisement = SharedPreferenceUtil.getStringPreference(this.context,
                    AlenkaMediaPreferences.total_minute_after_adv_play);

            if (timeAfterAdvertisement != null && !timeAfterAdvertisement.equals("")) {
                TIME_AFTER_ADVERTISEMENT_SHOULD_PLAY = Integer.valueOf(timeAfterAdvertisement);
                ADVERTISEMENT_TIME = TIME_AFTER_ADVERTISEMENT_SHOULD_PLAY * 60000;
            }
        }

        if (advertisementTypeSong != null && !advertisementTypeSong.equals("")) {
            ADVERTISEMENT_TYPE2 = "2";
            String playSongsAfterAdvertisement = SharedPreferenceUtil.getStringPreference(this.context,
                    AlenkaMediaPreferences.total_Songs);
            if (playSongsAfterAdvertisement.equals("")) {

            } else {
                PLAY_AD_AFTER_SONGS = Integer.valueOf(playSongsAfterAdvertisement);
            }
        }

        if (advertisementTypeTime != null && !advertisementTypeTime.equals("")) {
            ADVERTISEMENT_TYPE3 = "3";
            advertisements = new AdvertisementsManager(PlaylistWatcher.this.context).getAdvertisementsForComingTime();
            if ((advertisements != null) && (advertisements.size() > 0)) {

                String playAdAtTime = advertisements.get(currentlyPlayingAdAtIndex).getsTime();

                if (playAdAtTime != null) {
                    ADVERTISEMENT_PLAY_TIME = playAdAtTime;
                }
            }
        }
    }

    public void setPrayersStartTime() {
        if (prayers != null) {
            prayers.clear();
            STOP_MUSIC_ADHAN = "";
            Prayer_PLAY_TIME = 0;
            END_Pray = 0;
        }
        if (Prayer_PLAY_TIME == 0) {
            if (prayers == null) {
                prayers = new PrayerDataSource(PlaylistWatcher.this.context).getPrayerscomingStartingTime(Utilities.currentDateformatPrayer());
            }
            if ((prayers != null) && (prayers.size() > 0)) {
                currentlyPlayingPrayAtIndex = 0;
                Long playPrayAtTime = prayers.get(currentlyPlayingPrayAtIndex).getStart_time_in_milli_prayer();
                String stopmusbfadhan = prayers.get(currentlyPlayingPrayAtIndex).getBeforeStart_Prayer_Time();

                Long endPrayAtTime = prayers.get(currentlyPlayingPrayAtIndex).getEnd_time_in_milli_prayer();
                if (playPrayAtTime != null) {
                    Prayer_PLAY_TIME = playPrayAtTime;
                    END_Pray = endPrayAtTime;
                    STOP_MUSIC_ADHAN = stopmusbfadhan;
                }
            }
        }
    }

    public void setPrayersEndTime() {
        if (prayersEndTime != null) {
            Prayer_END_TIME = "";
        }
        if (Prayer_END_TIME.equals("")) {
            if (prayersEndTime == null) {
                prayersEndTime = new PrayerDataSource(PlaylistWatcher.this.context).getPrayersEndingTime(Utilities.currentDateformatPrayer());
            }

            if ((prayersEndTime != null) && (prayersEndTime.size() > 0)) {
                currentlyEndPrayAtIndex = 0;
                String EndPrayAtTime = prayersEndTime.get(currentlyEndPrayAtIndex).getEnd_Prayer_Time();
                if (EndPrayAtTime != null) {
                    Prayer_END_TIME = EndPrayAtTime;
                }
            }
        }
    }

    public interface PlaylistStatusListener {
        void onPlaylistStatusChanged(int status);

        void shouldUpdateTimeOnServer();

        void playAdvertisement(ArrayList<Advertisements> arradv, String type);

        void playprayer();

        void stopprayer();

        void checkForPendingDownloads();

        void refreshPlayerControls();
    }

}