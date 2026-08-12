package com.alenkasmartaudioplayer.utils;

public class Constants { //bhai given = 114000 - 50000(share) = 64000 - 8000(dai didha) = 56000 levana

    //GetAllPlaylistSchedule(pehla call thai login pachi),GetSplPlaylistTitlesLive -error, GetMyPlaylist - Playlist chillout vadu,
    // GetScheduleANDPlaylistList (ma new sch add thai 6,navo array response na last ma),
    // UpdateCurrentPlay - id pass thai 6 playslist ni
    //GetSplPlaylistTitlesLive - GetAllPlaylistSchedule na response ma thi splPlaylistId pass thai song list fetch krva


    public static final String SERVER = "https://api.alenkamedia.com/api/";
    public static final String AUDIO_TAG = "audio";
    public static final String PLAYER_TYPE = "Android";
    public static final String CHECK_USER_RIGHTS = SERVER + "CheckUserRightsLive";//DeviceId
    public static final int CHECK_USER_RIGHTS_TAG = 1;
    public static final String CHECK_USER_LOGIN = SERVER + "CheckUserLoginLive";//DeviceId,TokenNo,UserName
    public static final int CHECK_USER_LOGIN_TAG = 2;
    public static final String UpdateCurrentWebplay = SERVER + "UpdateCurrentPlay";
    public static final int CHECK_USER_CurrentWebplay = 17;
    public static final String UpdateFcm = SERVER + "UpdateFCMId";
    public static final int UpdateFcm_TAG = 49;
    public static final String GetSplPlaylistDateWise = SERVER + "GetAllPlaylistSchedule";// Special playlist
    public static final int GetSplPlaylistDateWise_TAG = 3;
    public static final String GET_SPL_PLAY_LIST_TITLES = SERVER + "GetSplPlaylistTitlesLive";//playlist id
    public static final int GET_SPL_PLAY_LIST_TITLES_TAG = 4;
    public static final String PLAYER_LOGIN_STATUS_STREAM = SERVER + "PlayerLoginStatusJsonArray";// login status
    public static final int PLAYER_LOGIN_STATUS_STREAM_TAG = 5;// login status
    public static final String PLAYED_SONG_STATUS_STREAM = SERVER + "PlayedSongsStatusJsonArray";// played song status
    public static final int PLAYED_SONG_STATUS_STREAM_TAG = 6;// login status
    public static final int PLAYER_HEARTBEAT_STATUS_STREAM_TAG = 7;// login status
    public static final String ADVERTISEMENTS = SERVER + "AdvtSchedule";// prayer time
    public static final String UNSCHEDULED_ADVERTISEMENTS = SERVER + "GetClientUnscheduleAdsList";// prayer time
    public static final int ADVERTISEMENTS_TAG = 8;// login status

    public static final int UNSCHEDULED_ADVERTISEMENTS_TAG = 40;
    public static final String PLAYER_LOGOUT_STATUS_STREAM = SERVER + "PlayerLogoutStatusJsonArray";// logout status
    public static final int PLAYER_LOGOUT_STATUS_STREAM_TAG = 9;// login status
    public static final String PLAYED_ADVERTISEMENT_STATUS_STREAM = SERVER + "PlayedAdvertisementStatusJsonArray";// played advertisement status
    public static final int PLAYED_ADVERTISEMENT_TAG = 8;// login status
    public static final String DOWNLOADINGPROCESS = SERVER + "DownloadingProcess";// played advertisement status
    public static final int DOWNLOADINGPROCESS_TAG = 10;// login status
    public static final String CHECK_TOKEN_PUBLISH = SERVER + "CheckTokenPublish";
    public static final int CHECK_TOKEN_PUBLISH_TAG = 11;
    public static final String UPDATE_TOKEN_PUBLISH = SERVER + "UpdateTokenPublish";
    public static final int UPDATE_TOKEN_PUBLISH_TAG = 12;
    public static final String UPDATE_PLAYLIST_DOWNLOADED_SONGS = SERVER + "PlaylistWiseDownloadedTotalSong";
    public static final int UPDATE_PLAYLIST_DOWNLOADED_SONGS_TAG = 13;
    public static final String PLAYED_PRAYER_STATUS_STREAM = SERVER + "PlayedPrayerStatusJsonArray";// played prayer status
    public static final int PLAYED_PRAYER_STATUS_STREAM_TAG = 39;
    public static final String KEY_PLAYLIST_NAMES_ARRAY = "playlistNamesArray";
    public static final String ALARM_ACTION = "com.alarm.action";
    public static final String ALARM_PLAYLIST_CHANGED = "com.alarm.playlist.changed";
    public static final String CONNECTIVITY_CHANGED = "android.net.conn.CONNECTIVITY_CHANGE";
    public static final String UPDATE_PLAYLIST_SONGS_DETAILS = SERVER + "PlaylistWiseDownloadedSongsDetail";
    public static final int UPDATE_PLAYLIST_SONGS_DETAILS_TAG = 14;
    public static final String UPDATE_CRASH_LOG = SERVER + "TokenCrashLog";
    public static final int UPDATE_CRASH_LOG_TAG = 15;
    public static final String SCHEDULED_SONGS = SERVER + "GetAllPlaylistScheduleSongs";
    public static final int SCHEDULED_SONGS_TAG = 16;
    public static final String GetAssignSchdToken = SERVER + "AssignSchedule";
    public static final int GetAssignSchdToken_TAG = 17;
    public static final String GetGenreTags = SERVER + "GetGenreTags";
    public static final int Get_TAG = 18;
    // Services for videos
    public static final String GetsongsPlaylist = SERVER + "CreatePlaylist";
    public static final int GetSongs_TAG = 19;
    public static final String GetMyPlaylist = SERVER + "GetMyPlaylist";
    public static final int GetMyPlaylist_TAG = 20;
    public static final String GetMyPlaylistandSchedule = SERVER + "GetScheduleANDPlaylistList";
    public static final int GetMyPlaylistSchdule_TAG = 21;
    public static final String SavePlaylistSchedule = SERVER + "SavePlaylistSchedule";
    public static final int SavePlaylistSchedule_TAG = 22;
    public static final String SaveSchedule = SERVER + "SaveSchedule";
    public static final int SaveSchedule_TAG = 23;
    public static final String GET_SMRT_PLAY_LIST_TITLES = SERVER + "GetSplPlaylistTitles";//playlist id
    public static final int GET_SMRT_PLAY_LIST_TITLES_TAG = 24;
    public static final String Send_SMRT_PLAY_LIST = SERVER + "CreateManualPlaylist";//playlist id
    public static final int Send_SMRT_PLAY_LIST_Tag = 25;
    public static final String GetState = SERVER + "GetState";//playlist id
    public static final int GetState_Tag = 26;
    public static final String GetCity = SERVER + "GetCity";//playlist id
    public static final int GetCity_Tag = 27;
    public static final String ClientRegistration = "https://api.advikon.com:4437/api/ClientRegistration";//playlist id
    public static final int ClientRegistration_Tag = 28;
    public static final String UpdateAds = SERVER + "UpdateAd";//playlist id
    public static final int UpdateAds_Tag = 29;
    //AssignSchedule,CheckUserRightsLive,GetAllPlaylistSchedule,GetSplPlaylistTitlesLive,PrayerTiming (null)
    public static final String PRAYER_TIME = SERVER + "PrayerTiming";// prayer time
    public static final int PRAYER_TAG = 30;
    public static final String RenewLicense = SERVER + "RenewPayment";
    public static final int RENEW_TAG = 31;
    public static final String Resendkey = SERVER + "ResendLicenseKey";
    public static final int Resendkey_TAG = 32;
    public static final String GetSmartPlaylist = SERVER + "GetSmartPlaylist";
    public static final int GetSmartPlaylist_TAG = 33;
    public static final String GetGenreTagSearch = SERVER + "GetGenreTagSearch";
    public static final int GetGenreTagSearch_Tag = 34;
    public static final String Send_ViewSchd = SERVER + "ViewScheduleWithWeekName";//playlist id
    public static final int Send_ViewSchd_Tag = 35;
    public static final String UpdateViewSchd = SERVER + "UpdatePlaylistSchedule";//playlist id
    public static final int Update_ViewSchd_Tag = 37;
    public static final String UpdatePrayerSchd = SERVER + "UpdatePrayerTiming";//playlist id
    public static final int Update_PrySchd_Tag = 38;

    public static final String UpdateApkServer = SERVER + "UpdatePrayerTiming";//playlist id
    public static final int Update_ApkServer_Tag = 41;

    public static final String Tasklog = SERVER + "PlayerTaskLog";//playlist id
    public static final int Tasklog_tag = 42;

    public static final String TOKEN_ID = "token_no";
    public static final String ROOT_FOLDER = "AlenkaMedia";
    public static final String ADVERTISEMENT_FOLDER = "Advertisements";
    public static final String UNSCHEDULED_FOLDER = "UnScheduled";
    public static final String ADVERTISEMENT_FOLDER_ORIGINAL = "AdvertisementsOriginal";
    public static final String UNSCHEDULED_FOLDER_ORIGINAL = "UnScheduledOriginal";
    public static final String TAG_START_DOWNLOAD_SERVICE = "TAG_START_DOWNLOAD_SERVICE";
    public static final String TAG_FILE_EXTENSION_MP3 = ".mp3";
    public static final String CRASH_MESSAGE = "crash_message";
    public static final String SONGS_LAST_REMOVED = "SONGS_LAST_REMOVED";
}
