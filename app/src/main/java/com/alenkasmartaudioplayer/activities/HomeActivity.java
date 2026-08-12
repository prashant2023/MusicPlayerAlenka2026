package com.alenkasmartaudioplayer.activities;

import static com.alenkasmartaudioplayer.utils.MediaPlayerUtils.CROSSFADE_DURATION;
import static java.io.File.separator;
import static java.security.AccessController.getContext;

import android.app.ActivityManager;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.StatFs;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CalendarView;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ExpandableListView;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.media3.common.MediaItem;
import androidx.media3.common.MimeTypes;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.datasource.DefaultDataSource;
import androidx.media3.exoplayer.DefaultLoadControl;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.LoadControl;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.exoplayer.trackselection.TrackSelector;
import androidx.media3.exoplayer.upstream.BandwidthMeter;
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter;
import androidx.media3.extractor.DefaultExtractorsFactory;
import androidx.media3.extractor.mp3.Mp3Extractor;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.alenkasmartaudioplayer.R;
import com.alenkasmartaudioplayer.adapters.AdvExpandableAdapter;
import com.alenkasmartaudioplayer.adapters.ArtistExpandableAdapter;
import com.alenkasmartaudioplayer.adapters.ContentmenuExpandablelistAdapter;
import com.alenkasmartaudioplayer.adapters.PlaylistAdapter;
import com.alenkasmartaudioplayer.adapters.PlaylistGridAdapter;
import com.alenkasmartaudioplayer.adapters.PlaylistlistAdapter;
import com.alenkasmartaudioplayer.adapters.RecyclerViewAdapter;
import com.alenkasmartaudioplayer.adapters.ScheduleAdapter;
import com.alenkasmartaudioplayer.adapters.SearchAdapter;
import com.alenkasmartaudioplayer.adapters.SmartplaylistSongAdapter;
import com.alenkasmartaudioplayer.adapters.SongAdapter;
import com.alenkasmartaudioplayer.adapters.UnScheduleAdsAdapter;
import com.alenkasmartaudioplayer.adapters.smartplaylistadapter;
import com.alenkasmartaudioplayer.alarm_manager.ApplicationChecker;
import com.alenkasmartaudioplayer.alarm_manager.PlaylistWatcher;
import com.alenkasmartaudioplayer.api_manager.DownloadService;
import com.alenkasmartaudioplayer.api_manager.OkHttpUtil;
import com.alenkasmartaudioplayer.application.AlenkaMedia;
import com.alenkasmartaudioplayer.database.MySQLiteHelper;
import com.alenkasmartaudioplayer.database.SongsDataSource;
import com.alenkasmartaudioplayer.exomediaplayer.EncryptedFileDataSourceFactory;
import com.alenkasmartaudioplayer.exomediaplayer.FadingMediaPlayer;
import com.alenkasmartaudioplayer.interfaces.DownloadListener;
import com.alenkasmartaudioplayer.interfaces.PlaylistLoaderListener;
import com.alenkasmartaudioplayer.mediamanager.AdvertisementsManager;
import com.alenkasmartaudioplayer.mediamanager.PlayerStatusManager;
import com.alenkasmartaudioplayer.mediamanager.PlaylistManager;
import com.alenkasmartaudioplayer.mediamanager.UnScheduledAdsManager;
import com.alenkasmartaudioplayer.models.Advertisements;
import com.alenkasmartaudioplayer.models.PlayerStatus;
import com.alenkasmartaudioplayer.models.Playlist;
import com.alenkasmartaudioplayer.models.SmartPlaylist;
import com.alenkasmartaudioplayer.models.Songs;
import com.alenkasmartaudioplayer.models.SubSmartPlaylist;
import com.alenkasmartaudioplayer.models.UnScheduledAdvertisements;
import com.alenkasmartaudioplayer.models.ViewSchedulePlaylist;
import com.alenkasmartaudioplayer.models.modeltagselection;
import com.alenkasmartaudioplayer.utils.AlenkaMediaPreferences;
import com.alenkasmartaudioplayer.utils.Constants;
import com.alenkasmartaudioplayer.utils.ExternalStorage;
import com.alenkasmartaudioplayer.utils.FileUtil;
import com.alenkasmartaudioplayer.utils.MediaPlayerUtils;
import com.alenkasmartaudioplayer.utils.SharedPreferenceUtil;
import com.alenkasmartaudioplayer.utils.Utilities;
//import com.alphabetik.Alphabetik;
//import com.baoyz.expandablelistview.SwipeMenuExpandableCreator;
//import com.baoyz.expandablelistview.SwipeMenuExpandableListView;

import com.devbrackets.android.exomedia.core.video.scale.ScaleType;
import com.devbrackets.android.exomedia.listener.OnCompletionListener;
import com.devbrackets.android.exomedia.listener.OnPreparedListener;
import com.devbrackets.android.exomedia.ui.widget.VideoView;
import com.github.rahatarmanahmed.cpv.CircularProgressView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.FirebaseApp;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.koushikdutta.ion.Ion;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.security.MessageDigest;
import java.text.DateFormatSymbols;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;

import butterknife.ButterKnife;
import info.hoang8f.android.segmented.SegmentedGroup;
import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@UnstableApi
public class HomeActivity extends AppCompatActivity implements DownloadListener, OkHttpUtil.OkHttpResponse, PlaylistWatcher.PlaylistStatusListener,
        View.OnClickListener {
    public static final String TAG = "HomeActivity";
    private static final int VIDEO_VIEW_TAG = 1;
    private static final int VIDEO_AD_VIEW_TAG = 2;
    public  String timerStopMusic = "";
    public  String timerStartMusic = "";
    public static long progressvalue = 0;
    public static int pryStrtCounter = 0;
    public String lastreportstatus = "";
    public String FixedAd="";
    public  int tokenassignschd = 0;
    public static ArrayList<Playlist> arrPlaylists = new ArrayList<>();
    public  ArrayList<Playlist> AllPlaylistsDateWise = new ArrayList<>();
    public ArrayList<Advertisements> arrAdvertisementsSong = new ArrayList<>();
    public ArrayList<Advertisements> arrAdvertisementsSongFilter = new ArrayList<>();
    public ArrayList<Advertisements> arrAdvertisementsSongSubset = new ArrayList<>();
    public  ArrayList<Advertisements> arrAdvertisementsMintimeslot = new ArrayList<>();
    public  ArrayList<Advertisements> arrAdvertisementsMintimeslotsubset = new ArrayList<>();

    public  ArrayList<Advertisements> arrAdvertisementsMin = new ArrayList<>();
    public static ArrayList<Advertisements> arrAdvertisementsFixed = new ArrayList<>();
    public  ArrayList<Advertisements> arrAdvertisements = new ArrayList<>();
    public int currentlyPlayingAdAtIndex = -1;
    public String ActiveSchdType="";
    public static HashMap<String, String> SelTags = new HashMap<>();
    static HomeActivity hm;
    private final ArrayList<String> schddayslist = new ArrayList<>();
    private final ArrayList<String> schddaysadvlist = new ArrayList<>();
    public String counteradvtsgs = "";
    public String customcounterprymin = "";
    public Dialog pickerDialogschd;
    public Dialog pickerDialog;
    public Dialog pickerDialogmodifyconfrm;
    public Dialog pickerDialogmodify;
    public Dialog pickerDialogtime;
    public Dialog pickerDialogCal;
    public Dialog pickerDialogassgnschd;
    public ArrayList<Songs> arrSongs = new ArrayList<>();
    public ArrayList<Playlist> arrmyPlaylist = new ArrayList<>();
    public HashMap<String, String> arrgenrekey = new HashMap<>();
    public HashMap<String, String> arrplaylistkey = new HashMap<>();
    public HashMap<String, String> arrschdkey = new HashMap<>();
    public HashMap<String, String> arrschdkeytoken = new HashMap<>();
    public ArrayList<String> arrgenre = new ArrayList<>();
    public ArrayList<SmartPlaylist> arrsmartplaylist = new ArrayList<>();
    public ArrayList<SubSmartPlaylist> arrsubsmartplaylist = new ArrayList<>();
    public ArrayList<ViewSchedulePlaylist> arrViewSchd = new ArrayList<>();
    public HashMap<String, String> arrtags = new HashMap<>();
    public HashMap<String, String> arrtagssrch = new HashMap<>();
    public ArrayList<String> arrspin = new ArrayList<>();
    public ArrayList<String> arrcurrency = new ArrayList<>();
    public ArrayList<String> arradvttype = new ArrayList<>();
    public ArrayList<String> arrlangtype = new ArrayList<>();
    public ArrayList<String> arradvtmode = new ArrayList<>();
    public ArrayList<String> arrspinschd = new ArrayList<>();
    public ArrayList<String> arrspinschdtoken = new ArrayList<>();
    public int currentlyPlayingFixedAdAtIndex = -1;
    public int currentlyPlayingSongAdAtIndex = 0;
    public  int currentlyPlayingMinAdAtIndex = 0;
    public ArrayList<Songs> arrSearch = new ArrayList<>();
    public ArrayList<Songs> arrTotSong = new ArrayList<>();
    public HashMap<String, ArrayList<Songs>> expArtistcollection;
    public HashMap<Advertisements, ArrayList<Advertisements>> expAdvcollection;
    public ArrayList<Songs> arrsmrttitle = new ArrayList<>();
    public ImageView btnVolume, btnrenewback, btncreateedtschdbkbackicon, btnsettingbacksong, btnsonglistbackicon, btnprayericon, btncontentbacksong,
            btnCloseSearch, btnplaylistbkcontentmenu, btnaccountback, btnplaynow, btnaddplaylist, btnlistviewreadyplaylist,
            btncurrentplaylistsongslist, btnadvtback, btnplayersettings, btnlngback, btnweeklyschedulebackicon, btnaasignschedulebackicon,
            btnaccountsettings, btnrecommendplaylistbackicon, btnprayerback_icon, btncreateschdbackicon, btnaddschdicon, btnbktogrid,
            btnsmrtsonglistbackicon, btnartistbkicon, btnrecommplaylistinlistback_icon, btncpbackicon, btnplayersettingsback,
            btnpredefineplaylistbackicon;
    public String gblTypetag = "";
    int pryerswtch = 0;
    int p = 0;
    int ajhanswtch = 0;
    int gblposition = 0;
    int gblpositionmy = 0;
    com.melnykov.fab.FloatingActionButton txtassignsmartplaylist;
    String schdtext = "";
    ImageView ivIncrement, ivDecrement, ivIncrementSongs, ivDecrementSongs;
    RelativeLayout rlCounter, rlCounterSongs;
    TextView tvSize, tvSizeSongs;
    Chip S, M, T, W, Thur, F, Sat;
    Chip SunMod, Monmod, Tuemod, Wedmod, Thurmod, Frimod, Satmod;
    Chip Sad, Mad, Tad, Wad, Thurad, Fad, Satad;
    ArrayList<Playlist> namesListMyPlaylist = new ArrayList<>();
    List<String> contentmenugroupList;
    List<String> contentmenuchildList;
    ArrayList<Songs> artistchildList;
    ArrayList<String> arrmodifydays = new ArrayList<>();
    ArrayList<Advertisements> advchildList;
    ArrayList<String> expArtistList;
    ArrayList<Advertisements> expAdvList;
    ArrayList<UnScheduledAdvertisements> arrUnScheduled;
    Map<String, List<String>> contentmenuCollection;
    ExpandableListView expArtist;
    ExpandableListView advdisp;
    ExpandableListView contentmenuexpListView;
    IntentFilter intentFilter;
    IntentFilter intentConnectivity;

    boolean shouldPlaySoftStopAd = false, isAtPlayOnce = false, isAdXMin = false, isAdsAtPlayPlayed = false;
    CircularProgressView progressschd;
    boolean isCountDownTimerRunning = true;
    SegmentedGroup segmented;
    RelativeLayout songsActivity;
    RelativeLayout smartsongsActivity;
    LinearLayout advschedule;
    RelativeLayout prayeroffschedule;
    RelativeLayout predefineplaylistlistformat;
    RelativeLayout renewlicense;
    RelativeLayout contentmenu;
    RelativeLayout myplaylist;
    FirebaseCrashlytics crash;
    LinearLayout createplaylist, createschd;
    RelativeLayout settings;
    RelativeLayout weeklyschd;
    RelativeLayout recommendplaylist;
    RelativeLayout searchSongArtist;
    RelativeLayout advertisement;
    RelativeLayout playersetting;
    RelativeLayout lngsetting;
    RelativeLayout prayer;
    RelativeLayout predefinetypeaftergridlist;
    TextView txtSongTitle, txtdialogstrtime, txtdialogstrdate, txtsrttimemodify, txtendtimemodify, txtdialogenddate, txtdialogstrtimeadv, txtdialogendtime, txtrenewlicense, txttagssearch;
    TextView txtSongTitleinList, txtSongTitleinplayList, txtPreSongTitleinplayList, txtSongTitleinplayListGrid, txtPreSongArtistinplayList, txtSongTitleinplayListGridtolist;
    TextView txtSongTitleadvt, txtSongTitlesearch, txtSongTitlesetting;
    TextView txtArtistTitleinList, txtArtistTitleinplayList, txtsongstitlesmrtsong, txtartisttitlesmrtsong, txtplaylistnameuniv;
    TextView txtArtistTitleinplayListGrid, txttitleplayersetting, txtartistplayersetting, txtArtistTitleinplayListGridtolist, tvFreeSpace;
    TextView txtArtistTitleadvt, txtArtistTitlesearch, txtSongTitlecm, txtArtistTitlecm, txtArtistTitlesetting, txtSongTitlesearchartist, txtArtistTitlesearchartist;
    TextView NextxtSongTitle, txtcode, txtplayerno, txtplayername, txtregisteremail, tvUserId, txtlastreport;
    TextView NexttxtSongTime;
    GridView playlistGrid;
    ImageButton btnNextsong;
    Button btnsongSearch, btnartistSrch, btnaddtoplaylist, btnpaynow, btnupdatescheduleadvt, btnresetschedule, btndonepry, btnsaveschedule,
            txtassignviewschd, btnSchedule, btnUnSchedule;
    SwitchCompat pryswtch, adhswtch;
    TextView txtSongArtist;
    TextView NexttxtSongArtist;
    SongsDataSource songsDataSource = null;
    LinearLayout layoutProgress;
    LinearLayout player_bar;
    RelativeLayout currentplaylistsonglistview;
    RelativeLayout accountinfo;
    RelativeLayout artistlist;
    ProgressBar pbProcessing;
    TextView txtProgressPercent, txttelephone, txtwebsite, txtDownload, txtpredefineplaylistaftergridlist, txtCurrentPlaylist, txtCurrentDuration, txtTotalDuration, txtListDuration;
    SeekBar seekBar;
    ImageView ivOurWebsite, ivFAQ, ivTerms;
    ImageButton btnPlayPause, btnContentmenuSrch, btnSettingSrch, btnadvtcontentmenu, btnadvtsearch, btnadvtsetting, btncontentmenuartist, btnsearchartist, btnsettingartist, btnmyplaylistcontentmenu, btnmyplaylistsearch, btnmyplaylistsetting, btnrecplaylistcontentmenu, btnplayersettingcontentmenu, btnplayersettingsearch, btnrecplaylistsearch, btnrecplaylistsetting, btnhomesearch, btnhomesetting, btnhomecontent, btnreclistcontentmenu, btnplayersettingsetting, btnreclistsearch, btnreclistsetting, btnrecmyplaylistinlistviewcontentmenu, btnrecmyplaylistinlistviewsearch, btnrecmyplaylistinlistviewsetting, btnSettingcontentmenu, btnSettingsaerch;
    ImageButton btnStop, btnImghelp, btncontentmenu, btnsearch, btnpausefootersong, btnpausefooteradvt, btnpauseartistsearch, btnpausemyplaylist, btnpauseplayersetting, btpausecm, btnpausefootersearch, btnpausefootersetting, btnpausefooterplaylistgridlistpar, btnSetting, btnpausesmrtsong, btnsearchimageicononContentmenu, btnsettingimageicononContentmenu, btnpausefooterrecplaylist, btnpausefooterplaylistgridlist;
    EditText edtextSearch, edtxtplaylistname, edtxtplaylistcreatenameschd, edtsearchtags, edtadvtname, edtxtcvv, edttxtcardno;
    ImageButton btnadvtplayer, btnsettingplayer, btnplayersmrtsong, btncontentsmrtsong, btnsearchsmrtsong, btnsettingsmrtsong, btnplayersettingplayerscr, btncontentplayer, btnlistaftergridlist, btnartistlistplayer, btnmyplaylistplayer, btngridlistplayer, btnlistaftergridplayer, songsplayer, artistplayer;
    // PlayerView simpleExoPlayer;
    Playlist currentPlaylist;
    boolean isFadeInProgress;
    AdapterView.OnItemClickListener playlistClickListener = (adapterView, view, i, l) -> showDialogToPlayAnyPlaylist(i);
    AdapterView.OnItemClickListener songClickListener = (adapterView, view, i, l) -> {

    };

    FadingMediaPlayer fadingMediaPlayer;
    RecyclerView rvUnScheduleads;
    private String selCurrency = "";
    private int getSmrtSngs = 0;
    private int listtype = 0;
    private int prayerstatus = 0;
    private int isplayingAzan = 0;
    private String playAzanDownload = "";
    private String prayerfilepath = "";
    private int Starttag = 0, counterValue = 0, counterSongValue = 0;
    private String monthtosend = "";
    private int ctrsonglist = 0;
    private int ctrartistlist = 0;
    private String yeartosend = "";
    private int gblchild = 0;
    private File gblStorage;
    private DownloadService mDownloadService;
    private final ServiceConnection mConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName className, IBinder service) {
            mDownloadService = ((DownloadService.LocalBinder) service).getService();
            mDownloadService.registerListener(HomeActivity.this);
        }

        public void onServiceDisconnected(ComponentName className) {
            mDownloadService = null;
        }
    };
    private boolean mIsBound;

    private final BroadcastReceiver networkChangeReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean isConnected = haveNetworkConnection();
            try {
                if (ConnectivityManager.CONNECTIVITY_ACTION.equals(intent.getAction())) {
                    if (isConnected) {

                        if (AlenkaMedia.getInstance().lastConnectedState == isConnected) {
                            return;
                        }

                        Utilities.showToast(context, "Network Connected");

                        try {

                            if (!AlenkaMedia.getInstance().isDownloadServiceRunning && !isCountDownTimerRunning) {
                                HomeActivity.this.stopService(new Intent(HomeActivity.this, DownloadService.class));
                                HomeActivity.this.startService(new Intent(HomeActivity.this, DownloadService.class).putExtra(Constants.TAG_START_DOWNLOAD_SERVICE, true));
                                doBindService();
                            }

                        } catch (Exception e) {
                            e.printStackTrace();
                        }

                    } else {

                        if (AlenkaMedia.getInstance().lastConnectedState == isConnected) {
                            return;
                        }

                        Utilities.showToast(HomeActivity.this, "Network Disconnected");

                        HomeActivity.this.stopService(new Intent(HomeActivity.this, DownloadService.class));
                    }

                    AlenkaMedia.getInstance().lastConnectedState = isConnected;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };
    private int cntrchkdialog = 0;
    private int cntrchkdialogcal = 0;
    private ListView lvPlaylist;
    private ListView lvPlaylistgrid;
    private ListView lvSongs;
    private ListView lvschd;
    private ListView lvschdview;
    private ListView lvSongsSmrt;
    private ListView lvSmartPlaylist;
   // private Alphabetik alphabetik, alphabeticSearch, alphabetSmartsongs;
    private ListView lvSearch;
    private PlaylistAdapter playlistAdapter;
    private RecyclerView mRecyclerView;
    private RecyclerView mRecyclerViewTagsSearch;
    private RecyclerView.Adapter mAdapter;
    private ArrayList mModelList;
    private RadioGroup rbcustompry;
    private ArrayList mModelListtag;
    private SongAdapter songAdapter;
    private SmartplaylistSongAdapter smartsongAdapter;
    private AdvExpandableAdapter expadvListAdapter;
    private UnScheduleAdsAdapter unScheduleAdsAdapter;
    private ArtistExpandableAdapter expArtistListAdapter;
    private SearchAdapter searchAdapter;
    private Spinner spinnerfrGenre, spinnerfrPlaylist, spinnerfrschd, spinnerfrviewschd, spinnerfrMonth, spinnerfrYear, spinnerfrcurrency, spinnerfrassignschd;
    private Spinner spinnerfradvtmode, spinnerfradvttype, spinnerfrlang;
    private ChipGroup voiceChipGroup;
    String blmin="";
    private ChipGroup playtypeSelChip;
    private ChipGroup temposChipGroup;
    private ChipGroup stopmusictimeradhan, startmusicafterstop;
    private int currentlyPlayingSongAtIndex = 0;
    private int deletePlayingSongAtIndex = 0;
    private int deletePlayingAdvttAtIndex = 0;
    private VideoView videoView;
    private final BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            try {
                if (intent != null) {

                    boolean shouldPlaylistChange = intent.getBooleanExtra(Constants.ALARM_PLAYLIST_CHANGED, false);

                    if (shouldPlaylistChange) {
                        // Stop the current playlist and start new playlist.
                        switchPlaylist();
                    } else {

                        int playlistStatus = intent.getIntExtra(Constants.ALARM_ACTION, -12);

                        if (playlistStatus == 0 || playlistStatus == 1) {
                            onPlaylistTimeChanged(playlistStatus);
                        }
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    };
    private int value = 0;
    private PlaylistWatcher alarm;
    private boolean doubleBackToExitPressedOnce;
    private String strtimeplaylist = "12:00 Am";
    private String endtimeplaylist = "11:59 Pm";
    private String strtimeplaylistmodify = "12:00 Am";
    private String endtimeplaylistmodify = "11:59 Pm";
    private String strtimeadv = "";
    private String strtimeadvdate = "";
    private String endtimeadvdate = "";
    private int buttchk = 0;
    private String genreidtosend = "";
    private String selplaylist = "";
    private String seladvmode = "";
    private String seladvtype = "";
    private int ctrselschd = 0;
    private String selschd = "";
    private String selschdview = "";
    private String selschdtoken = "";
    private String selDaysSchd = "";
    private String selDaysSchdadv = "";
    private String chipfrprayertime = "";
    private String chipfrmusicstoptime = "";
    private String chipgrpsel = "";
    private String playtypegrpsel = "";
    private String temposgrpsel = "";
    private int countOfTotalSongsToBeDownloaded = 0;
    private int playNextSongIndex = -1;
    OnPreparedListener videoViewPreparedListener = new OnPreparedListener() {
        @Override
        public void onPrepared() {

            //txtFileWriter.setVisibility(View.INVISIBLE);
            if ((Integer) videoView.getTag() == VIDEO_VIEW_TAG) {
                if (playNextSongIndex >= 0) {
                    insertSongStatus(playNextSongIndex);
                    playNextSongIndex = -1;
                } else {
                    if (prayerstatus == 1) {
                        //Toast.makeText(HomeActivity.this, "Sending", Toast.LENGTH_SHORT);
                    } else {
                        insertSongStatus(currentlyPlayingSongAtIndex);
                    }
                }

                setControlStatesForAdvertisement(true);

                if (currentPlaylist.getIsFadingActive() == 1) {
                    if (isFadeInProgress) {
                        videoView.setVolume(0);
                    }
                } else {
                    videoView.setVolume(1);
                }
                videoView.start();
            } else {
                //  insertAdvertisementStatus(currentlyPlayingAdAtIndex);
                setControlStatesForAdvertisement(false);
                videoView.start();
            }
        }
    };

    OnCompletionListener videoViewCompletionListener = new OnCompletionListener() {
        @Override
        public void onCompletion() {
            FixedAd="";
            if (isplayingAzan == 1) {
                prayerstatus = 0;
                SelectionMiniPlayerPlay();
                btnPlayPause.setSelected(true);
                return;
            }

            if ((arrAdvertisementsFixed.size() > 0) || (arrAdvertisementsMin.size() > 0) || (arrAdvertisementsSong.size() > 0)) {

                if ((Integer) videoView.getTag() == VIDEO_AD_VIEW_TAG) {
                    if (gblTypetag.equals("Song")) {
                        PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
                        shouldPlaySoftStopAd = false;
                        gblTypetag = "";

                    }
                    else {
                        if (gblTypetag.equals("Min")) {
                           // PlaylistWatcher.ADVERTISEMENT_TIME_COUNTER=0;
                            gblTypetag="";
                            Thread thread = new Thread(new Runnable() {
                                @Override
                                public void run() {
                                    // Code to run in the background thread (e.g., a time-consuming task)
                                    checkMinadsaccordingtimelimit();
                                    runOnUiThread(new Runnable() {
                                        @Override
                                        public void run() {
                                            if(alarm!=null)
                                            {
                                                if(arrAdvertisementsMintimeslotsubset.size()>0) {
                                                    alarm.setGapMin("Continue");
                                                    String min = arrAdvertisementsMintimeslotsubset.get(0).getTotalMinutes();
                                                    if(!blmin.equals(min)) {
                                                        blmin=min;
                                                        SharedPreferenceUtil.setStringPreference(HomeActivity.this, AlenkaMediaPreferences.total_minute_after_adv_play, min);
                                                    }
                                                    alarm.setMinindex(currentlyPlayingMinAdAtIndex, arrAdvertisementsMintimeslotsubset);
                                                }
                                                else {
                                                   alarm.setGapMin("Gap");
                                                }
                                            }
                                        }
                                    });
                                }
                            });
                            thread.start();

                        }
                    }

                }

                String advertisementTypeSong = SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.is_song_Adv);

                String advertisementTypeMinute = SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.is_Minute_Adv);

              //  String advertisementTypeTime = SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.is_Time_Adv);

              /*  if (gblTypetag.equals("Fixed") && advertisementTypeTime.equals("1")) {

                    if (shouldPlaySoftStopAd) {
                        if (!isAtPlayOnce) {
                            setVisibilityAndPlayAdvertisement(arrAdvertisementsFixed, currentlyPlayingFixedAdAtIndex, "Fixed");
                            shouldPlaySoftStopAd = false;
                           // PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER++;
                        }
                        return;
                    }
                }*/

                if ((!arrAdvertisementsSong.isEmpty())  && (advertisementTypeSong.equals("1"))) {
                   // PlaylistWatcher.PLAY_AD_AFTER_SONGS=Integer.parseInt(arrAdvertisementsSong.get(currentlyPlayingAdAtIndex).getTotalSongs());
                    Toast.makeText(HomeActivity.this, "Ads Counter==>" + PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER, Toast.LENGTH_SHORT).show();
                    Log.e("Data", "PLAY_AD_AFTER_SONGS_COUNTER: " + PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);
                    Log.e("Data", "PLAY_AD_AFTER_SONGS: " + PlaylistWatcher.PLAY_AD_AFTER_SONGS);

                    if (PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER > PlaylistWatcher.PLAY_AD_AFTER_SONGS) {
                        PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
                    }
                    if(!arrAdvertisementsSongSubset.isEmpty()) {
                        long startTimeInMillis;
                        long endTimeInMillis;
                        if (PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER == PlaylistWatcher.PLAY_AD_AFTER_SONGS) {
                            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm aa", Locale.US);
                            String currentTime = sdf.format(new Date());
                            long currentTimeMillis = convertAMPMtoMilliseconds(currentTime);
                            if(currentlyPlayingSongAdAtIndex >= arrAdvertisementsSongSubset.size()-1) {
                                startTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsSongSubset.get(0).getBetweenStartTime());
                                endTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsSongSubset.get(0).getBetweenEndTime());
                            }
                            else {
                                 startTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsSongSubset.get(currentlyPlayingSongAdAtIndex).getBetweenStartTime());
                                 endTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsSongSubset.get(currentlyPlayingSongAdAtIndex).getBetweenEndTime());
                            }
                            if ((currentTimeMillis >= startTimeInMillis) && (currentTimeMillis <= endTimeInMillis)) {
                                setVisibilityAndPlayAdvertisement(arrAdvertisementsSongSubset, currentlyPlayingSongAdAtIndex, "Song");
                                return;
                            }
                        } else {
                            try {
                                Thread newThread = new Thread(() -> {
                                    fetchAdsCatSongAcctoTime();
                                });
                                newThread.start();
                            } catch (Exception e) {
                                e.getCause();
                            }

                        }
                    }
                    else {
                        try {
                            Thread newThread = new Thread(() -> {
                                fetchAdsCatSongAcctoTime();
                            });
                            newThread.start();
                        } catch (Exception e) {
                            e.getCause();
                        }
                    }

                }

                if (advertisementTypeMinute.equals("1")) {
                    if (shouldPlaySoftStopAd) {
                        SimpleDateFormat sdf = new SimpleDateFormat("hh:mm aa", Locale.US);
                        String currentTime = sdf.format(new Date());

                        long currentTimeMillis = convertAMPMtoMilliseconds(currentTime);
                        long startTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsMin.get(currentlyPlayingMinAdAtIndex).getBetweenStartTime());
                        long endTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsMin.get(currentlyPlayingMinAdAtIndex).getBetweenEndTime());

                        if ((currentTimeMillis >= startTimeInMillis) && (currentTimeMillis <= endTimeInMillis)) {
                            setVisibilityAndPlayAdvertisement(arrAdvertisementsMin, currentlyPlayingMinAdAtIndex, "Min");
                            shouldPlaySoftStopAd = false;
                            return;
                        }

                       /* if (currentTimeMillis > endTimeInMillis) {
                            PlaylistWatcher.ADVERTISEMENT_TIME_COUNTER = 0;
                            cancelRepeatingTimer(null);
                            playSong(false);
                            return;
                        }*/
                    }
                }
            }

            if ((arrPlaylists==null) || (arrPlaylists.size() == 0)) {
                return;
            }

            if (playNextSongIndex >= 0) {
                if (currentPlaylist.getIsFadingActive() == 1) {
                    videoView.setVolume(0);
                }
                playNextSong();
            } else {
                if (currentPlaylist.getIsFadingActive() == 1) {
                    videoView.setVolume(0);
                }
                playSong(true);
            }
        }

    };

    public static boolean deleteDir(File dir) {
        if (dir != null && dir.isDirectory()) {
            String[] children = dir.list();
            for (int i = 0; i < children.length; i++) {
                boolean success = deleteDir(new File(dir, children[i]));
                if (!success) {
                    return false;
                }
            }
            return dir.delete();
        } else if (dir != null && dir.isFile()) {
            return dir.delete();
        } else {
            return false;
        }
    }

    public static String floatForm(double d) {
        return new DecimalFormat("#.##").format(d);
    }

    public static String bytesToHuman(long size) {
        long Kb = 1024;
        long Mb = Kb * 1024;
        long Gb = Mb * 1024;
        long Tb = Gb * 1024;
        long Pb = Tb * 1024;
        long Eb = Pb * 1024;

        if (size < Kb) return floatForm(size) + " byte";
        if (size >= Kb && size < Mb) return floatForm((double) size / Kb) + " Kb";
        if (size >= Mb && size < Gb) return floatForm((double) size / Mb) + " Mb";
        if (size >= Gb && size < Tb) return floatForm((double) size / Gb) + " Gb";
        if (size >= Tb && size < Pb) return floatForm((double) size / Tb) + " Tb";
        if (size >= Pb && size < Eb) return floatForm((double) size / Pb) + " Pb";
        if (size >= Eb) return floatForm((double) size / Eb) + " Eb";

        return "???";
    }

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


    private void incrementAdsValue(boolean setZero, boolean isAdPlayed, int index) {
        for (int j = 0; j < arrAdvertisementsSong.size(); j++) {
            if (setZero) {
                PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
                arrAdvertisementsSong.get(currentlyPlayingSongAdAtIndex).setTotalSongCounting(0);
            } else if (isAdPlayed) {
                PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
                arrAdvertisementsSong.get(index).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);
            } else {
                PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER++;
                arrAdvertisementsSong.get(j).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);
                if (arrAdvertisementsSong.size() - 1 != j)
                    arrAdvertisementsSong.get(j + 1).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);

                Log.e("Data", "value : " + arrAdvertisementsSong.size());
                break;
            }
        }
    }

    private void playAdsAfterCount() {
        for (int j = 0; j < arrAdvertisementsSong.size(); j++) {
            // PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER++;
            //     arrAdvertisementsSong.get(j).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);
            if (arrAdvertisementsSong.get(j).getTotalSongCounting() != 0) {
                if (arrAdvertisementsSong.get(j).getTotalSongCounting() % (Integer.parseInt(arrAdvertisementsSong.get(j).getTotalSongs())) == 0) {
                    setVisibilityAndPlayAdvertisement(arrAdvertisementsSong, j, "Song");
                    break;
                }
            }
        }

       /* if (playNextSongIndex >= 0) {
            if (currentPlaylist.getIsFadingActive() == 1) {
                videoView.setVolume(0);
            }
            playNextSong(true);
        } else {
            if (currentPlaylist.getIsFadingActive() == 1) {
                videoView.setVolume(0);
            }
            playSong(true);
        }*/
    }

    private void incrementAdValue(boolean isFromVideoComplete) {
        int count = 0;
        for (int i = 0; i < arrAdvertisementsSong.size(); i++) {
            count = arrAdvertisementsSong.get(i).getTotalSongCounting();
            arrAdvertisementsSong.get(i).setTotalSongCounting(count + 1);
            Log.e("Data", "value : " + arrAdvertisementsSong.size());
        }

        if (isFromVideoComplete) {
            playAdsAfterCount();
        }
    }

    void doBindService() {
        bindService(new Intent(HomeActivity.this, DownloadService.class), mConnection, 0);
        mIsBound = true;
    }

    void doUnbindService() {
        if (mIsBound) {
            if (mDownloadService != null) {
                mDownloadService.unregisterListener(this);
            }
            unbindService(mConnection);
            mIsBound = false;
        }
    }

    private void setToolbarAsPlayer() {
        txtSongTitle = (TextView) findViewById(R.id.title1);
        txtdialogstrtime = (TextView) findViewById(R.id.dialogstrTime);
        txtdialogendtime = (TextView) findViewById(R.id.dialogendTime);
        txtdialogstrdate = (TextView) findViewById(R.id.dialogstrdate);
        txtdialogenddate = (TextView) findViewById(R.id.dialogenddate);
        txtrenewlicense = (TextView) findViewById(R.id.renewlicense);
      //  alphabetik = (Alphabetik) findViewById(R.id.alphSectionIndex);
       // alphabeticSearch = (Alphabetik) findViewById(R.id.alphSectionIndexSearch);
       // alphabetSmartsongs = (Alphabetik) findViewById(R.id.alphSectionIndexSmartsongs);
        txtdialogstrtimeadv = (TextView) findViewById(R.id.dialogtimeadv);
        txttagssearch = (TextView) findViewById(R.id.txttagssearch);
        txtassignsmartplaylist = (com.melnykov.fab.FloatingActionButton) findViewById(R.id.assignplaylisttomyplaylist);
        txtCurrentPlaylist = (TextView) findViewById(R.id.currentplaylist);
        txtassignviewschd = (Button) findViewById(R.id.assignviewschd);
        txtArtistTitleinList = (TextView) findViewById(R.id.artisttiltleinlist);
        txttitleplayersetting = (TextView) findViewById(R.id.titleplayersetting);
        txtartistplayersetting = (TextView) findViewById(R.id.artistplayersetting);
        tvFreeSpace = (TextView) findViewById(R.id.tvFreeSpace);
        txtSongTitleinList = (TextView) findViewById(R.id.songstitleinlist);
        txtSongTitlesearchartist = (TextView) findViewById(R.id.SongTitlesearchartist);
        txtArtistTitlesearchartist = (TextView) findViewById(R.id.ArtistTitlesearchartist);
        txtPreSongTitleinplayList = (TextView) findViewById(R.id.SongTitleinpreplaylist);
        txtPreSongArtistinplayList = (TextView) findViewById(R.id.ArtistTitleinpreplaylist);
        txtSongTitleinplayList = (TextView) findViewById(R.id.titleinplaylist);
        txtArtistTitleinplayList = (TextView) findViewById(R.id.artistinplaylist);
        txtplaylistnameuniv = (TextView) findViewById(R.id.txtplaylistnameuniv);
        txtsongstitlesmrtsong = (TextView) findViewById(R.id.songstitlesmrtsong);
        txtartisttitlesmrtsong = (TextView) findViewById(R.id.artisttiltlesmrtsong);
        txtArtistTitleinplayListGrid = (TextView) findViewById(R.id.ArtistTitleinplayListGrid);
        txtSongTitleinplayListGrid = (TextView) findViewById(R.id.SongTitleinplayListGrid);
        txtSongTitleinplayListGridtolist = (TextView) findViewById(R.id.SongTitleinplayListGridtolist);
        txtArtistTitleinplayListGridtolist = (TextView) findViewById(R.id.ArtistTitleinplayListGridtolist);
        txtSongTitleadvt = (TextView) findViewById(R.id.SongTitleadvt);
        txtArtistTitleadvt = (TextView) findViewById(R.id.ArtistTitleadvt);
        spinnerfrGenre = (Spinner) findViewById(R.id.ddgnreofcreplist);
        spinnerfradvtmode = (Spinner) findViewById(R.id.dropdownplayingmode);
        spinnerfradvttype = (Spinner) findViewById(R.id.dropdownplayingtype);
        spinnerfrlang = (Spinner) findViewById(R.id.ddlang);
        spinnerfrPlaylist = (Spinner) findViewById(R.id.dropdownplaylist);
        spinnerfrYear = (Spinner) findViewById(R.id.dropdownyearrenew);
        spinnerfrcurrency = (Spinner) findViewById(R.id.dropdowncurrencymoderenew);
        spinnerfrMonth = (Spinner) findViewById(R.id.dropdownmonthrenew);
        rlCounter = (RelativeLayout) findViewById(R.id.rlCounter);
        ivIncrement = (ImageView) findViewById(R.id.ivIncrement);
        ivDecrement = (ImageView) findViewById(R.id.ivDecrement);
        tvSize = (TextView) findViewById(R.id.tvSize);
        rlCounterSongs = (RelativeLayout) findViewById(R.id.rlCounterSongs);
        ivIncrementSongs = (ImageView) findViewById(R.id.ivIncrementSongs);
        ivDecrementSongs = (ImageView) findViewById(R.id.ivDecrementSongs);
        tvSizeSongs = (TextView) findViewById(R.id.tvSongSize);
        spinnerfrschd = (Spinner) findViewById(R.id.dropdownplaylistschd);
        spinnerfrviewschd = (Spinner) findViewById(R.id.dropdownweeklyschd);
        txtSongTitlesearch = (TextView) findViewById(R.id.SongTitlesearch);
        txtArtistTitlesearch = (TextView) findViewById(R.id.ArtistTitlesearch);
        txtSongTitlesetting = (TextView) findViewById(R.id.SongTitlesetting);
        txtArtistTitlesetting = (TextView) findViewById(R.id.ArtistTitlesetting);
        txtArtistTitlecm = (TextView) findViewById(R.id.ArtistTitlecm);
        txtSongTitlecm = (TextView) findViewById(R.id.SongTitlecm);
        NexttxtSongTime = (TextView) findViewById(R.id.texttime);
        NextxtSongTitle = (TextView) findViewById(R.id.tvTitle);
        txtcode = (TextView) findViewById(R.id.code);
        txtplayerno = (TextView) findViewById(R.id.playerno);
        txtplayername = (TextView) findViewById(R.id.playername);
        txtregisteremail = (TextView) findViewById(R.id.registermail);
        tvUserId = (TextView) findViewById(R.id.tvUserId);
        // txtpaymentmode = (TextView) findViewById(R.id.mode);
        txtlastreport = (TextView) findViewById(R.id.lastreport);
        txtSongArtist = (TextView) findViewById(R.id.artist1);
        NexttxtSongArtist = (TextView) findViewById(R.id.NextsongArtist);
        txtCurrentDuration = (TextView) findViewById(R.id.current_duration);
        txtTotalDuration = (TextView) findViewById(R.id.total_duration);
        txtDownload = (TextView) findViewById(R.id.download);
        txtListDuration = (TextView) findViewById(R.id.listsongduration);
        seekBar = (SeekBar) findViewById(R.id.seekbar);
        pryswtch = (SwitchCompat) findViewById(R.id.prayerswitch);
        adhswtch = (SwitchCompat) findViewById(R.id.adhanswitch);
        btnNextsong = (ImageButton) findViewById(R.id.next);
        btnPlayPause = (ImageButton) findViewById(R.id.playPause);
        txtpredefineplaylistaftergridlist = (TextView) findViewById(R.id.txtpredefineplaylist);
        txttelephone = (TextView) findViewById(R.id.txttelephone);
        txtwebsite = (TextView) findViewById(R.id.txtwebsite);
        ivOurWebsite = (ImageView) findViewById(R.id.ivOurWebsite);
        ivFAQ = (ImageView) findViewById(R.id.ivFAQ);
        ivTerms = (ImageView) findViewById(R.id.ivTerms);
        btnlistviewreadyplaylist = (ImageView) findViewById(R.id.addicongrid);
        btnImghelp = (ImageButton) findViewById(R.id.helpimg);
        btnContentmenuSrch = (ImageButton) findViewById(R.id.contentmenuiconSrch);
        btnSettingSrch = (ImageButton) findViewById(R.id.settingSrch);
        btncontentmenuartist = (ImageButton) findViewById(R.id.contentmenuartist);
        btnsearchartist = (ImageButton) findViewById(R.id.Searchartist);
        btnsettingartist = (ImageButton) findViewById(R.id.Settingartist);
        btnmyplaylistcontentmenu = (ImageButton) findViewById(R.id.myplaylistcontentmenu);
        btnmyplaylistsearch = (ImageButton) findViewById(R.id.myplaylistsearch);
        btnmyplaylistsetting = (ImageButton) findViewById(R.id.myplaylistsetting);
        btnrecmyplaylistinlistviewcontentmenu = (ImageButton) findViewById(R.id.recmyplaylistinlistviewcontentmenu);
        btnrecmyplaylistinlistviewsearch = (ImageButton) findViewById(R.id.recmyplaylistinlistviewsearch);
        btnrecmyplaylistinlistviewsetting = (ImageButton) findViewById(R.id.recmyplaylistinlistviewsetting);
        btnadvtplayer = (ImageButton) findViewById(R.id.advtplayerscreen);
        btnartistlistplayer = (ImageButton) findViewById(R.id.contentmenuplayerscreen);
        btnmyplaylistplayer = (ImageButton) findViewById(R.id.myplaylistplayer);
        btncontentplayer = (ImageButton) findViewById(R.id.contentmenuplayer);
        btnplayersmrtsong = (ImageButton) findViewById(R.id.playersmrtsong);
        btncontentsmrtsong = (ImageButton) findViewById(R.id.contentmenusmrtsong);
        btnsearchsmrtsong = (ImageButton) findViewById(R.id.searchimagesmrtsong);
        btnsettingsmrtsong = (ImageButton) findViewById(R.id.settingimagesmrtsong);
        btnsettingplayer = (ImageButton) findViewById(R.id.settingplayerscr);
        btnplayersettingplayerscr = (ImageButton) findViewById(R.id.playersettingplayerscr);
        btngridlistplayer = (ImageButton) findViewById(R.id.recplaylistplayerscreen);
        btnlistaftergridlist = (ImageButton) findViewById(R.id.recmyplaylistinlistviewplayer);
        btnlistaftergridplayer = (ImageButton) findViewById(R.id.recmylistplayer);
        songsplayer = (ImageButton) findViewById(R.id.playericon);
        artistplayer = (ImageButton) findViewById(R.id.playerscreeniconSrch);
        btnSettingcontentmenu = (ImageButton) findViewById(R.id.settingscm);
        btnSettingsaerch = (ImageButton) findViewById(R.id.settingssearch);
        btnrecplaylistcontentmenu = (ImageButton) findViewById(R.id.recplaylistcontentmenu);
        btnrecplaylistsearch = (ImageButton) findViewById(R.id.recplaylistsearch);
        btnrecplaylistsetting = (ImageButton) findViewById(R.id.recplaylistsetting);
        btnhomecontent = (ImageButton) findViewById(R.id.homecontentmenu);
        btnhomesearch = (ImageButton) findViewById(R.id.homesearch);
        btnhomesetting = (ImageButton) findViewById(R.id.homesetting);
        btnplayersettingcontentmenu = (ImageButton) findViewById(R.id.playersettingcontentmenu);
        btnplayersettingsearch = (ImageButton) findViewById(R.id.playersettingsearch);
        btnplayersettingsetting = (ImageButton) findViewById(R.id.playersettingsetting);
        btnreclistcontentmenu = (ImageButton) findViewById(R.id.recmylistcontentmenu);
        btnreclistsearch = (ImageButton) findViewById(R.id.recmylistsearch);
        btnreclistsetting = (ImageButton) findViewById(R.id.recmylistsetting);
        btnadvtcontentmenu = (ImageButton) findViewById(R.id.advtcontentmenu);
        btnadvtsearch = (ImageButton) findViewById(R.id.advtsearch);
        btnadvtsetting = (ImageButton) findViewById(R.id.advtsetting);
        btnsongSearch = (Button) findViewById(R.id.srchSongs);
        btnartistSrch = (Button) findViewById(R.id.srchArtist);
        btnpaynow = (Button) findViewById(R.id.btnpaynowrenew);
        btnaddtoplaylist = (Button) findViewById(R.id.btnaddtoplaylist);
        btnsaveschedule = (Button) findViewById(R.id.saveschd);
        btnupdatescheduleadvt = (Button) findViewById(R.id.updateadvtschd);
        btndonepry = (Button) findViewById(R.id.doneprayer);

        btnresetschedule = (Button) findViewById(R.id.resetschd);
        edtextSearch = (EditText) findViewById(R.id.editsearch);
        edtadvtname = (EditText) findViewById(R.id.edtAdvtName);
        edtxtcvv = (EditText) findViewById(R.id.edtCVVrenew);
        edttxtcardno = (EditText) findViewById(R.id.edtCardnumberrenew);
        edtxtplaylistname = (EditText) findViewById(R.id.playlistnameedit);
        btncontentmenu = (ImageButton) findViewById(R.id.contentmenuicon);
        btnsettingimageicononContentmenu = (ImageButton) findViewById(R.id.settingimageicononContentmenu);
        btnsearchimageicononContentmenu = (ImageButton) findViewById(R.id.searchimageicononContentmenu);
        btnsearch = (ImageButton) findViewById(R.id.searchimageicon);
        btnStop = (ImageButton) findViewById(R.id.stop);
        btnpausefootersong = (ImageButton) findViewById(R.id.btpausecommon);
        btnpausefooteradvt = (ImageButton) findViewById(R.id.btpauseadvt);
        btnpausefootersearch = (ImageButton) findViewById(R.id.btpausesearch);
        btnpauseartistsearch = (ImageButton) findViewById(R.id.btpausesearchartist);
        btnpausemyplaylist = (ImageButton) findViewById(R.id.btpausemyplaylist);
        btnpauseplayersetting = (ImageButton) findViewById(R.id.btpauseplayersetting);
        btpausecm = (ImageButton) findViewById(R.id.btpausecm);
        btnpausefootersetting = (ImageButton) findViewById(R.id.btpausesetting);
        btnpausesmrtsong = (ImageButton) findViewById(R.id.btpausesmrtsong);
        btnpausefooterplaylistgridlist = (ImageButton) findViewById(R.id.btpauseplaylistlist);
        btnpausefooterplaylistgridlistpar = (ImageButton) findViewById(R.id.btpausepredefinelistparticular);
        btnpausefooterrecplaylist = (ImageButton) findViewById(R.id.btpauseplaylistgrid);
        btnaccountback = (ImageView) findViewById(R.id.accountback);
        btnweeklyschedulebackicon = (ImageView) findViewById(R.id.weeklyschedulebackicon);
        btnaasignschedulebackicon = (ImageView) findViewById(R.id.assignschedulebackicon);
        btnVolume = (ImageView) findViewById(R.id.volume);
        btnrenewback = (ImageView) findViewById(R.id.bkrenewtoaccount);
        btncreateedtschdbkbackicon = (ImageView) findViewById(R.id.createedtschdbkbackicon);
        btnadvtback = (ImageView) findViewById(R.id.advertisementback_icon);
        btnplaynow = (ImageView) findViewById(R.id.playinlistselection);
        btnaddplaylist = (ImageView) findViewById(R.id.addiconplaylist);
        btnplaylistbkcontentmenu = (ImageView) findViewById(R.id.playlistbackcontentmenuicon);
        btncontentbacksong = (ImageView) findViewById(R.id.contentmenubackicon);
        btnrecommendplaylistbackicon = (ImageView) findViewById(R.id.recommendplaylistbackicon);
        btnsettingbacksong = (ImageView) findViewById(R.id.settingsbackicon);
        btncreateschdbackicon = (ImageView) findViewById(R.id.createschedulebackicon);
        btnaddschdicon = (ImageView) findViewById(R.id.addschdicon);
        btnbktogrid = (ImageView) findViewById(R.id.addicongridlist);
        btnsmrtsonglistbackicon = (ImageView) findViewById(R.id.smrtsonglistbackicon);
        btnartistbkicon = (ImageView) findViewById(R.id.artistbkicon);
        btnrecommplaylistinlistback_icon = (ImageView) findViewById(R.id.recommplaylistinlisback_icon);
        btnprayericon = (ImageView) findViewById(R.id.prayericon);
        btncpbackicon = (ImageView) findViewById(R.id.createsplaylistbackicon);
        btnplayersettingsback = (ImageView) findViewById(R.id.playersettingsback);
        btnprayerback_icon = (ImageView) findViewById(R.id.prayerback_icon);
        btnsonglistbackicon = (ImageView) findViewById(R.id.songlistbackicon);
        btnpredefineplaylistbackicon = (ImageView) findViewById(R.id.predefinelistbackicon);
        btnplayersettings = (ImageView) findViewById(R.id.playersettingicon);
        // btnlngsettings = (ImageView) findViewById(R.id.langsettingicon);
        btnlngback = (ImageView) findViewById(R.id.langsettingsback);
        btnaccountsettings = (ImageView) findViewById(R.id.myaccounticon);
        btnSetting = (ImageButton) findViewById(R.id.settingimageicon);
        btnCloseSearch = (ImageView) findViewById(R.id.closeSearchimg);
        segmented = (SegmentedGroup) findViewById(R.id.segmented2);
        btncurrentplaylistsongslist = (ImageView) findViewById(R.id.currentplaylistsongslist);
        player_bar = (LinearLayout) findViewById(R.id.playerToolbarscreen);
        currentplaylistsonglistview = (RelativeLayout) findViewById(R.id.songs_layout);
        accountinfo = (RelativeLayout) findViewById(R.id.accountinfo);
        artistlist = (RelativeLayout) findViewById(R.id.searchartist);
        btnSchedule = (Button) findViewById(R.id.btnSchedule);
        btnUnSchedule = (Button) findViewById(R.id.btnUnSchedule);
        rvUnScheduleads = (RecyclerView) findViewById(R.id.rvUnScheduleads);

        btnSchedule.setOnClickListener(this);
        btnUnSchedule.setOnClickListener(this);

        btncurrentplaylistsongslist.setOnClickListener(this);
        btnpausefooteradvt.setOnClickListener(this);
        btnpausefootersearch.setOnClickListener(this);
        btnpauseartistsearch.setOnClickListener(this);
        btnpausemyplaylist.setOnClickListener(this);
        btnpauseplayersetting.setOnClickListener(this);
        txtassignviewschd.setOnClickListener(this);
        btnbktogrid.setOnClickListener(this);
        btnpausefootersetting.setOnClickListener(this);
        btnpausefooterplaylistgridlist.setOnClickListener(this);
        btnpausefooterplaylistgridlistpar.setOnClickListener(this);
        btnpausefooterrecplaylist.setOnClickListener(this);
        btnPlayPause.setOnClickListener(this);
        txtregisteremail.setOnClickListener(this);
        btnhomecontent.setOnClickListener(this);
        txttelephone.setOnClickListener(this);
        btndonepry.setOnClickListener(this);
        btnhomesearch.setOnClickListener(this);
        btnhomesetting.setOnClickListener(this);
        btnweeklyschedulebackicon.setOnClickListener(this);
        btnaasignschedulebackicon.setOnClickListener(this);
        txtwebsite.setOnClickListener(this);
        ivOurWebsite.setOnClickListener(this);
        ivFAQ.setOnClickListener(this);
        ivTerms.setOnClickListener(this);
        btnrecommplaylistinlistback_icon.setOnClickListener(this);
        btnVolume.setOnClickListener(this);
        btnadvtplayer.setOnClickListener(this);
        btncontentplayer.setOnClickListener(this);
        btnrenewback.setOnClickListener(this);
        btncreateedtschdbkbackicon.setOnClickListener(this);
        btnupdatescheduleadvt.setOnClickListener(this);
        btnlistaftergridlist.setOnClickListener(this);
        btnsettingplayer.setOnClickListener(this);
        btnplayersettingplayerscr.setOnClickListener(this);
        btnartistlistplayer.setOnClickListener(this);
        btnmyplaylistplayer.setOnClickListener(this);
        btngridlistplayer.setOnClickListener(this);
        btnplayersmrtsong.setOnClickListener(this);
        btncontentsmrtsong.setOnClickListener(this);
        btnsearchsmrtsong.setOnClickListener(this);
        btnsettingsmrtsong.setOnClickListener(this);
        btnlistaftergridplayer.setOnClickListener(this);
        songsplayer.setOnClickListener(this);
        artistplayer.setOnClickListener(this);
        btpausecm.setOnClickListener(this);
        btnlistviewreadyplaylist.setOnClickListener(this);
        btnsaveschedule.setOnClickListener(this);
        btnresetschedule.setOnClickListener(this);
        btnplayersettings.setOnClickListener(this);
        //  btnlngsettings.setOnClickListener(this);
        btnlngback.setOnClickListener(this);
        btnaccountsettings.setOnClickListener(this);
        btnsonglistbackicon.setOnClickListener(this);
        txtrenewlicense.setOnClickListener(this);
        txtassignsmartplaylist.setOnClickListener(this);
        btnpredefineplaylistbackicon.setOnClickListener(this);
        btnadvtback.setOnClickListener(this);
        btnplayersettingcontentmenu.setOnClickListener(this);
        btnplayersettingsearch.setOnClickListener(this);
        btnplayersettingsetting.setOnClickListener(this);
        btnSetting.setOnClickListener(this);
        btnStop.setOnClickListener(this);
        txttagssearch.setOnClickListener(this);
        txtdialogstrtime.setOnClickListener(this);
        txtdialogendtime.setOnClickListener(this);
        txtdialogstrtimeadv.setOnClickListener(this);
        btnCloseSearch.setOnClickListener(this);
        btnplayersettingsback.setOnClickListener(this);
        segmented.setOnClickListener(this);
        btnsongSearch.setOnClickListener(this);
        btnaddplaylist.setOnClickListener(this);
        btnprayericon.setOnClickListener(this);
        btnprayerback_icon.setOnClickListener(this);
        btnContentmenuSrch.setOnClickListener(this);
        btnSettingSrch.setOnClickListener(this);
        txtdialogstrdate.setOnClickListener(this);
        txtdialogenddate.setOnClickListener(this);
        btncontentmenuartist.setOnClickListener(this);
        btnaccountback.setOnClickListener(this);
        btnsearchartist.setOnClickListener(this);
        btnsettingartist.setOnClickListener(this);
        btnartistbkicon.setOnClickListener(this);
        btnpausefootersong.setOnClickListener(this);
        btnmyplaylistcontentmenu.setOnClickListener(this);
        btnrecmyplaylistinlistviewcontentmenu.setOnClickListener(this);
        btnrecmyplaylistinlistviewsearch.setOnClickListener(this);
        btnrecmyplaylistinlistviewsetting.setOnClickListener(this);
        btnmyplaylistsearch.setOnClickListener(this);
        btnmyplaylistsetting.setOnClickListener(this);
        btnrecplaylistcontentmenu.setOnClickListener(this);
        btnrecplaylistsearch.setOnClickListener(this);
        btnrecplaylistsetting.setOnClickListener(this);
        btnSettingcontentmenu.setOnClickListener(this);
        btnSettingsaerch.setOnClickListener(this);
        btnreclistcontentmenu.setOnClickListener(this);
        btnreclistsearch.setOnClickListener(this);
        btnreclistsetting.setOnClickListener(this);
        btnsearchimageicononContentmenu.setOnClickListener(this);
        btnsettingimageicononContentmenu.setOnClickListener(this);
        btncontentbacksong.setOnClickListener(this);
        btncpbackicon.setOnClickListener(this);
        btnsettingbacksong.setOnClickListener(this);
        btnNextsong.setOnClickListener(this);
        btncreateschdbackicon.setOnClickListener(this);
        btnaddschdicon.setOnClickListener(this);
        btnsmrtsonglistbackicon.setOnClickListener(this);
        btnrecommendplaylistbackicon.setOnClickListener(this);
        btnplaylistbkcontentmenu.setOnClickListener(this);
        btnImghelp.setOnClickListener(this);
        btnsearch.setOnClickListener(this);
        btnadvtcontentmenu.setOnClickListener(this);
        btnadvtsetting.setOnClickListener(this);
        btnadvtsearch.setOnClickListener(this);
        btncontentmenu.setOnClickListener(this);
        btnartistSrch.setOnClickListener(this);
        btnpaynow.setOnClickListener(this);
        btnaddtoplaylist.setOnClickListener(this);
        // simpleExoPlayer = findViewById(R.id.simpleExoPlayer);
    }

    @Override
    public void refreshPlayerControls() {

        Handler handler = new Handler(HomeActivity.this.getMainLooper());
        handler.post(() -> {

            if (videoView != null && videoView.isPlaying()) {

                long timeRemaining = videoView.getDuration() - videoView.getCurrentPosition();

                txtTotalDuration.setText(String.format("%s", Utilities.milliSecondsToTimer(videoView.getDuration())));
                txtCurrentDuration.setText(String.format("%s", Utilities.milliSecondsToTimer(videoView.getCurrentPosition())));

                seekBar.setProgress((int) videoView.getCurrentPosition());
                seekBar.setMax((int) videoView.getDuration());

                int remainingTimeInSeconds = (int) (timeRemaining / 1000);

                if (remainingTimeInSeconds < CROSSFADE_DURATION / 1000) {
                    if(currentPlaylist!=null) {
                        if (currentPlaylist.getIsFadingActive() == 1) {
                            boolean isAdvertisementPending = isAdvertisementPendingTobePlayed();
                            if ((((int) videoView.getTag()) == VIDEO_VIEW_TAG) && (!isAdvertisementPending)) {
                                fadeOutVolume();
                            }
                        }
                    }
                }
            }
        });
    }

    private boolean isAdvertisementPendingTobePlayed() {

        boolean isAdvertisementPending = false;

        if (arrAdvertisements.size() > 0) {

            String advertisementTypeSong = SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.is_song_Adv);

            if (advertisementTypeSong.equals("1")) {
                if (PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER == PlaylistWatcher.PLAY_AD_AFTER_SONGS) {
                    isAdvertisementPending = true;
                }
            }
        }
        return isAdvertisementPending;
    }

    private void fadeOutVolume() {

        if (!isFadeInProgress) {

            isFadeInProgress = true;

            int nextSongIndex = 0;

            if (playNextSongIndex >= 0) {
                nextSongIndex = playNextSongIndex;

            } else if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                nextSongIndex = currentlyPlayingSongAtIndex + 1;
            }

            Songs nextSongToFadeIn = arrSongs.get(nextSongIndex);

            fadingMediaPlayer = new FadingMediaPlayer(HomeActivity.this, currentPosition -> {
                videoView.setVolume(1);
                videoView.seekTo(currentPosition);
                isFadeInProgress = false;
                fadingMediaPlayer = null;
            });
            MediaPlayerUtils.fadeOutForVideoPlayer(videoView, null, this);

            fadingMediaPlayer.load(nextSongToFadeIn.getSongPath());
            fadingMediaPlayer.play();
        }
    }

    @Override
    public void onUpdate(final long value) {
        progressvalue = value;
        Handler handler = new Handler(HomeActivity.this.getMainLooper());
        handler.post(() -> {

            if (layoutProgress.getVisibility() == View.GONE) {
                layoutProgress.setVisibility(View.INVISIBLE);
            }

            if (DownloadService.songsToBeDownloaded.size() > 0) {
                String downloadPlayListId = DownloadService.songsToBeDownloaded.get(DownloadService.downloadingFileAtIndex).getSpl_PlaylistId();

                if (p == 1) {
                    for (int i = 0; i < namesListMyPlaylist.size(); i++) {
                        if (downloadPlayListId.equals(namesListMyPlaylist.get(i).getsplPlaylist_Id())) {
                            lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
                            playlistAdapter.notifyDataSetChanged();
                            break;

                        }
                    }
                } else {
                    for (int i = 0; i < AllPlaylistsDateWise.size(); i++) {
                        if (downloadPlayListId.equals(AllPlaylistsDateWise.get(i).getsplPlaylist_Id())) {
                            lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
                            playlistAdapter.notifyDataSetChanged();
                            break;
                        }
                    }
                }
            }
            //   playlistAdapter.notifyDataSetChanged();
            pbProcessing.setProgress((int) value);
            /*When a song is being downloaded its progress is shown here.*/
            // Log.e("Download Status", "" + value);
            txtDownload.setVisibility(View.VISIBLE);
            //txtFileWriter.setText("Copying song " + currentSong + " of " + totalSongs);
        });
    }

    @Override
    public void downloadCompleted(boolean shouldPlay, final Songs song) {

        Handler handler = new Handler(HomeActivity.this.getMainLooper());
        handler.post(() -> {

            if (!DownloadService.songsToBeDownloaded.isEmpty()) {
                if (p == 1) {

                    for (int i = 0; i < namesListMyPlaylist.size(); i++) {
                        if (PlaylistAdapter.cmpplaylistid.equals(namesListMyPlaylist.get(i).getsplPlaylist_Id())) {
                            lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
                            break;
                        }
                    }
                } else {
                    for (int i = 0; i < AllPlaylistsDateWise.size(); i++) {
                        if (PlaylistAdapter.cmpplaylistid.equals(AllPlaylistsDateWise.get(i).getsplPlaylist_Id())) {
                            lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
                            break;
                        }
                    }
                }
            } else {
                int r;
                if (p == 1) {
                    r = namesListMyPlaylist.size();
                } else {
                    r = AllPlaylistsDateWise.size();
                }
                for (int i = 0; i < r; i++) {
                    lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
                }
                //insertTasklog("Download Completed");
            }
            //   if (playlistAdapter != null)
            playlistAdapter.notifyDataSetChanged();

            if (layoutProgress.getVisibility() == View.INVISIBLE) {
                layoutProgress.setVisibility(View.GONE);
            }

            int totalSongs = new PlaylistManager(HomeActivity.this, null).getTotalDownloadedSongs();
            int countSongs = new PlaylistManager(HomeActivity.this, null).getTotalSongs();
            if (totalSongs >= 0) {
                txtDownload.setText(String.format("Songs Downloaded:%d/%d", totalSongs, countSongs));
            }

            if (arrSongs.size() > 0) {
                if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                    NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());
                    txtCurrentPlaylist.setText(arrPlaylists.get(0).getsplPlaylist_Name());

                } else {
                    NextxtSongTitle.setText(arrSongs.get(0).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(0).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(0).getT_Time());
                    txtCurrentPlaylist.setText(arrPlaylists.get(0).getsplPlaylist_Name());

                }
                txtDownload.setVisibility(View.GONE);
            }
        });

        /*A case where current time has no playlist but after one hour or so there is playlist
         * and the songs are being downloaded. After the first song finishes download shouldPlay will be true
         * and also the videoView will not be playing. Prevent video view from playing in this case.*/

        if (shouldPlay) {
            if (!videoView.isPlaying()) {
                getPlaylistsForCurrentTime();
                insertTasklog("Playlist Starting");
                return;
            }
        } else {
            if (songAdapter != null) {
                arrTotSong.add(song);
                songAdapter.notifyDataSetChanged();
            }
        }

        if (arrSongs.size() > 0) {
            String downloadedSongPlaylistId = song.getSpl_PlaylistId();
            if (downloadedSongPlaylistId.equals(PlaylistWatcher.currentPlaylistID)) {
                arrSongs.add(song);
            }
        }
    }

    @Override
    public void advertisementDownloaded(Advertisements advertisements) {

        Handler handler = new Handler(HomeActivity.this.getMainLooper());
        handler.post(() -> {
            // PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
            alarm.setAdvertisements();
           // expAdvertisement();
            if (layoutProgress.getVisibility() == View.VISIBLE) {
                layoutProgress.setVisibility(View.GONE);
            }
            if (DownloadService.songsToBeDownloaded.size() > 0) {
                if (p == 1) {
                    for (int i = 0; i < namesListMyPlaylist.size(); i++) {
                        if (PlaylistAdapter.cmpplaylistid.equals(namesListMyPlaylist.get(i).getsplPlaylist_Id())) {
                            lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
                            break;
                        }
                    }
                } else {
                    for (int i = 0; i < AllPlaylistsDateWise.size(); i++) {
                        if (PlaylistAdapter.cmpplaylistid.equals(AllPlaylistsDateWise.get(i).getsplPlaylist_Id())) {
                            lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
                            break;
                        }
                    }
                }

            } else {
                int r;
                if (p == 1) {
                    r = namesListMyPlaylist.size();
                } else {
                    r = AllPlaylistsDateWise.size();
                }
                for (int i = 0; i < r; i++) {
                    lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
                }
            }
        });

        if (advertisements != null) {
            String advTypeTime = advertisements.getIsTime();
                    //SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.is_Time_Adv);
            String advTypeSong =advertisements.getIsSong();
                    //SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.is_song_Adv);
            String advTypeMin = advertisements.getIsMinute();
                    //SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.is_Minute_Adv);

            if (advTypeMin.equals("1")) {
                arrAdvertisementsMin.add(advertisements);
                PlaylistWatcher.ADVERTISEMENT_TIME_COUNTER = 0;
                String min= arrAdvertisementsMin.get(0).getTotalMinutes();
                SharedPreferenceUtil.setStringPreference(HomeActivity.this, AlenkaMediaPreferences.total_minute_after_adv_play,min);
                if(alarm!=null)
                {
                    alarm.setMinType(arrAdvertisementsMin,"");
                }

            }

            if (advTypeSong.equals("1")) {
                if(arrAdvertisementsSong.isEmpty()) {
                    arrAdvertisementsSong.add(advertisements);
                    PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
                    fetchAdsCatSongAcctoTime();
                }
                else {
                    arrAdvertisementsSong.add(advertisements);

                }

            }

            if (advTypeTime.equals("1")) {
                arrAdvertisementsFixed.add(advertisements);
                filterAds();
            }
            fetchexpAdvertisement();
        }

        unScheduledAds();
    }

    @Override
    public void unScheduledAdvertisementDownloaded(UnScheduledAdvertisements advertisements) {

    }

    @Override
    public void startedCopyingSongs(final int currentSong, final int totalSongs, final boolean isFinished) {
        Handler handler = new Handler(HomeActivity.this.getMainLooper());
        handler.post(() -> {
            if (isFinished) {
                alarm = new PlaylistWatcher();
                alarm.setContext(HomeActivity.this);
                alarm.setPlaylistStatusListener(HomeActivity.this);
                alarm.setWatcher();
                getPlaylistsForCurrentTime();
                getAdvertisements();
            }
        });
    }

    @Override
    public void finishedDownloadingSongs(int totalSongs) {

        if (totalSongs > 0) {
            PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
            playerStatusManager.songsDownloaded = "" + totalSongs;
        } else {
            if (AlenkaMedia.getInstance().isUpdateInProgress) {
                Log.e(TAG, "New songs downloaded now restarting");
                PlaylistManager playlistManager = new PlaylistManager(HomeActivity.this, playlistLoaderListener);
                playlistManager.publishTokenForUpdatedData();
            }
        }
    }

    @Override
    public void showOfflineDownloadingAlert() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Fabric.with(this, new Crashlytics());
        setContentView(R.layout.activity_player);
         ButterKnife.bind(this);
        FirebaseApp.initializeApp(this);
        hm = this;
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        intentFilter = new IntentFilter(Constants.ALARM_ACTION);
        registerReceiver(broadcastReceiver, intentFilter, Context.RECEIVER_NOT_EXPORTED);
        intentConnectivity = new IntentFilter(Constants.CONNECTIVITY_CHANGED);
        registerReceiver(networkChangeReceiver, intentConnectivity, Context.RECEIVER_NOT_EXPORTED);
        registerReceiver(onDownloadComplete, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE));
        setToolbarAsPlayer();
        lvPlaylist = (ListView) findViewById(R.id.listViewPlaylists);
        lvPlaylistgrid = (ListView) findViewById(R.id.listViewPlaylistsgrid);
        playlistGrid = (GridView) findViewById(R.id.gridPlaylist);
        expArtist = (ExpandableListView) findViewById(R.id.explistViewArtist);
        lvSearch = (ListView) findViewById(R.id.listViewSearch);
        lvSongs = (ListView) findViewById(R.id.listViewSongs);
        lvSongsSmrt = (ListView) findViewById(R.id.listViewSmartSongs);
        lvSmartPlaylist = (ListView) findViewById(R.id.subPlaylist);
        lvschd = (ListView) findViewById(R.id.lvViewSchd);
        lvschdview = (ListView) findViewById(R.id.lvViewSchd1);
        videoView = (VideoView) findViewById(R.id.video_view);
        layoutProgress = (LinearLayout) findViewById(R.id.layoutProgress);
        pbProcessing = (ProgressBar) findViewById(R.id.pbProcessing);
        rbcustompry = (RadioGroup) findViewById(R.id.rbcustompry);
        txtProgressPercent = (TextView) findViewById(R.id.txtProgressPercent);
        songsActivity = (RelativeLayout) findViewById(R.id.songs_layout);
        smartsongsActivity = (RelativeLayout) findViewById(R.id.smartsonglist);
        advschedule = (LinearLayout) findViewById(R.id.advscheduleupdate);
        prayeroffschedule = (RelativeLayout) findViewById(R.id.linearvisible);
        predefineplaylistlistformat = (RelativeLayout) findViewById(R.id.predefineplaylistlist);
        renewlicense = (RelativeLayout) findViewById(R.id.renewlicenselay);
        myplaylist = (RelativeLayout) findViewById(R.id.myplaylist);
        createplaylist = (LinearLayout) findViewById(R.id.createplaylist);
        settings = (RelativeLayout) findViewById(R.id.setting);
        weeklyschd = (RelativeLayout) findViewById(R.id.weeklyschedule);
        createschd = (LinearLayout) findViewById(R.id.createschedule);
        predefinetypeaftergridlist = (RelativeLayout) findViewById(R.id.predefineplaylistaftergriglistview);
        recommendplaylist = (RelativeLayout) findViewById(R.id.recommendedplaylist);
        searchSongArtist = (RelativeLayout) findViewById(R.id.searchsongartist);
        advertisement = (RelativeLayout) findViewById(R.id.advertisement);
        playersetting = (RelativeLayout) findViewById(R.id.playersettings);
        prayer = (RelativeLayout) findViewById(R.id.prayer);
        lngsetting = (RelativeLayout) findViewById(R.id.lngSetting);
        contentmenu = (RelativeLayout) findViewById(R.id.contentmenuid);
        setMarqueeTxt();
        setChips();
        getSmartPlayList();
        if (Utilities.isConnected()) {
            p = 1;
            getMyPlaylist();

        } else {
            p = 0;
            getAllPlaylist();
        }
        expandableContentMenu();
        expAdvertisement();

       // SwipeMenuExpandableAdvertisement();
      //  swipeMenuEditPlayList();
        if (Utilities.isConnected()) {
            getNewCreatePlayList();
        }
        fiterschdweek();
       // swipeMenu();
        SetTimerForMusic();
        SetTimeManageForPlayer();

        lvschd.setOnTouchListener((v, event) -> {
            int action = event.getAction();
            switch (action) {
                case MotionEvent.ACTION_DOWN:
                    // Disallow ScrollView to intercept touch events.
                    v.getParent().requestDisallowInterceptTouchEvent(true);
                    break;

                case MotionEvent.ACTION_UP:
                    // Allow ScrollView to intercept touch events.
                    v.getParent().requestDisallowInterceptTouchEvent(false);
                    break;
            }

            // Handle ListView touch events.
            v.onTouchEvent(event);
            return true;
        });

        disableControls();
        videoView.setTag(VIDEO_VIEW_TAG);
        setLockControls();
        fillGenreRequest();



       /* alphabetik.onSectionIndexClickListener((view, position, character) -> {
            String info = " Position = " + position + " Char = " + character;
            Log.i("View: ", view + "," + info);
            lvSongs.smoothScrollToPosition(getPositionFromData(character));
        });

        alphabeticSearch.onSectionIndexClickListener((view, position, character) -> {
            String info = " Position = " + position + " Char = " + character;
            Log.i("View: ", view + "," + info);
            lvSearch.smoothScrollToPosition(getPositionFromData(character));
        });

        alphabetSmartsongs.onSectionIndexClickListener((view, position, character) -> {
            String info = " Position = " + position + " Char = " + character;
            Log.i("View: ", view + "," + info);
            lvSongsSmrt.smoothScrollToPosition(getPositionFromDataSmart(character));
        });*/

        seekBar.setOnTouchListener((v, event) -> true);

        videoView.setOnPreparedListener(videoViewPreparedListener);
        videoView.setOnCompletionListener(videoViewCompletionListener);

        videoView.setOnErrorListener(e -> {
            Utilities.showToast(HomeActivity.this, e.getMessage());
            e.printStackTrace();
            getPlaylistsForCurrentTime();
            return false;
        });

        rbcustompry.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.stdtime) {
                startmusicafterstop.setVisibility(View.VISIBLE);
                rlCounter.setVisibility(View.GONE);
            } else {
                if (checkedId == R.id.customtime) {
                    startmusicafterstop.setVisibility(View.GONE);
                    rlCounter.setVisibility(View.VISIBLE);
                }
            }
        });

       // videoView.getCurrentPosition();
        videoView.setVisibility(View.GONE);
        videoView.setScaleType(ScaleType.NONE);
        videoView.setHandleAudioFocus(false);

        ArrayList<Songs> songs = getSongsToBeDownloaded();

        ArrayList<Advertisements> ads = getAdvertisementsToBeDownloaded();

        if ((songs != null && songs.size() > 0) || (ads != null && ads.size() > 0)) {
            insertTasklog("Downloading in Progress");
            if (!AlenkaMedia.getInstance().isDownloadServiceRunning) {
                startService(new Intent(HomeActivity.this, DownloadService.class).putExtra(Constants.TAG_START_DOWNLOAD_SERVICE, true));
                doBindService();
            }

            alarm = new PlaylistWatcher();
            alarm.setContext(HomeActivity.this);
            alarm.setPlaylistStatusListener(HomeActivity.this);
            alarm.setWatcher();
            getPlaylistsForCurrentTime();
            getAdvertisements();
            if (songs != null) {
                countOfTotalSongsToBeDownloaded = songs.size();
            }
        } else {
            alarm = new PlaylistWatcher();
            alarm.setContext(HomeActivity.this);
            alarm.setPlaylistStatusListener(HomeActivity.this);
            alarm.setWatcher();
            getPlaylistsForCurrentTime();
            getAdvertisements();
        }

        txtassignsmartplaylist.attachToListView(lvSongsSmrt);
        txtassignsmartplaylist.setOnClickListener(view -> {
            if (Utilities.isConnected()) {
                sendSmartPlayListToServer(gblposition);
            }
        });

        ivIncrement.setOnClickListener(view -> {
            if (counterValue >= 0) {
                counterValue++;
                customcounterprymin = String.valueOf(counterValue);
                tvSize.setText(customcounterprymin);
            }
        });

        ivDecrement.setOnClickListener(view -> {
            if (counterValue > 0) {
                counterValue--;
                customcounterprymin = String.valueOf(counterValue);
                tvSize.setText(customcounterprymin);
            }
        });

        ivIncrementSongs.setOnClickListener(view -> {
            if (counterSongValue >= 0) {
                counterSongValue++;
                counteradvtsgs = String.valueOf(counterSongValue);
                tvSizeSongs.setText(counteradvtsgs);
            }
        });

        ivDecrementSongs.setOnClickListener(view -> {
            if (counterSongValue > 0) {
                counterSongValue--;
                counteradvtsgs = String.valueOf(counterSongValue);
                tvSizeSongs.setText(counteradvtsgs);
            }
        });

        playAzanDownload = SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.Is_PlayAzan);
        if (playAzanDownload.equals("1")) {
           // downloadPrayer();
           // adhswtch.setChecked(true);
        }
        /*Log.e("internal", "Total Memory: " + bytesToHuman(totalMemory()));
        Log.e("internal", "Free Memory: " + bytesToHuman(freeMemory()));
        Log.e("internal", "Busy Memory: " + bytesToHuman(busyMemory()));*/
        tvFreeSpace.setText(bytesToHuman(freeMemory()));
    }


    private boolean isReceiverRegistered(BroadcastReceiver receiver, String fieldValue) {
        try {
            Field field = getClass().getField(fieldValue);
            if (field != null) {
                field.setAccessible(true);
                return receiver.equals(field.get(getContext()));
            }
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
        return false;
    }

    public long totalMemory() {
        StatFs statFs = new StatFs(Environment.getDataDirectory().getAbsolutePath());
        long total = ((long) statFs.getBlockCountLong() * statFs.getBlockSizeLong());
        return total;
    }

    public void fetchAdsCatSongAcctoTime()
    {
        arrAdvertisementsSongFilter.clear();
        arrAdvertisementsSongSubset.clear();
        if(!arrAdvertisementsSong.isEmpty())
        {
            arrAdvertisementsSongFilter.addAll(arrAdvertisementsSong);
        }
        if(!arrAdvertisementsSongFilter.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm aa", Locale.US);
            String currentTime = sdf.format(new Date());
            long currentTimeMillis = convertAMPMtoMilliseconds(currentTime);
            for (int i = 0; i < arrAdvertisementsSongFilter.size(); i++) {
                String st=arrAdvertisementsSongFilter.get(i).getBetweenStartTime();
                String ed=arrAdvertisementsSongFilter.get(i).getBetweenEndTime();
                long startTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsSongFilter.get(i).getBetweenStartTime());
                long endTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsSongFilter.get(i).getBetweenEndTime());
                if ((currentTimeMillis >= startTimeInMillis) && (currentTimeMillis <= endTimeInMillis)) {
                    arrAdvertisementsSongSubset.add(arrAdvertisementsSongFilter.get(i));
                    PlaylistWatcher.PLAY_AD_AFTER_SONGS=Integer.parseInt(arrAdvertisementsSongSubset.get(0).getTotalSongs());
                }
            }
            if(arrAdvertisementsSongSubset.isEmpty())
            {
               // Toast.makeText(HomeActivity.this, "No schd Ads for this time", Toast.LENGTH_SHORT).show();
                PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER=0;
            }

        }

    }

    public long freeMemory() {
        StatFs statFs = new StatFs(Environment.getDataDirectory().getAbsolutePath());
        long free = ((long) statFs.getAvailableBlocksLong() * statFs.getBlockSizeLong());
        return free;

    }

    public long busyMemory() {
        StatFs statFs = new StatFs(Environment.getDataDirectory().getAbsolutePath());
        long total = ((long) statFs.getBlockCountLong() * statFs.getBlockSizeLong());
        long free = ((long) statFs.getAvailableBlocksLong() * statFs.getBlockSizeLong());
        long busy = total - free;
        return busy;
    }

    public int getPositionFromData(String character) {
        for (int i = 0; i < arrTotSong.size(); i++) {
            Character first = arrTotSong.get(i).getTitle().charAt(0);
            String s = Character.toString(first);
            if (s.equals(character)) {
                return i + 1;
            }
        }
        return -1;
    }

    public int getPositionFromDataSmart(String character) {
        for (int i = 0; i < arrsmrttitle.size(); i++) {
            Character first = arrsmrttitle.get(i).getTitle().charAt(0);
            String s = Character.toString(first);
            if (s.equals(character)) {
                return i + 1;
            }
        }
        return -1;
    }

    private boolean isServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

   /* public void SwipeMenuExpandable() {
        SwipeMenuExpandableCreator creator = new SwipeMenuExpandableCreator() {
            @Override
            public void createGroup(SwipeMenu swipeMenu) {

            }

            @Override
            public void createChild(SwipeMenu swipeMenu) {
                SwipeMenuItem deleteItem = new SwipeMenuItem(getApplicationContext());
                deleteItem.setBackground(new ColorDrawable(Color.WHITE));
                deleteItem.setWidth(100);
                deleteItem.setIcon(R.drawable.delete);
                swipeMenu.addMenuItem(deleteItem);
            }
        };

        expArtist.setMenuCreator(creator);
        expArtist.setOnMenuItemClickListener((parent, child, swipeMenu, i2) -> {
            if (i2 == 0) {
                deleteSelectedSongExpandable(child);
            }
            return false;
        });
    }*/

    public void setMarqueeTxt() {
        txtSongTitle.setSelected(true);
        txtSongArtist.setSelected(true);
        NexttxtSongArtist.setSelected(true);
        NextxtSongTitle.setSelected(true);
        txtSongTitleinList.setSelected(true);
        txtArtistTitleinList.setSelected(true);
        txtPreSongArtistinplayList.setSelected(true);
        txtPreSongTitleinplayList.setSelected(true);
        txtSongTitleinplayList.setSelected(true);
        txtsongstitlesmrtsong.setSelected(true);
        txtartisttitlesmrtsong.setSelected(true);
        txtArtistTitleinplayList.setSelected(true);
        txtArtistTitlesearchartist.setSelected(true);
        txtSongTitlesearchartist.setSelected(true);
        txtSongTitleinplayListGrid.setSelected(true);
        txtArtistTitleinplayListGrid.setSelected(true);
        txtSongTitleinplayListGridtolist.setSelected(true);
        txtArtistTitleinplayListGridtolist.setSelected(true);
        txtSongTitleadvt.setSelected(true);
        txtArtistTitleadvt.setSelected(true);
        txtSongTitlesearch.setSelected(true);
        txtArtistTitlesearch.setSelected(true);
        txtSongTitlesetting.setSelected(true);
        txtArtistTitlesetting.setSelected(true);
        txttitleplayersetting.setSelected(true);
        txtartistplayersetting.setSelected(true);
        txtSongTitlecm.setSelected(true);
        txtArtistTitlecm.setSelected(true);
    }

    public void setChips() {
        temposChipGroup = findViewById(R.id.temposchoice);
        voiceChipGroup = findViewById(R.id.voicegrp);
        playtypeSelChip = findViewById(R.id.choice_playertype);

        voiceChipGroup.setOnCheckedChangeListener((chipGroup, i) -> {
            chipgrpsel = "";
            Chip chip = voiceChipGroup.findViewById(i);
            if (chip != null) {
                chipgrpsel = chip.getText().toString();
            }
        });

        playtypeSelChip.setOnCheckedChangeListener((chipGroup, i) -> {
            playtypegrpsel = "";
            Chip chip = playtypeSelChip.findViewById(i);
            if (chip != null) {
                playtypegrpsel = chip.getText().toString();
            }
        });

        temposChipGroup.setOnCheckedChangeListener((chipGroup, i) -> {
            temposgrpsel = "";
            Chip chip = temposChipGroup.findViewById(i);
            if (chip != null) {
                temposgrpsel = chip.getText().toString();
            }
        });
    }

    public void SetTimeManageForPlayer() {
        stopmusictimeradhan = findViewById(R.id.choice_chip_groupTurnoffmusic);
        for (int i = 0; i < stopmusictimeradhan.getChildCount(); i++) {
            Chip chip = (Chip) stopmusictimeradhan.getChildAt(i);
            String sel = Character.toString(chip.getText().toString().charAt(0));
            if (sel.equals("A")) {
                sel = "0";
            }
            String setbeftime = SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.TurnoffBef);
            if (sel.equals(setbeftime)) {
                timerStopMusic = sel;
                chip.setSelected(true);
                chip.setChecked(true);
                chip.setBackgroundResource(R.drawable.compoundbutton);
                break;
            }
        }

        stopmusictimeradhan.setOnCheckedChangeListener((chipGroup, i) -> {
            chipfrprayertime = "";
            timerStopMusic = "";
            Chip chip = stopmusictimeradhan.findViewById(i);
            if (chip != null) {
                chipfrprayertime = chip.getText().toString();
                chipfrprayertime.charAt(0);
                timerStopMusic = Character.toString(chipfrprayertime.charAt(0));
            }
        });
    }

    public void SetTimerForMusic() {
        timerStartMusic = "";
        startmusicafterstop = findViewById(R.id.choice_chip_groupTurnoffmusicfor);
        for (int i = 0; i < startmusicafterstop.getChildCount(); i++) {
            Chip chip = (Chip) startmusicafterstop.getChildAt(i);
            String selText = chip.getText().toString();
            String sel = selText.substring(0, selText.lastIndexOf(" "));
            String setAfTime = SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.TurnoffFor);
            if (sel.equals(setAfTime)) {
                timerStartMusic = sel;
                chip.setSelected(true);
                chip.setChecked(true);
                //  chip.setChipBackgroundColorResource(R.drawable.compoundbutton);
                chip.setBackgroundResource(R.drawable.compoundbutton);
                break;
            }
        }

        startmusicafterstop.setOnCheckedChangeListener((chipGroup, i) -> {
            chipfrmusicstoptime = "";
            Chip chip = startmusicafterstop.findViewById(i);
            chipfrmusicstoptime = chip.getText().toString();
        });
    }

   /* public void SwipeMenuExpandableAdvertisement() {
        SwipeMenuExpandableCreator creator = new SwipeMenuExpandableCreator() {
            @Override
            public void createGroup(SwipeMenu swipeMenu) {
                SwipeMenuItem deleteItem = new SwipeMenuItem(getApplicationContext());
                deleteItem.setBackground(new ColorDrawable(Color.WHITE));
                deleteItem.setWidth(100);
                deleteItem.setIcon(R.drawable.delete);
                swipeMenu.addMenuItem(deleteItem);
            }

            @Override
            public void createChild(SwipeMenu swipeMenu) {
                SwipeMenuItem editItem = new SwipeMenuItem(getApplicationContext());
                editItem.setBackground(new ColorDrawable(Color.WHITE));
                editItem.setWidth(100);
                editItem.setIcon(R.drawable.edit);
                swipeMenu.addMenuItem(editItem);
            }
        };

        advdisp.setMenuCreator(creator);
        advdisp.setOnMenuItemClickListener((parent, child, swipeMenu, i2) -> {
            if (i2 == 0) {
                if (child == -1991) {
                    deleteSelectedAdvtExpandable(parent);
                } else {
                    gblchild = child;
                    advertisement.setVisibility(View.INVISIBLE);
                    advschedule.setVisibility(View.VISIBLE);
                    EditSelectedAdvt();
                }
            }
            return false;
        });
    }*/

    public void UpdateAdsChd(int child) {
        try {
            cntrchkdialog = 0;
            cntrchkdialogcal = 0;
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("AdsName", edtadvtname.getText().toString());
            jsonObject.put("dtStartDate", strtimeadvdate);
            jsonObject.put("dtEndDate", endtimeadvdate);
            if (seladvmode.equals("Play After x Minutes")) {
                jsonObject.put("PlayingMode", "1");
            }
            if (seladvmode.equals("Play After x Songs")) {
                jsonObject.put("PlayingMode", "2");
            }
            if (seladvmode.equals("Play at Time")) {
                jsonObject.put("PlayingMode", "3");
            }
            if (counteradvtsgs.equals("")) {
                counteradvtsgs = "0";
            }
            jsonObject.put("MinSong", counteradvtsgs);
            if (strtimeadv.equals("")) {
                strtimeadv = "00:00";
            }
            jsonObject.put("dtStartTime", strtimeadv);

            jsonObject.put("Mon", schddaysadvlist.contains("M"));

            jsonObject.put("Tue", schddaysadvlist.contains("Tu"));

            jsonObject.put("Wed", schddaysadvlist.contains("W"));

            jsonObject.put("Thu", schddaysadvlist.contains("Th"));

            jsonObject.put("Fri", schddaysadvlist.contains("F"));

            jsonObject.put("Sat", schddaysadvlist.contains("S"));

            jsonObject.put("Sun", schddaysadvlist.contains("Su"));

            JSONArray array = new JSONArray();
            array.put(SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            jsonObject.put("selectedToken", array);
            jsonObject.put("PlayingType", seladvtype);
            jsonObject.put("aid", arrAdvertisements.get(child).getAdvtID());
            new OkHttpUtil(HomeActivity.this, Constants.UpdateAds, jsonObject.toString(), HomeActivity.this, false, Constants.UpdateAds_Tag).callRequest();
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void EditSelectedAdvt() {
        FillPlayingMode();
        FillPlayingType();
        getUpdatesChdOfAdv();
    }

    public void FillLang() {
        arrlangtype.clear();
        arrlangtype.add("--Select Language--");
        arrlangtype.add("English");
        runOnUiThread(() -> {
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(HomeActivity.this, android.R.layout.simple_spinner_item, arrlangtype);
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerfrlang.setAdapter(arrayAdapter);
            spinnerfrlang.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                    seladvtype = "";
                    Object item = adapterView.getItemAtPosition(position);
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                    // TODO Auto-generated method stub
                }
            });
        });
    }

    public void FillPlayingType() {
        arradvttype.clear();
        arradvttype.add("--Select AdvtType--");
        arradvttype.add("Hard Stop");
        arradvttype.add("Soft Stop");
        runOnUiThread(() -> {
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(HomeActivity.this, android.R.layout.simple_spinner_item, arradvttype);
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerfradvttype.setAdapter(arrayAdapter);
            spinnerfradvttype.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                    seladvtype = "";
                    Object item = adapterView.getItemAtPosition(position);
                    if ((item != null) && (!item.equals("--Select AdvtType--"))) {
                        seladvtype = item.toString();
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                    // TODO Auto-generated method stub
                }
            });
        });
    }

    public void FillPlayingMode() {
        arradvtmode.clear();
        arradvtmode.add("--Select AdvtMode--");
        arradvtmode.add("Play After x Minutes");
        arradvtmode.add("Play After x Songs");
        arradvtmode.add("Play at Time");
        runOnUiThread(() -> {
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(HomeActivity.this, android.R.layout.simple_spinner_item, arradvtmode);
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerfradvtmode.setAdapter(arrayAdapter);
            spinnerfradvtmode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                    seladvmode = "";
                    Object item = adapterView.getItemAtPosition(position);
                    if ((item != null) && (!item.equals("--Select AdvtMode--"))) {
                        seladvmode = item.toString();
                        if (seladvmode.equals("Play After x Minutes") || seladvmode.equals("Play After x Songs")) {
                            // btncountersgmin.setVisibility(View.VISIBLE);
                            rlCounterSongs.setVisibility(View.VISIBLE);
                            txtdialogstrtimeadv.setVisibility(View.INVISIBLE);
                        }

                        if (seladvmode.equals("Play at Time")) {
                            //  btncountersgmin.setVisibility(View.INVISIBLE);
                            rlCounterSongs.setVisibility(View.INVISIBLE);
                            txtdialogstrtimeadv.setVisibility(View.VISIBLE);
                        }
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                    // TODO Auto-generated method stub
                }
            });
        });
    }

    public void getUpdatesChdOfAdv() {
        schddaysadvlist.clear();
        Sad = findViewById(R.id.adS);
        Mad = findViewById(R.id.adM);
        Tad = findViewById(R.id.adT);
        Wad = findViewById(R.id.adW);
        Thurad = findViewById(R.id.adthur);
        Fad = findViewById(R.id.adF);
        Satad = findViewById(R.id.adsat);
        Sad.setBackgroundResource(R.drawable.compoundbutton);
        Mad.setBackgroundResource(R.drawable.compoundbutton);
        Tad.setBackgroundResource(R.drawable.compoundbutton);
        Wad.setBackgroundResource(R.drawable.compoundbutton);
        Thurad.setBackgroundResource(R.drawable.compoundbutton);
        Fad.setBackgroundResource(R.drawable.compoundbutton);
        Satad.setBackgroundResource(R.drawable.compoundbutton);

        CompoundButton.OnCheckedChangeListener filterChipListener = (buttonView, isChecked) -> {
            if (isChecked) {
                Log.i(TAG, buttonView.getId() + "");
                selDaysSchdadv = buttonView.getText().toString() + "";
                schddaysadvlist.add(selDaysSchdadv);
            } else {
                schddaysadvlist.remove(buttonView.getText());
            }
        };
        Sad.setOnCheckedChangeListener(filterChipListener);
        Mad.setOnCheckedChangeListener(filterChipListener);
        Tad.setOnCheckedChangeListener(filterChipListener);
        Wad.setOnCheckedChangeListener(filterChipListener);
        Thurad.setOnCheckedChangeListener(filterChipListener);
        Fad.setOnCheckedChangeListener(filterChipListener);
        Satad.setOnCheckedChangeListener(filterChipListener);
    }

   /* public void swipeMenuEditPlayList() {
        SwipeMenuCreator creator = menu -> {
            SwipeMenuItem deleteItem = new SwipeMenuItem(getApplicationContext());
            deleteItem.setBackground(new ColorDrawable(Color.WHITE));
            deleteItem.setWidth(100);
            deleteItem.setIcon(R.drawable.edit);
            menu.addMenuItem(deleteItem);
        };

        lvschd.setMenuCreator(creator);
        lvschd.setOnSwipeListener(new SwipeMenuListView.OnSwipeListener() {
            @Override
            public void onSwipeStart(int position) {
            }

            @Override
            public void onSwipeEnd(int position) {
                // swipe end
            }
        });

        lvschd.setOnMenuItemClickListener((position, menu, index) -> {
            if (index == 0) {
                editSelectedPlayList(position);
            }
            return false;
        });
    }*/

    public void editSelectedPlayList(int position) {
        dialogToModifyPlayList(position);
    }

    public void dialogToModifyPlayList(int position) {
        gblposition = position;
        pickerDialogmodify = new Dialog(HomeActivity.this);
        pickerDialogmodify.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pickerDialogmodify.setContentView(R.layout.custom_alert_dialog_modifyplaylist);
        pickerDialogmodify.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        SunMod = (Chip) pickerDialogmodify.findViewById(R.id.Smod);
        Monmod = (Chip) pickerDialogmodify.findViewById(R.id.Mmod);
        Tuemod = (Chip) pickerDialogmodify.findViewById(R.id.Tmod);
        Wedmod = (Chip) pickerDialogmodify.findViewById(R.id.Wmod);
        Thurmod = (Chip) pickerDialogmodify.findViewById(R.id.thurmod);
        Frimod = (Chip) pickerDialogmodify.findViewById(R.id.Fmod);
        Satmod = (Chip) pickerDialogmodify.findViewById(R.id.satmod);
        txtsrttimemodify = (TextView) pickerDialogmodify.findViewById(R.id.dialogstrTimemodify);
        txtendtimemodify = (TextView) pickerDialogmodify.findViewById(R.id.dialogendTimemodify);
        Button btnUpdateModifySchd = (Button) pickerDialogmodify.findViewById(R.id.updatemodify);
        btnUpdateModifySchd.setOnClickListener(this);
        txtsrttimemodify.setText(arrViewSchd.get(position).getStartTime());
        strtimeplaylistmodify = txtsrttimemodify.getText().toString();
        txtendtimemodify.setText(arrViewSchd.get(position).getEndTime());
        endtimeplaylistmodify = txtendtimemodify.getText().toString();
        txtsrttimemodify.setOnClickListener(this);
        txtendtimemodify.setOnClickListener(this);
        arrmodifydays.clear();
        List<String> items = Arrays.asList(arrViewSchd.get(position).getweekid().split("\\s*,\\s*"));
        items.size();

        if (items.contains("Sun")) {
            SunMod.setChecked(true);
            SunMod.setSelected(true);
            arrmodifydays.add("Su");
        }
        if (items.contains("Mon")) {
            Monmod.setChecked(true);
            Monmod.setSelected(true);
            arrmodifydays.add("M");
        }
        if (items.contains("Tue")) {
            Tuemod.setChecked(true);
            Tuemod.setSelected(true);
            arrmodifydays.add("Tu");
        }
        if (items.contains("Wed")) {
            Wedmod.setChecked(true);
            Wedmod.setSelected(true);
            arrmodifydays.add("W");

        }
        if (items.contains("Thu")) {
            Thurmod.setChecked(true);
            Thurmod.setSelected(true);
            arrmodifydays.add("Th");

        }
        if (items.contains("Fri")) {
            Frimod.setChecked(true);
            Frimod.setSelected(true);
            arrmodifydays.add("F");

        }
        if (items.contains("Sat")) {
            Satmod.setChecked(true);
            Satmod.setSelected(true);
            arrmodifydays.add("S");

        }
        SunMod.setBackgroundResource(R.drawable.compoundbutton);
        Monmod.setBackgroundResource(R.drawable.compoundbutton);
        Tuemod.setBackgroundResource(R.drawable.compoundbutton);
        Wedmod.setBackgroundResource(R.drawable.compoundbutton);
        Thurmod.setBackgroundResource(R.drawable.compoundbutton);
        Frimod.setBackgroundResource(R.drawable.compoundbutton);
        Satmod.setBackgroundResource(R.drawable.compoundbutton);

        CompoundButton.OnCheckedChangeListener filterChipListener = (buttonView, isChecked) -> {
            if (isChecked) {
                String h = buttonView.getText().toString();
                arrmodifydays.add(h);

            } else {
                arrmodifydays.remove(buttonView.getText().toString());
            }
        };

        SunMod.setOnCheckedChangeListener(filterChipListener);
        Monmod.setOnCheckedChangeListener(filterChipListener);
        Tuemod.setOnCheckedChangeListener(filterChipListener);
        Wedmod.setOnCheckedChangeListener(filterChipListener);
        Thurmod.setOnCheckedChangeListener(filterChipListener);
        Frimod.setOnCheckedChangeListener(filterChipListener);
        Satmod.setOnCheckedChangeListener(filterChipListener);

        pickerDialogmodify.show();
    }

  /*  public void swipeMenu() {
        SwipeMenuCreator creator = new SwipeMenuCreator() {
            @Override
            public void create(SwipeMenu menu) {
                SwipeMenuItem delete=new SwipeMenuItem(getApplicationContext());
                delete.setBackground(new ColorDrawable(Color.WHITE));
                delete.setWidth(100);
                delete.setIcon(R.drawable.delete);
                menu.addMenuItem(delete);

            }


        };

        lvSongs.setMenuCreator(creator);
        lvSongs.setOnSwipeListener(new SwipeMenuListView.OnSwipeListener() {

            @Override
            public void onSwipeStart(int position) {
                // swipe start
            }

            @Override
            public void onSwipeEnd(int position) {
                // swipe end
            }
        });

        lvSongs.setOnMenuItemClickListener((position, menu, index) -> {
            if (index == 0) {
                deleteSelectedSong(position);
            }
            return false;
        });


        lvSearch.setMenuCreator(creator);
        lvSearch.setOnSwipeListener(new SwipeMenuListView.OnSwipeListener() {

            @Override
            public void onSwipeStart(int position) {
                // swipe start
            }

            @Override
            public void onSwipeEnd(int position) {
                // swipe end
            }
        });

        lvSearch.setOnMenuItemClickListener((position, menu, index) -> {
            if (index == 0) {
                deleteSelectedSongsearch(position);
            }
            return false;
        });

        lvPlaylist.setMenuCreator(creator);
        lvPlaylist.setOnSwipeListener(new SwipeMenuListView.OnSwipeListener() {
            @Override
            public void onSwipeStart(int position) {
                // swipe start
            }

            @Override
            public void onSwipeEnd(int position) {
                // swipe end
            }
        });

        lvPlaylist.setOnMenuItemClickListener((position, menu, index) -> {
            if (index == 0) {// deleteSelectedSong(position);
            }
            return false;
        });
    }*/

    public void getSchName() {
        schdtext = edtxtplaylistcreatenameschd.getText().toString();
        if (!schdtext.equals("")) {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("Name", schdtext);
                jsonObject.put("Id", "0");
                jsonObject.put("dfclientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
                new OkHttpUtil(HomeActivity.this, Constants.SaveSchedule, jsonObject.toString(), HomeActivity.this, false, Constants.SaveSchedule_TAG).callRequest();
            } catch (Exception e) {
                e.getMessage();
            }
        } else {
            Utilities.showToast(HomeActivity.this, "Schedule cannot be empty");
        }
    }

    public void getAdvDisplay() {
        expAdvList = new ArrayList<>();
        ArrayList<Advertisements> advDownload = new AdvertisementsManager(HomeActivity.this).getAdvertisementsThatAreDownloaded();
        if (advDownload != null && advDownload.size() > 0) {
            expAdvList.addAll(advDownload);
        }
    }

    public void getSchChildAdv() {
        expAdvcollection = new LinkedHashMap<>();
        advchildList = new ArrayList<>();
        int r = expAdvList.size();
        for (int i = 0; i < r; i++) {
            advchildList.clear();
            String advNameInList = expAdvList.get(i).getAdvtName();
            ArrayList<Advertisements> advtSch = new AdvertisementsManager(HomeActivity.this).getAdvSchd(advNameInList);

            if (advtSch != null && advtSch.size() > 0) {
                for (int j = 0; j < advtSch.size(); j++) {
                    advchildList.addAll(advtSch);
                    expAdvcollection.put(expAdvList.get(i), advtSch);
                }
            }
        }
    }

    public void getUnscheduledAdsDisplay() {
        arrUnScheduled = new ArrayList<>();
        ArrayList<UnScheduledAdvertisements> advDownload = new UnScheduledAdsManager(HomeActivity.this).getUnScheduledAdsThatAreDownloaded();
        if (advDownload != null && advDownload.size() > 0) {
            arrUnScheduled.addAll(advDownload);
        }
    }

    public void expAdvertisement() {
        getAdvDisplay();
        getSchChildAdv();
        advdisp = (ExpandableListView) findViewById(R.id.listViewadvetisement);
        expadvListAdapter = new AdvExpandableAdapter(this, expAdvList, expAdvcollection);
        advdisp.setAdapter(expadvListAdapter);

        advdisp.setOnGroupClickListener((parent, v, groupPosition, id) -> {
            //  expadvListAdapter.getChildViewAndReUsable(groupPosition, (int) id, false, null, null);
            return false;
        });

        advdisp.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            // TODO Auto-generated method stub
            //  String selected = expadvListAdapter.getChild(groupPosition, childPosition);
            return true;
        });
    }

    public void fetchexpAdvertisement() {
        expAdvList = new ArrayList<>();
        ArrayList<Advertisements> advDownload = new AdvertisementsManager(HomeActivity.this).getAdvertisementsThatAreDownloaded();
        if (advDownload != null && advDownload.size() > 0) {
            expAdvList.addAll(advDownload);
        }
        getSchChildAdv();
        advdisp = (ExpandableListView) findViewById(R.id.listViewadvetisement);
        expadvListAdapter = new AdvExpandableAdapter(this, expAdvList, expAdvcollection);
        advdisp.setAdapter(expadvListAdapter);

        advdisp.setOnGroupClickListener((parent, v, groupPosition, id) -> {
            //  expadvListAdapter.getChildViewAndReUsable(groupPosition, (int) id, false, null, null);
            return false;
        });

        advdisp.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            // TODO Auto-generated method stub
            //  String selected = expadvListAdapter.getChild(groupPosition, childPosition);
            return true;
        });
    }


    public void unScheduledAds() {
        getUnscheduledAdsDisplay();
        rvUnScheduleads = (RecyclerView) findViewById(R.id.rvUnScheduleads);
        rvUnScheduleads.setLayoutManager(new LinearLayoutManager(this));
        unScheduleAdsAdapter = new UnScheduleAdsAdapter(this, arrUnScheduled);
        rvUnScheduleads.setAdapter(unScheduleAdsAdapter);

    }

    public void expandableContentMenu() {
        createGroupList();
        createCollection();
        contentmenuexpListView = (ExpandableListView) findViewById(R.id.listViewContentmenu);
        final ContentmenuExpandablelistAdapter expListAdapter = new ContentmenuExpandablelistAdapter(this, contentmenugroupList, contentmenuCollection);

        contentmenuexpListView.setAdapter(expListAdapter);

        contentmenuexpListView.setOnGroupExpandListener(groupPosition -> {

            final String selected = (String) expListAdapter.getGroup(groupPosition);
            switch (selected) {

                case "Songs":
                    contentmenu.setVisibility(View.INVISIBLE);
                    songsActivity.setVisibility(View.VISIBLE);
                    ctrsonglist = 0;
                    break;

                case "Ads":
                    contentmenu.setVisibility(View.INVISIBLE);
                    advertisement.setVisibility(View.VISIBLE);
                    break;

                case "Artists":
                    contentmenu.setVisibility(View.INVISIBLE);
                    expArtListViewWithoutSearch();
                    artistlist.setVisibility(View.VISIBLE);
                    break;
            }
        });

        contentmenuexpListView.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            // TODO Auto-generated method stub

            final String selected = (String) expListAdapter.getChild(groupPosition, childPosition);

            switch (selected) {
                case "My Playlists":
                    contentmenu.setVisibility(View.INVISIBLE);
                    myplaylist.setVisibility(View.VISIBLE);
                    smartsongsActivity.setVisibility(View.INVISIBLE);
                    break;

                case "Create Playlist":
                    contentmenu.setVisibility(View.INVISIBLE);
                    songsActivity.setVisibility(View.VISIBLE);
                    createplaylist.setVisibility(View.VISIBLE);
                    break;

                case "Recommended Playlists":
                    contentmenu.setVisibility(View.INVISIBLE);
                    recommendplaylist.setVisibility(View.VISIBLE);
                    disPlayerCommendPlayListForGrid();
                    break;

                case "View Schedules":
                    contentmenu.setVisibility(View.INVISIBLE);
                    weeklyschd.setVisibility(View.VISIBLE);
                    break;

                case "Edit/Create Schedules":
                    contentmenu.setVisibility(View.INVISIBLE);
                    createschd.setVisibility(View.VISIBLE);
                    break;

                case "Assign Schedule":
                    break;
            }
            return true;
        });
        setGroupIndicatorToRight();
    }

    public void expArtistView() {
        String queSearch = edtextSearch.getText().toString();
        if (!queSearch.equals("")) {
            createArtistList(queSearch);
            createChildArtistList();
            expArtistListAdapter = new ArtistExpandableAdapter(this, expArtistList, expArtistcollection);
            expArtist.setAdapter(expArtistListAdapter);

            expArtist.setOnGroupClickListener((parent, v, groupPosition, id) -> {
                // TODO GroupClickListener work
                return false;
            });

            expArtist.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
                final String selected = (String) expArtistListAdapter.getChild(groupPosition, childPosition);
                return true;
            });

           // SwipeMenuExpandable();
        } else {
            expArtListViewWithoutSearch();
        }
    }

   public void expArtListViewWithoutSearch() {
        createArtistList();
        createChildArtistList();
        expArtistListAdapter = new ArtistExpandableAdapter(this, expArtistList, expArtistcollection);
        expArtist.setAdapter(expArtistListAdapter);

        expArtist.setOnGroupClickListener((parent, v, groupPosition, id) -> {
            // TODO GroupClickListener work
            return false;
        });

        expArtist.setOnChildClickListener((parent, v, groupPosition, childPosition, id) -> {
            // TODO Auto-generated method stub
            //     final String selected = (String) expArtistListAdapter.getChild(groupPosition, childPosition);
            return true;
        });

        //SwipeMenuExpandable()
       //
       }

        private void createArtistList(String query) {
            expArtistList = new ArrayList<>();
            ArrayList<Songs> artistSearch = new MySQLiteHelper(HomeActivity.this).getartistbysearch(query);
            ArrayList<Songs> artistSearchNoRepeat = new ArrayList<Songs>();
            if (artistSearch.size() > 0) {
                for (Songs event : artistSearch) {

                    boolean isFound = false;
                    for (Songs e : artistSearchNoRepeat) {
                        if (e.getAr_Name().equalsIgnoreCase(event.getAr_Name())) isFound = true;
                    }

                    if (!isFound) {
                        artistSearchNoRepeat.add(event);
                    }
                }
            }

            if (artistSearchNoRepeat != null && artistSearchNoRepeat.size() > 0) {
                for (int i = 0; i < artistSearchNoRepeat.size(); i++) {
                    expArtistList.add(artistSearchNoRepeat.get(i).getAr_Name());
                }
            }
        }

        private void createArtistList() {
            expArtistList = new ArrayList<>();
            ArrayList<Songs> artistSearch = new MySQLiteHelper(HomeActivity.this).getartistbysearch();
            ArrayList<Songs> artistSearchNoRepeat = new ArrayList<>();

            if (artistSearch.size() > 0) {
                for (Songs event : artistSearch) {

                    boolean isFound = false;
                    for (Songs e : artistSearchNoRepeat) {
                        if (e.getAr_Name().equalsIgnoreCase(event.getAr_Name())) isFound = true;
                    }

                    if (!isFound) {
                        artistSearchNoRepeat.add(event);
                    }
                }
            }

            if (artistSearchNoRepeat != null && artistSearchNoRepeat.size() > 0) {
                for (int i = 0; i < artistSearchNoRepeat.size(); i++) {
                    expArtistList.add(artistSearchNoRepeat.get(i).getAr_Name());
                }
            }
        }

        private void createChildArtistList() {
            expArtistcollection = new HashMap<>();
            int r = expArtistList.size();
            for (int i = 0; i < r; i++) {
                artistchildList = new ArrayList<>();
                String artistNameInList = expArtistList.get(i);
                ArrayList<Songs> songArtistSearch = new MySQLiteHelper(HomeActivity.this).getsongsbyartist(artistNameInList);
                if (songArtistSearch != null && songArtistSearch.size() > 0) {
                    artistchildList.addAll(songArtistSearch);
                    expArtistcollection.put(expArtistList.get(i), artistchildList);
                }
            }
        }

        private void createGroupList() {
            contentmenugroupList = new ArrayList<>();
            contentmenugroupList.add("Playlists");
            contentmenugroupList.add("Schedules");
            contentmenugroupList.add("Songs");
            contentmenugroupList.add("Artists");
            contentmenugroupList.add("Ads");
        }

        private void fillGenreRequest() {
            try {

                String url = Constants.SERVER + "getallgenre";

                OkHttpClient client = new OkHttpClient();
                Request request = new Request.Builder().url(url).header("Accept", "application/json").header("Content-Type", "application/json").build();
                client.newCall(request).enqueue(new Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        String mMessage = e.getMessage();
                        Log.w("failure Response", mMessage);
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {

                        String mMessage = response.body().string();
                        Log.e(TAG, mMessage);
                        genreForSongs(mMessage);
                    }
                });
            } catch (Exception e) {
                e.getCause();
            }

        }

        private void fillTagRequestDialog() {
            try {
                String txtEdit = edtsearchtags.getText().toString();
                if (!txtEdit.equals("")) {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("SearchText", edtsearchtags.getText().toString());
                    new OkHttpUtil(HomeActivity.this, Constants.GetGenreTagSearch, jsonObject.toString(), HomeActivity.this, false, Constants.GetGenreTagSearch_Tag).callRequest();
                } else {
                    searchNotFound();
                }
            } catch (Exception e) {
                e.getCause();
            }
        }

        private void fillTagRequest() {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("GenreId", genreidtosend);
                new OkHttpUtil(HomeActivity.this, Constants.GetGenreTags, jsonObject.toString(), HomeActivity.this, false, Constants.Get_TAG).callRequest();
            } catch (Exception e) {
                e.getCause();
            }
        }

        private void genreForSongs(String response) {
            try {
                JSONArray jsonArray = new JSONArray(response);
                arrgenre.add("--Select Genre--");
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String genre = jsonObject.getString("GenreName");
                    String genreId = jsonObject.getString("GenreId");
                    arrgenre.add(genre);
                    arrgenrekey.put(genre, genreId);

                }
                runOnUiThread(() -> {
                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(HomeActivity.this, android.R.layout.simple_spinner_item, arrgenre);
                    arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerfrGenre.setAdapter(arrayAdapter);
                    spinnerfrGenre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                            genreidtosend = "";
                            Object item = adapterView.getItemAtPosition(position);
                            if (item != null && (!item.equals("--Select Genre--"))) {
                                genreidtosend = arrgenrekey.get(item);
                                fillTagRequest();
                                SelTags.clear();
                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                            // TODO Auto-generated method stub
                        }
                    });
                });
            } catch (Exception e) {
                e.getCause();
            }
        }

        private void tagForSongs(String response) {
            try {
                arrtags.clear();
                JSONArray jsonArray = new JSONArray(response);
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String tags = jsonObject.getString("TagName");
                    String tagId = jsonObject.getString("TagId");
                    arrtags.put(tags, tagId);
                }
                getTagData();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void tagSearch(String response) {
            try {
                arrtagssrch.clear();
                if (response == null || response.equalsIgnoreCase("[]")) {
                    searchNotFound();
                    return;
                }
                JSONObject jsonObj = new JSONObject(response);
                JSONArray jsonArray = jsonObj.getJSONArray("lstTag");
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String tags = jsonObject.getString("TagName");
                    String tagid = jsonObject.getString("TagId");
                    arrtagssrch.put(tags, tagid);
                }
                getTagDataSearch();


            } catch (Exception e) {
                e.getCause();
            }
        }

        private void SongsForPlaylist(String response) {
            try {
                JSONObject jsonObject = new JSONObject(response);
                String res = jsonObject.getString("Response");

                if (res.equals("2")) {
                    Utilities.showToast(HomeActivity.this, "No songs found for Criteria selected");
                    SelTags.clear();
                    return;

                }
                if (response != null) {
                    Utilities.showToast(HomeActivity.this, "Playlist Created");
                    clearPlayListForm();
                    SelTags.clear();

                } else {
                    return;
                }
            } catch (Exception e) {
                e.getCause();
            }
        }

        public void openDialogForConfirmation() {
            pickerDialogmodifyconfrm = new Dialog(HomeActivity.this);
            pickerDialogmodifyconfrm.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pickerDialogmodifyconfrm.setContentView(R.layout.custom_alert_dialog_overlap_schd);
            pickerDialogmodifyconfrm.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            TextView mBtnYes = (TextView) pickerDialogmodifyconfrm.findViewById(R.id.btnyesmodify);
            TextView mBtnNo = (TextView) pickerDialogmodifyconfrm.findViewById(R.id.btnnomodify);
            mBtnYes.setOnClickListener(v -> {
                if (Utilities.isConnected()) {
                    resendRequest();
                }
            });
            mBtnNo.setOnClickListener(v -> pickerDialogmodifyconfrm.dismiss());
            pickerDialog.show();
        }

        private void getTagData() {
            try {
                mRecyclerView = (RecyclerView) findViewById(R.id.recyclelistviewgenre);
                mRecyclerView.setVisibility(View.VISIBLE);
                mAdapter = new RecyclerViewAdapter(getListData());
                LinearLayoutManager manager = new LinearLayoutManager(HomeActivity.this);
                LinearLayout.LayoutParams param = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 0.50f);
                mRecyclerView.setLayoutParams(param);
                mRecyclerView.setLayoutManager(manager);
                mRecyclerView.setAdapter(mAdapter);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        private void getTagDataSearch() {
            try {
                mAdapter = new RecyclerViewAdapter(getListData1());
                LinearLayoutManager manager = new LinearLayoutManager(HomeActivity.this);
                mRecyclerViewTagsSearch.setLayoutManager(manager);
                mRecyclerViewTagsSearch.setAdapter(mAdapter);

            } catch (Exception e) {
                e.getCause();
            }
        }

    private void clearPlayListForm() {
        try {
            if (mRecyclerView != null) {
                mRecyclerView.setVisibility(View.GONE);
            }
            edtxtplaylistname.getText().clear();
            spinnerfrGenre.setSelection(0);
        } catch (Exception e) {
            e.getCause();
        }
    }

    private void clearCreateSchdForm() {

        if (S.isSelected() || S.isChecked()) {
            S.setSelected(false);
            S.setChecked(false);
            S.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            S.refreshDrawableState();
        }
        if (M.isSelected() || M.isChecked()) {
            M.setSelected(false);
            M.setChecked(false);
            M.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            M.refreshDrawableState();

        }
        if (T.isSelected() || T.isChecked()) {
            T.setSelected(false);
            T.setChecked(false);
            T.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            T.refreshDrawableState();
        }

        if (W.isSelected() || W.isChecked()) {
            W.setSelected(false);
            W.setChecked(false);
            W.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            W.refreshDrawableState();
        }

        if (Thur.isSelected() || Thur.isChecked()) {
            Thur.setSelected(false);
            Thur.setChecked(false);
            Thur.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Thur.refreshDrawableState();

        }
        if (F.isSelected() || F.isChecked()) {
            F.setSelected(false);
            F.setChecked(false);
            F.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            F.refreshDrawableState();

        }
        if (Sat.isSelected() || Sat.isChecked()) {
            Sat.setSelected(false);
            Sat.setChecked(false);
            Sat.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Sat.refreshDrawableState();

        }
        fiterschdweek();
        spinnerfrPlaylist.setSelection(0);
        spinnerfrschd.setSelection(0);
    }

    private void clearAdvUpdateForm() {
        txtdialogenddate.setText("EndDate");
        txtdialogstrdate.setText("StartDate");
        strtimeadvdate = "";
        endtimeadvdate = "";
        strtimeadv = "";
        txtdialogstrtimeadv.setVisibility(View.INVISIBLE);
        edtadvtname.setText("");
        if (Sad.isSelected() || Sad.isChecked()) {
            Sad.setSelected(false);
            Sad.setChecked(false);
            Sad.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Sad.refreshDrawableState();
        }
        if (Mad.isSelected() || Mad.isChecked()) {
            Mad.setSelected(false);
            Mad.setChecked(false);
            Mad.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Mad.refreshDrawableState();

        }
        if (Tad.isSelected() || Tad.isChecked()) {
            Tad.setSelected(false);
            Tad.setChecked(false);
            Tad.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Tad.refreshDrawableState();

        }
        if (Wad.isSelected() || Wad.isChecked()) {
            Wad.setSelected(false);
            Wad.setChecked(false);
            Wad.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Wad.refreshDrawableState();

        }
        if (Thurad.isSelected() || Thurad.isChecked()) {
            Thurad.setSelected(false);
            Thurad.setChecked(false);
            Thurad.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Thurad.refreshDrawableState();

        }
        if (Fad.isSelected() || Fad.isChecked()) {
            Fad.setSelected(false);
            Fad.setChecked(false);
            Fad.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Fad.refreshDrawableState();

        }
        if (Satad.isSelected() || Satad.isChecked()) {
            Satad.setSelected(false);
            Satad.setChecked(false);
            Satad.setChipBackgroundColor(getColorStateList(R.color.chipunchecked));
            Satad.refreshDrawableState();

        }
        getUpdatesChdOfAdv();
        spinnerfradvttype.setSelection(0);
        spinnerfradvtmode.setSelection(0);
    }

    private void AddSongsToPlayList() {
        try {
            JSONArray jsonArrayTags = new JSONArray();
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("dfclientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            jsonObject.put("TokenId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            jsonObject.put("GenreId", genreidtosend);
            jsonObject.put("PlaylistName", edtxtplaylistname.getText().toString());
            jsonObject.put("MusicType", playtypegrpsel);
            jsonObject.put("VoiceType", chipgrpsel);
            jsonObject.put("Tempo", temposgrpsel);
            SelTags.size();
            Iterator it = SelTags.entrySet().iterator();

            while (it.hasNext()) {
                JSONObject keyval = new JSONObject();
                Map.Entry pairs = (Map.Entry) it.next();
                keyval.put("TagTotalSong", pairs.getKey());
                keyval.put("tagId", pairs.getValue());
                jsonArrayTags.put(keyval);
            }
            jsonObject.put("tagSongs", jsonArrayTags);
            new OkHttpUtil(HomeActivity.this, Constants.GetsongsPlaylist, jsonObject.toString(), HomeActivity.this, false, Constants.GetSongs_TAG).callRequest();
        } catch (Exception e) {
            e.getCause();
            e.getMessage();
        }
    }

    private List<modeltagselection> getListData() {
        mModelList = new ArrayList<>();
        for (Map.Entry<String, String> entry : arrtags.entrySet()) {
            String k = entry.getKey();
            String v = entry.getValue();
            mModelList.add(new modeltagselection(k, v));
        }
        return mModelList;
    }

    private List<modeltagselection> getListData1() {
        mModelListtag = new ArrayList<>();
        for (Map.Entry<String, String> entry : arrtagssrch.entrySet()) {
            String k = entry.getKey();
            String v = entry.getValue();
            mModelListtag.add(new modeltagselection(k, v));
        }
        return mModelListtag;
    }

    private void createCollection() {
        String[] hpModels = {"My Playlists", "Recommended Playlists"/*, "Create Playlist",*/};
        String[] dellModels = {"View Schedules"/*, "Edit/Create Schedules"*/};
        contentmenuCollection = new LinkedHashMap<>();

        for (String laptop : contentmenugroupList) {
            if (laptop.equals("Playlists")) {
                loadChild(hpModels);
                contentmenuCollection.put(laptop, contentmenuchildList);

            }
            if (laptop.equals("Schedules")) {
                loadChild(dellModels);
                contentmenuCollection.put(laptop, contentmenuchildList);
            }
        }
    }

    private void loadChild(String[] laptopModels) {
        contentmenuchildList = new ArrayList<>();
        for (String model : laptopModels)
            contentmenuchildList.add(model);
    }

    private void setGroupIndicatorToRight() {
        /* Get the screen width */
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);
        int width = dm.widthPixels;
        contentmenuexpListView.setIndicatorBounds(width - getDipsFromPixel(35), width - getDipsFromPixel(5));
    }

    // Convert pixel to dip
    public int getDipsFromPixel(float pixels) {
        // Get the screen's density scale
        final float scale = getResources().getDisplayMetrics().density;
        // Convert the dps to pixels, based on density scale
        return (int) (pixels * scale + 0.5f);
    }

    private void sendLastCrashLog() {
        try {
            String json = SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.CRASH_MESSAGE);
            if ((json != null) && (!json.equals(""))) {
                JSONObject jsonObject = new JSONObject(json);
                new OkHttpUtil(HomeActivity.this, Constants.UPDATE_CRASH_LOG, jsonObject.toString(), new OkHttpUtil.OkHttpResponse() {
                    @Override
                    public void onResponse(String response, int tag) {
                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            if (jsonObject.has("Response")) {

                                String status = jsonObject.getString("Response");

                                if (status.equalsIgnoreCase("1")) {
                                    SharedPreferenceUtil.removeStringPreference(HomeActivity.this, Constants.CRASH_MESSAGE);
                                }
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }

                    @Override
                    public void onError(Exception e, int tag) {
                        e.printStackTrace();
                    }
                }, false, Constants.UPDATE_CRASH_LOG_TAG).execute();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendStatusOfWeb() {
        JSONObject json = new JSONObject();
        try {
            json.put("TokenId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            json.put("splPlaylistId", currentPlaylist.getsplPlaylist_Id());
            json.put("titleid", arrSongs.get(currentlyPlayingSongAtIndex).getTitle_Id());
            new OkHttpUtil(getInstance(), Constants.UpdateCurrentWebplay, json.toString(), HomeActivity.this, false, Constants.CHECK_USER_CurrentWebplay).execute();
        } catch (Exception e) {
            e.getMessage();
        }
    }

    private void setLockControls() {

        try {
            int isStopControl = Integer.parseInt(SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.Is_Stop_Control));

            if (isStopControl == 1) {
                lvSongs.setVisibility(View.VISIBLE); //hide songs listing
                lvPlaylist.setVisibility(View.VISIBLE); //show playlist listing on main screen
                btnPlayPause.setVisibility(View.VISIBLE); //hide play/pause button
            } else {
                lvSongs.setVisibility(View.VISIBLE);
                lvPlaylist.setVisibility(View.VISIBLE);
                btnPlayPause.setVisibility(View.VISIBLE);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setBasicInfo() {
        txtcode.setText((SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.licensecode)));
        txtplayerno.setText(SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.TOKEN_ID));
        txtplayername.setText(SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.Username));
        txtregisteremail.setText(SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.Registeremail));
        //txtpaymentmode.setText(SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.Paymentmode));
        txtlastreport.setText(lastreportstatus);
    }

    private ArrayList<Songs> getSongsToBeDownloaded() {

        ArrayList<Playlist> playlists = new PlaylistManager(HomeActivity.this, null).getPlaylistFromLocallyToBedDownload();

        List<Playlist> noRepeat = new ArrayList<>();

        for (Playlist event : playlists) {

            boolean isFound = false;
            // check if the event name exists in noRepeat
            for (Playlist e : noRepeat) {
                if (e.getsplPlaylist_Id().equalsIgnoreCase(event.getsplPlaylist_Id()))
                    isFound = true;
            }

            if (!isFound) {
                noRepeat.add(event);
            }
        }

        ArrayList<Songs> songsToBeDownloaded = null;
        PlaylistManager songsLoader = new PlaylistManager(HomeActivity.this, null);

        if (noRepeat.size() > 0) {

            songsToBeDownloaded = new ArrayList<>();

            for (Playlist playlist : noRepeat) {

                ArrayList<Songs> songs = songsLoader.getSongsThatAreNotDownloaded(playlist.getsplPlaylist_Id());

                if (songs != null && songs.size() > 0) {

                    if (playlist.getIsSeparatinActive() == 0) {
                        sort(songs);
                    }

                    songsToBeDownloaded.addAll(songs);
                }
            }

        }
        if (songsToBeDownloaded == null) {
            ArrayList<Songs> songsntdwnload = songsLoader.getNewSongsThatAreNotDownloaded();
            if ((songsntdwnload != null) && (songsntdwnload.size() > 0)) {
                songsToBeDownloaded.addAll(songsntdwnload);
            }
        }
        songsLoader = null;
        if (songsToBeDownloaded != null) {
            if (songsToBeDownloaded.size() > 0) {
                return songsToBeDownloaded;
            }
        }

        return null;
    }

    private ArrayList<Advertisements> getAdvertisementsToBeDownloaded() {
        return new AdvertisementsManager(this).getAdvertisementsToBeDownloaded();
    }

    private void downloadPrayer() {
        String pathToUsb = "";
        try {
            if (Utilities.isVersionLowerThanLollipop()) {

                File[] paths = getExternalFilesDirs(null);

                Map<String, File> externalLocations = ExternalStorage.getAllStorageLocations();

                if (externalLocations.size() > 1) {

                    File usbDrive = paths[0];

                    pathToUsb = usbDrive.getAbsolutePath();

                } else {
                    pathToUsb = getApplicationInfo().dataDir;
                }

            } else {

                long bytesAvailable;
                long megAvailable;
                File[] path = ContextCompat.getExternalFilesDirs(getApplicationContext(), null);
                if (path.length > 1) {
                    File intDrive = path[0];
                    pathToUsb = intDrive.getAbsolutePath();
                    File usbDrive = path[1];
                    StatFs stat = new StatFs(pathToUsb);
                    bytesAvailable = stat.getBlockSizeLong() * stat.getAvailableBlocksLong();
                    megAvailable = bytesAvailable / (1024 * 1024);
                    if (megAvailable > 1000) {
                        pathToUsb = intDrive.getAbsolutePath();
                        gblStorage = usbDrive;

                    } else {
                        File usbDrive1 = path[1];
                        pathToUsb = usbDrive1.getAbsolutePath();
                        gblStorage = intDrive;
                    }

                } else {
                    File usbDrive2 = path[0];
                    gblStorage = usbDrive2;
                    pathToUsb = getApplicationInfo().dataDir;
                }

            }
            String applicationDirectory = pathToUsb;
            String fileURL = SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.AzanUrl);
            final String filePath = applicationDirectory + separator + "azan" + Constants.TAG_FILE_EXTENSION_MP3;
            final File fileprayer = new File(filePath);
            if (fileprayer.exists()) {
                prayerfilepath = filePath;
                //    Toast.makeText(HomeActivity.this, " ", Toast.LENGTH_SHORT).show();

            } else {
                Ion.with(HomeActivity.this).load(fileURL).progress((downloaded, total) -> {

                    int percentage = (int) (downloaded * 100.0 / total + 0.5);

                    if (percentage == 0) {
                        percentage = 1;
                    }

                    //  Log.e("Song downloaded", percentage + "%");
                }).write(new File(filePath)).setCallback((e, result) -> {

                    if (e != null) {

                        if (fileprayer.exists()) {
                            prayerfilepath = "";
                            fileprayer.delete();
                        }
                        Handler handler = new Handler(Looper.getMainLooper());
                        handler.postDelayed(() -> Toast.makeText(HomeActivity.this, "Downloading failed for ", Toast.LENGTH_SHORT).show(), 1000);
                        return;
                    }

                    if (result != null) {
                        if (result.exists()) {
                            prayerfilepath = filePath;
                            Toast.makeText(HomeActivity.this, "Downloaded prayer", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }


        } catch (Exception e) {
            e.getCause();
            prayerfilepath = "";
            //downloadPrayer();
        }
    }

    private void getAdvertisements() {
        ArrayList<Advertisements> advertisements = new AdvertisementsManager(HomeActivity.this).getAdvertisementsThatAreDownloaded();
        if (advertisements != null && advertisements.size() > 0) {
            for (Advertisements ad : advertisements) {
                /*Add only those advertisements whose end time is greater than current time.*/
                if (ad.getIsTime().equals("1")) {
                    if (ad.getStart_Adv_Time_Millis() >= millicheckerads()) {
                        arrAdvertisementsFixed.add(ad);
                    }
                }
                if (ad.getIsSong().equals("1")) {
                    arrAdvertisementsSong.add(ad);
                    PlaylistWatcher.PLAY_AD_AFTER_SONGS=Integer.parseInt(arrAdvertisementsSong.get(0).getTotalSongs());
                }

                if (ad.getIsMinute().equals("1")) {
                    arrAdvertisementsMin.add(ad);

                }
            }
            if(!arrAdvertisementsMin.isEmpty())
            {
                getAdvertisementAfterPlaying("");

            }
            if(!arrAdvertisementsSong.isEmpty()) {
                fetchAdsCatSongAcctoTime();
            }

            if(!arrAdvertisementsFixed.isEmpty()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
                    Collections.sort(arrAdvertisementsFixed, Comparator.comparing(str -> LocalTime.parse(str.getsTime(), formatter)));
                }
            }
           // fetchexpAdvertisement(advertisements);
        }

    }

    private void filterAds() {
        arrAdvertisementsFixed.clear();
        ArrayList<Advertisements> advertisements = new AdvertisementsManager(HomeActivity.this).getAdvertisementsThatAreDownloaded();
        if (advertisements != null && advertisements.size() > 0) {
            for (Advertisements ad : advertisements) {
                /*Add only those advertisements whose end time is greater than current time.*/
                if (ad.getIsTime().equals("1")) {
                    if (ad.getStart_Adv_Time_Millis() >= millicheckerads()) {
                        arrAdvertisementsFixed.add(ad);
                    }
                }

            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
                Collections.sort(arrAdvertisementsFixed, Comparator.comparing(str -> LocalTime.parse(str.getsTime(), formatter)));
            }

        }
    }

    public void playSong(boolean isFromVideoComplete) {
        //   isAdFinished = false;
        /*If song played was at last index then restart the playlist.*/
       // isAtPlayOnce = false;
      //  isAdXMin = false;
        if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
            currentlyPlayingSongAtIndex++;
        } else {
            currentlyPlayingSongAtIndex = 0;
            getPlaylistsForCurrentTime();
        }

        if (arrAdvertisementsSong.size() > 0) {
                PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER++;
        }

        videoView.setTag(VIDEO_VIEW_TAG);

        Handler mHandler = new Handler(getMainLooper());

        mHandler.post(() -> {
            //RR 30 June Check
            if (arrSongs != null && !arrSongs.isEmpty()) {
                txtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleinList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtPreSongArtistinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtPreSongTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtSongTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtsongstitlesmrtsong.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtartisttitlesmrtsong.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtArtistTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtArtistTitlesearchartist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitlesearchartist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtSongTitleinplayListGrid.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleinplayListGrid.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinplayListGridtolist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleinplayListGridtolist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleadvt.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleadvt.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitlesearch.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlesearch.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitlesetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlesetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txttitleplayersetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtartistplayersetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitlecm.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlecm.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());

                if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                    NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());

                } else {
                    NextxtSongTitle.setText(arrSongs.get(0).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(0).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(0).getT_Time());

                }
                Starttag = 2;
                setVideoPath(arrSongs.get(currentlyPlayingSongAtIndex).getSongPath());
                sendStatusOfWeb();
            }
        });
    }

   /* public void playNextSong(boolean isFromVideoComplete) {
        //   isAdFinished = false;

        if (arrAdvertisementsSong.size() > 0) {
            if (*//*listtype != 2 &&*//* !isAdsAtPlayPlayed) {
     *//* if (!isFromVideoComplete)
                    incrementAdValue(false);*//*
                PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER++;

            } else {
                isAdsAtPlayPlayed = false;
            }
        }

        videoView.setTag(VIDEO_VIEW_TAG);

        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            if (listtype == 1) {
                txtSongTitle.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtSongArtist.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitleinList.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleinList.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtPreSongArtistinplayList.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtPreSongTitleinplayList.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtsongstitlesmrtsong.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
                txtartisttitlesmrtsong.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinplayList.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayList.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtArtistTitlesearchartist.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitlesearchartist.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtSongTitleinplayListGrid.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayListGrid.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitleinplayListGridtolist.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayListGridtolist.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitleadvt.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleadvt.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitlesearch.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitlesearch.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitlesetting.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitlesetting.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txttitleplayersetting.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtartistplayersetting.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitlecm.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlecm.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());

                if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                    NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());

                } else {
                    NextxtSongTitle.setText(arrSongs.get(0).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(0).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(0).getT_Time());
                }

                setVideoPath(arrSearch.get(playNextSongIndex).getSongPath());
                listtype = 0;
            } *//*else if (listtype == 2) {
                playSelectedSongFromAds(playNextSongIndex);
                listtype = 0;
            }*//* else {
                txtSongTitle.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtSongArtist.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitleinList.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleinList.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtPreSongArtistinplayList.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtPreSongTitleinplayList.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtsongstitlesmrtsong.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
                txtartisttitlesmrtsong.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinplayList.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayList.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtArtistTitlesearchartist.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitlesearchartist.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtSongTitleinplayListGrid.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayListGrid.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitleinplayListGridtolist.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayListGridtolist.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitleadvt.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleadvt.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitlesearch.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitlesearch.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitlesetting.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitlesetting.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txttitleplayersetting.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtartistplayersetting.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitlecm.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlecm.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());

                if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                    NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());

                } else {
                    NextxtSongTitle.setText(arrSongs.get(0).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(0).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(0).getT_Time());
                }
                setVideoPath(arrTotSong.get(playNextSongIndex).getSongPath());
            }
            Starttag = 2;
            JSONObject json = new JSONObject();
            try {
                json.put("TokenId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
                json.put("splPlaylistId", arrPlaylists.get(0).getsplPlaylist_Id());
                json.put("titleid", arrSongs.get(playNextSongIndex).getTitle_Id());
                new OkHttpUtil(getInstance(), Constants.UpdateCurrentWebplay, json.toString(), HomeActivity.this, false, Constants.CHECK_USER_CurrentWebplay).execute();
            } catch (Exception e) {
                e.getCause();
            }
        });
    }*/

    public void playNextSong() {
        if (!arrAdvertisementsSong.isEmpty()) {
            // RR 17 June
                PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER++;
            }

        videoView.setTag(VIDEO_VIEW_TAG);

        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            if (listtype == 1) {
                txtSongTitle.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtSongArtist.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitleinList.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleinList.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtPreSongArtistinplayList.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtPreSongTitleinplayList.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtsongstitlesmrtsong.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
                txtartisttitlesmrtsong.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinplayList.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayList.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtArtistTitlesearchartist.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitlesearchartist.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtSongTitleinplayListGrid.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayListGrid.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitleinplayListGridtolist.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayListGridtolist.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitleadvt.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitleadvt.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitlesearch.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitlesearch.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitlesetting.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtArtistTitlesetting.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txttitleplayersetting.setText(arrSearch.get(playNextSongIndex).getTitle());
                txtartistplayersetting.setText(arrSearch.get(playNextSongIndex).getAr_Name());
                txtSongTitlecm.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlecm.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());

                if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                    NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());

                } else {
                    NextxtSongTitle.setText(arrSongs.get(0).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(0).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(0).getT_Time());
                }

                setVideoPath(arrSearch.get(playNextSongIndex).getSongPath());

                listtype = 0;
            } else {
                txtSongTitle.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtSongArtist.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitleinList.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleinList.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtPreSongArtistinplayList.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtPreSongTitleinplayList.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtsongstitlesmrtsong.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
                txtartisttitlesmrtsong.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinplayList.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayList.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtArtistTitlesearchartist.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitlesearchartist.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtSongTitleinplayListGrid.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayListGrid.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitleinplayListGridtolist.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleinplayListGridtolist.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitleadvt.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitleadvt.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitlesearch.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitlesearch.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitlesetting.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtArtistTitlesetting.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txttitleplayersetting.setText(arrTotSong.get(playNextSongIndex).getTitle());
                txtartistplayersetting.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
                txtSongTitlecm.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlecm.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());

                if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                    NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());

                } else {
                    NextxtSongTitle.setText(arrSongs.get(0).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(0).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(0).getT_Time());
                }


                setVideoPath(arrTotSong.get(playNextSongIndex).getSongPath());
            }
            Starttag = 2;
            JSONObject json = new JSONObject();
            try {
                json.put("TokenId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
                json.put("splPlaylistId", arrPlaylists.get(0).getsplPlaylist_Id());
                json.put("titleid", arrSongs.get(playNextSongIndex).getTitle_Id());
                new OkHttpUtil(getInstance(), Constants.UpdateCurrentWebplay, json.toString(), HomeActivity.this, false, Constants.CHECK_USER_CurrentWebplay).execute();
            } catch (Exception e) {
                e.getCause();
            }
        });
    }

    @OptIn(markerClass = UnstableApi.class)
    private void setVideoPath1(String path) {
        // Use Uri.fromFile instead of FileProvider for internal files
        path = "https:\\/\\/api.alenkamedia.com\\/mp3files\\/199344.mp3";
        Uri fileUri = Uri.fromFile(new File(path));
        Log.e("AudioPlay", "Playing audio from URI: " + fileUri);

        // Initialize MediaItem without forcing MIME type
        MediaItem mediaItem = new MediaItem.Builder()
                .setUri(path)
                .setMimeType(MimeTypes.AUDIO_MPEG)
                .build();

        // Use DefaultExtractorsFactory to handle multiple audio formats
        DefaultExtractorsFactory extractorsFactory = new DefaultExtractorsFactory();

        // Initialize MediaSource with extractors
        ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(
                new DefaultDataSource.Factory(this),
                extractorsFactory
        ).createMediaSource(mediaItem);

        // Initialize ExoPlayer
        ExoPlayer player = new ExoPlayer.Builder(this).build();
        player.setMediaSource(mediaSource);
        player.prepare();
        player.play();

        // Add detailed error logging
        player.addListener(new Player.Listener() {
            @Override
            public void onPlayerError(PlaybackException error) {
                Log.e("ExoPlayerError", "Playback error occurred:", error);
            }
        });
    }

    @OptIn(markerClass = UnstableApi.class)
    private void setVideoPath2(String path) {
        try {
            String username = "bob@google.org";
            String password = "Password1";
            String secretID = "BlahBlahBlah";
            String SALT2 = "deliciously salty";

            byte[] key = (SALT2 + username + password).getBytes("UTF-8");
            MessageDigest sha = MessageDigest.getInstance("SHA-1");
            key = sha.digest(key);
            key = Arrays.copyOf(key, 16); // use only first 128 bit

            SecretKeySpec secretKeySpec = new SecretKeySpec(key, "AES");
            Cipher decipher = Cipher.getInstance("AES");
            decipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

          /*  DefaultBandwidthMeter bandwidthMeter = new DefaultBandwidthMeter();
            TrackSelection.Factory videoTrackSelectionFactory = new AdaptiveTrackSelection.Factory(bandwidthMeter);
            TrackSelector trackSelector = new DefaultTrackSelector(videoTrackSelectionFactory);
            LoadControl loadControl = new DefaultLoadControl();
            SimpleExoPlayer player = ExoPlayerFactory.newSimpleInstance(this, trackSelector, loadControl);
*/
            // path = "https:\\/\\/api.alenkamedia.com\\/mp3files\\/199344.mp3";

            // Initialize the Bandwidth Meter using the new Builder approach
            BandwidthMeter bandwidthMeter = new DefaultBandwidthMeter.Builder(this).build();

// Use DefaultTrackSelector directly without passing the BandwidthMeter
            TrackSelector trackSelector = new DefaultTrackSelector(this);

// Load control (optional, default settings will be used if not specified)
            LoadControl loadControl = new DefaultLoadControl();

// Create the ExoPlayer instance using the new ExoPlayer.Builder
            //  ExoPlayer player = new ExoPlayer.Builder(this)
            //.setTrackSelector(trackSelector)
            //.setBandwidthMeter(bandwidthMeter)
            // .setLoadControl(loadControl)
            //   .build();

            // simpleExoPlayer.setPlayer(player);
           /* DataSource.Factory dataSourceFactory = new EncryptedFileDataSourceFactory(decipher, secretKeySpec, null,
                    bandwidthMeter);
            ExtractorsFactory extractorsFactory = new DefaultExtractorsFactory();*/
            try {
                Log.e("Path", "Song path: " + path);
                // Uri mediaUri = Uri.fromFile(new File(path));//Uri.parse(path);
                Uri fileUri = Uri.parse("file://" + path);
                Log.e("Path", "Song path uri: " + fileUri);
                MediaItem mediaItem = new MediaItem.Builder()
                        .setUri(fileUri)
                        .setMimeType(MimeTypes.AUDIO_MPEG)   // Adjust the MIME type if necessary
                        .build();

                //  Uri uri = Uri.fromFile(new File(path));
                //  MediaSource videoSource = new ExtractorMediaSource(uri, dataSourceFactory, extractorsFactory, null, null);
                //  videoView.setVideoURI(uri, videoSource);
               /* DefaultExtractorsFactory dataSourceFactory = new DefaultExtractorsFactory()
                        .setMp3ExtractorFlags(0);*/

// Create a MediaSource using ProgressiveMediaSource for regular files
               /* ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(new DefaultDataSource.Factory(this),
                        dataSourceFactory)
                        .createMediaSource(mediaItem);*/
                /*ExoPlayer exoPlayer = new ExoPlayer.Builder(this).build();
                DefaultDataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this);
                ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(dataSourceFactory)
                        .createMediaSource(MediaItem.fromUri(fileUri));
                exoPlayer.setMediaSource(mediaSource);
                exoPlayer.prepare();
                exoPlayer.play();*/
                DefaultExtractorsFactory extractorsFactory = new DefaultExtractorsFactory()
                        .setMp3ExtractorFlags(Mp3Extractor.FLAG_ENABLE_INDEX_SEEKING);

                ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(
                        new DefaultDataSource.Factory(this),
                        extractorsFactory
                ).createMediaSource(MediaItem.fromUri(Uri.parse(path)));

                // Uri fileUri1= Uri.fromFile(new File(path));
                ExoPlayer player = new ExoPlayer.Builder(this)
                        .setTrackSelector(trackSelector)
                        .setBandwidthMeter(bandwidthMeter)
                        .setLoadControl(loadControl)
                        .build();
                player.setMediaSource(mediaSource);
                // player.prepare();
                //   player.play();
                videoView.setMedia(Uri.parse(path));
                // videoView.setMedia(fileUri1);
                //  simpleExoPlayer.setPlayer(player);
                videoView.start();

                player.addListener(new Player.Listener() {
                    @Override
                    public void onPlayerError(PlaybackException error) {
                        Log.e("ExoPlayerError", "Error: " + error.getMessage());
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.getCause();
            playSong(false);
        }
    }

    private void setVideoPath(String path) {
        try {
            String username = "bob@google.org";
            String password = "Password1";
            String secretID = "BlahBlahBlah";
            String SALT2 = "deliciously salty";

            byte[] key = (SALT2 + username + password).getBytes("UTF-8");
            MessageDigest sha = MessageDigest.getInstance("SHA-1");
            key = sha.digest(key);
            key = Arrays.copyOf(key, 16); // use only first 128 bit

            SecretKeySpec secretKeySpec = new SecretKeySpec(key, "AES");
            Cipher decipher = Cipher.getInstance("AES");
            decipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

            DefaultBandwidthMeter bandwidthMeter = new DefaultBandwidthMeter.Builder(this).build();
            //ExoTrackSelection.Factory trackSelectionFactory = new AdaptiveTrackSelection.Factory();

// Create DefaultTrackSelector with the factory
           // DefaultTrackSelector trackSelector = new DefaultTrackSelector(this, trackSelectionFactory);

           // LoadControl loadControl = new DefaultLoadControl();
           /* ExoPlayer player = ExoPlayerFactory.newSimpleInstance(this, trackSelector, loadControl);

            simpleExoPlayer.setPlayer(player);*/
           /* ExoPlayer player = new ExoPlayer.Builder(this)
                    .setTrackSelector(trackSelector)
                    .setLoadControl(loadControl)
                    .build();*/

            DataSource.Factory dataSourceFactory = new EncryptedFileDataSourceFactory(decipher, secretKeySpec, null, bandwidthMeter);
          //  ExtractorsFactory extractorsFactory = new DefaultExtractorsFactory();
            try {
                Uri uri = Uri.parse(path);
                //   MediaSource videoSource = new ExtractorMediaSource(uri, dataSourceFactory, extractorsFactory, null, null);
                ProgressiveMediaSource videoSource = new ProgressiveMediaSource.Factory(dataSourceFactory)
                        //  .setExtractorsFactory(new DefaultExtractorsFactory())
                        .createMediaSource(MediaItem.fromUri(uri));

                videoView.setMedia(videoSource);
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.getCause();
            playSong(false);
        }
    }

    public static HomeActivity getInstance() {
        return hm;
    }



    @OptIn(markerClass = UnstableApi.class)
    private void setVideoPath121(String path) {
        Log.e("Path", "Song path: " + path);
        if (!path.isEmpty() && !path.equals("null")) {
            File file = new File(path);
            if (!file.exists()) {
                Log.e("ExoPlayer", "File...... not found!");
            } else {
                Log.e("ExoPlayer", "File...... found!");

                try {
                    String username = "bob@google.org";
                    String password = "Password1";

                    String SALT2 = "deliciously salty";

                    byte[] key = (SALT2 + username + password).getBytes("UTF-8");
                    MessageDigest sha = MessageDigest.getInstance("SHA-1");
                    key = sha.digest(key);
                    key = Arrays.copyOf(key, 16); // use only first 128 bit

                    SecretKeySpec secretKeySpec = new SecretKeySpec(key, "AES");
                    Cipher decipher = Cipher.getInstance("AES");
                    decipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

                    BandwidthMeter bandwidthMeter = new DefaultBandwidthMeter.Builder(this).build();
                    DefaultTrackSelector trackSelector = new DefaultTrackSelector(this);
                    LoadControl loadControl = new DefaultLoadControl();

                    try {
                        Log.e("Path", "Song path uri: " + path);

                        DefaultDataSource.Factory dataSourceFactory = new DefaultDataSource.Factory(this);
                        ProgressiveMediaSource.Factory mediaSourceFactory = new ProgressiveMediaSource.Factory(dataSourceFactory);
                        ProgressiveMediaSource mediaSource = mediaSourceFactory.createMediaSource(MediaItem.fromUri(path));

                        ExoPlayer player = new ExoPlayer.Builder(this)
                                .setTrackSelector(trackSelector)
                                .setBandwidthMeter(bandwidthMeter)
                                .setLoadControl(loadControl)
                                .build();

                        long playbackPosition = player.getCurrentPosition();
                        player.setMediaSource(mediaSource);
                        player.seekTo(playbackPosition);

                        videoView.setMedia(mediaSource);
                        //videoView.release();

                        player.addListener(new Player.Listener() {
                            @Override
                            public void onPlayerError(PlaybackException error) {
                                Log.e("ExoPlayerError", "Error: " + error.getMessage());
                            }
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } catch (Exception e) {
                    e.getCause();
                    playSong(false);
                }
            }
        }
    }

    @OptIn(markerClass = UnstableApi.class)
    private void setVideoPathStaticPath(String path) {
        Log.e("Path", "Song path: " + path);

        if (!path.isEmpty() && !path.equals("null")) {
            path = "https:\\/\\/api.alenkamedia.com\\/mp3files\\/199344.mp3";

            try {
                String username = "bob@google.org";
                String password = "Password1";

                String SALT2 = "deliciously salty";

                byte[] key = (SALT2 + username + password).getBytes("UTF-8");
                MessageDigest sha = MessageDigest.getInstance("SHA-1");
                key = sha.digest(key);
                key = Arrays.copyOf(key, 16); // use only first 128 bit

                SecretKeySpec secretKeySpec = new SecretKeySpec(key, "AES");
                Cipher decipher = Cipher.getInstance("AES");
                decipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

                BandwidthMeter bandwidthMeter = new DefaultBandwidthMeter.Builder(this).build();
                TrackSelector trackSelector = new DefaultTrackSelector(this);
                LoadControl loadControl = new DefaultLoadControl();

                try {
                    MediaSource mediaSource = new ProgressiveMediaSource.Factory(new DefaultDataSource.Factory(this),
                            new DefaultExtractorsFactory())
                            .createMediaSource(MediaItem.fromUri(path));

                    ExoPlayer player = new ExoPlayer.Builder(this)
                            .setTrackSelector(trackSelector)
                            .setBandwidthMeter(bandwidthMeter)
                            .setLoadControl(loadControl)
                            .build();

                    player.setMediaSource(mediaSource);
                    player.prepare();
                    videoView.setMedia(Uri.parse(path));
                    player.addListener(new Player.Listener() {
                        @Override
                        public void onPlayerError(PlaybackException error) {
                            Log.e("ExoPlayerError", "Error: " + error.getMessage());
                        }
                    });

                } catch (Exception e) {
                    e.printStackTrace();
                }
            } catch (Exception e) {
                e.getCause();
                playSong(false);
            }
        }
    }

/*  private void setVisibilityAndPlayAdvertisement(final ArrayList<Advertisements> arrAdvertisements, int gblindex, String type) {
        currentlyPlayingAdAtIndex = gblindex;
        if (currentlyPlayingAdAtIndex < 0) { // If ad is playing for the first time.
            currentlyPlayingAdAtIndex = 0;


        } else if (currentlyPlayingAdAtIndex == arrAdvertisements.size() - 1) { // If ad playing is at the last index
            currentlyPlayingAdAtIndex = 0;
        } else { // If ad is between 0 and index of ads array.
            currentlyPlayingAdAtIndex++;
        }

        if (type.equals("Song")) {
            if (currentlyPlayingSongAdAtIndex != 0)
                currentlyPlayingSongAdAtIndex = currentlyPlayingAdAtIndex;
            if (!gblTypetag.equals("Min"))
                gblTypetag = "Song";
            PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
            //  if (currentlyPlayingSongAdAtIndex != -1)
            //   arrAdvertisementsSong.get(currentlyPlayingSongAdAtIndex).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);
            isAdsAtPlayPlayed = false;
        } else if (type.equals("Min")) {
            currentlyPlayingMinAdAtIndex = currentlyPlayingAdAtIndex;
            gblTypetag = "Min";
            isAdXMin = true;
            PlaylistWatcher.ADVERTISEMENT_TIME_COUNTER = 0;
            isAdsAtPlayPlayed = false;
        } else if (type.equals("Fixed")) {
            currentlyPlayingFixedAdAtIndex = currentlyPlayingAdAtIndex;
            gblTypetag = "Fixed";
            isAtPlayOnce = true;

            isAdsAtPlayPlayed = true;
        }

        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            videoView.setTag(VIDEO_AD_VIEW_TAG);
            txtSongTitle.setText(arrAdvertisements.get(gblindex).getAdvtName());
            txtSongArtist.setText("");
            Starttag = 1;
            setVideoPathForAds(arrAdvertisements.get(gblindex).getAdvtFilePath());
            videoView.start();
            insertAdvertisementStatus(arrAdvertisements.get(gblindex).getAdvtID());
        });

    }
*/

    private void setVisibilityAndPlayAdvertisement(final ArrayList<Advertisements> arrAdvertisements, int gblindex, String type) {

        currentlyPlayingAdAtIndex = gblindex;
        if (currentlyPlayingAdAtIndex < 0) { // If ad is playing for the first time.
            currentlyPlayingAdAtIndex = 0;

        } else if (currentlyPlayingAdAtIndex >= arrAdvertisements.size() - 1) { // If ad playing is at the last index
            currentlyPlayingAdAtIndex = 0;
        } else { // If ad is between 0 and index of ads array.
            currentlyPlayingAdAtIndex++;
        }

       if (type.equals("Song")) {
            currentlyPlayingSongAdAtIndex = currentlyPlayingAdAtIndex;
            gblTypetag="Song";
        } else if (type.equals("Min")) {
            currentlyPlayingMinAdAtIndex = currentlyPlayingAdAtIndex;
            gblTypetag = "Min";
        } else if (type.equals("Fixed")) {
            currentlyPlayingFixedAdAtIndex = currentlyPlayingAdAtIndex;
            gblTypetag = "Fixed";
        }

        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            videoView.setTag(VIDEO_AD_VIEW_TAG);
            txtSongTitle.setText(arrAdvertisements.get(currentlyPlayingAdAtIndex).getAdvtName());
            txtSongArtist.setText("");
            Starttag = 1;
            setVideoPath(arrAdvertisements.get(currentlyPlayingAdAtIndex).getAdvtFilePath());
            videoView.start();
            insertAdvertisementStatus(arrAdvertisements.get(currentlyPlayingAdAtIndex).getAdvtID());
        });

    }

    private void enableControls() {
        btnPlayPause.setSelected(false);
        btnVolume.setEnabled(true);
        btnPlayPause.setEnabled(true);
    }

    private void disableControls() {
        btnPlayPause.setSelected(true);
        btnVolume.setEnabled(false);
        btnPlayPause.setEnabled(false);
    }

    private void getPlaylistsForCurrentTime() {
        arrPlaylists.clear();
        ArrayList<Playlist> TempPlayListsForCurrentTime = new PlaylistManager(HomeActivity.this, null).getTempPlaylistForCurrentTimeOnly();
        if ((TempPlayListsForCurrentTime != null) && (TempPlayListsForCurrentTime.size() > 0)) {
            arrPlaylists.addAll(TempPlayListsForCurrentTime);
        } else {
            ArrayList<Playlist>  playlistsAll = new PlaylistManager(HomeActivity.this, null).getAllTempPlaylistInPlayingOrderfrCurrentDay();
            if ((playlistsAll != null) && (!playlistsAll.isEmpty())) {

            }
            else {
                ArrayList<Playlist> playlistsForCurrentTime = new PlaylistManager(HomeActivity.this, null).getPlaylistForCurrentTimeOnly();
                if ((playlistsForCurrentTime != null) && (playlistsForCurrentTime.size() > 0)) {
                    arrPlaylists.addAll(playlistsForCurrentTime);
                }
            }
        }

        ArrayList<Songs> songsTot = new PlaylistManager(HomeActivity.this, null).getAllDownloadedSongs();
        if (arrTotSong.size() > 0) {
            arrTotSong.clear();
        }
        if ((songsTot != null) && (songsTot.size() > 0)) {
            arrTotSong.addAll(songsTot);
        }
        if ((arrTotSong != null) && (arrTotSong.size() > 0)) {
            songAdapter = new SongAdapter(this, arrTotSong);
            lvSongs.setVisibility(View.VISIBLE);
            lvSongs.setAdapter(songAdapter);
        }

        if ((arrPlaylists != null) && (arrPlaylists.size() > 0)) {
            getSongsForPlaylist(arrPlaylists.get(0));
            int r;
            if (p == 1) {
                r = namesListMyPlaylist.size();
            } else {
                r = AllPlaylistsDateWise.size();
            }
            for (int i = 0; i < r; i++) {
                lvPlaylist.getAdapter().getView(i, lvPlaylist.getChildAt(i), lvPlaylist);
            }

        } else {
            SelectionMiniPlayerPlay();
            txtCurrentPlaylist.setText("");
        }
    }

    public void playAzaan() {
        runOnUiThread(() -> {
            try {
                if (!prayerfilepath.equals("")) {
                    isplayingAzan = 1;
                    videoView.reset();
                    videoView.setMedia(Uri.parse(prayerfilepath));//setVideoPath(prayerfilepath);
                    videoView.start();
                    SelectionMiniPlayerPause();
                    txtSongTitle.setText("Playing Azaan");
                    txtSongArtist.setText("");
                    insertPrayerStatus();
                    prayerstatus = 1;
                } else {
                    videoView.pause();
                    prayerstatus = 1;

                }
            } catch (Exception e) {
                e.getCause();
            }
        });
    }

    private void prayerSelector() {
        pryswtch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                pryswtch.setChecked(true);
                prayeroffschedule.setVisibility(View.VISIBLE);
                pryerswtch = 1;

            } else {
                pryswtch.setChecked(false);
                prayeroffschedule.setVisibility(View.INVISIBLE);
                pryerswtch = 0;
            }
        });
    }




    private void adhanSelector() {
        adhswtch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                SharedPreferenceUtil.setStringPreference(HomeActivity.this, AlenkaMediaPreferences.Is_PlayAzan, "1");
                adhswtch.setChecked(true);
                ajhanswtch = 1;

            } else {
                SharedPreferenceUtil.setStringPreference(HomeActivity.this, AlenkaMediaPreferences.Is_PlayAzan, "0");

                adhswtch.setChecked(false);
                ajhanswtch = 0;
            }
        });
    }

    private void fillMyPlaylist(String response) {
        try {
            arrmyPlaylist.clear();
            namesListMyPlaylist.clear();
            JSONArray jsonArray = new JSONArray(response);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                Playlist modal = new Playlist();
                String startTime = jsonObject.getString("StartTime");
                String endTime = jsonObject.getString("EndTime");
                modal.setStart_time(startTime);
                modal.setEnd_time(endTime);
                modal.setsplPlaylist_Id(jsonObject.getString("splPlaylistId"));
                modal.setsplPlaylist_Name(jsonObject.getString("splPlaylistName"));
                arrmyPlaylist.add(modal);
            }
            for (Playlist event : arrmyPlaylist) {

                boolean isFound = false;
                // check if the event name exists in noRepeat
                for (Playlist e : namesListMyPlaylist) {
                    if (e.getsplPlaylist_Id().equalsIgnoreCase(event.getsplPlaylist_Id()))
                        isFound = true;
                }

                if (!isFound) {
                    namesListMyPlaylist.add(event);
                }
            }

            if (namesListMyPlaylist != null && namesListMyPlaylist.size() > 0) {
                playlistAdapter = new PlaylistAdapter(HomeActivity.this, namesListMyPlaylist, false, lvPlaylist);
                lvPlaylist.setVisibility(View.VISIBLE);
                lvPlaylist.setAdapter(playlistAdapter);
                lvPlaylist.deferNotifyDataSetChanged();

                lvPlaylist.setOnItemClickListener((parent, view, position, id) -> {
                    if (Utilities.isConnected()) {
                        getTitlesFrView(position);
                    }

                });

            }
        } catch (Exception e) {
            e.getCause();
        }
    }

    private void getTitlesFrView(int position) {
        try {
            gblpositionmy = position;
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("splPlaylistId", namesListMyPlaylist.get(position).getsplPlaylist_Id());

            new OkHttpUtil(HomeActivity.this, Constants.GET_SPL_PLAY_LIST_TITLES, jsonObject.toString(), HomeActivity.this, false, Constants.GET_SPL_PLAY_LIST_TITLES_TAG).callRequest();
        } catch (Exception e) {
            e.getCause();
        }
    }

    private void getMyPlaylist() {
        AllPlaylistsDateWise.clear();
        ArrayList<Playlist> playlists = new PlaylistManager(HomeActivity.this, null).getAllPlaylistInPlayingOrder();
        AllPlaylistsDateWise.addAll(playlists);
        try {
            JSONObject json = new JSONObject();

            json.put("DfClientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            json.put("TokenId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.TOKEN_ID));
            json.put("WeekNo", Utilities.getCurrentDayNumber());
            json.put("CurrentDateTime", Utilities.currentFormattedDate());

            new OkHttpUtil(HomeActivity.this, Constants.GetMyPlaylist, json.toString(), HomeActivity.this, false, Constants.GetMyPlaylist_TAG).callRequest();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void getAllPlaylist() {
        AllPlaylistsDateWise.clear();
        lvPlaylist.setVisibility(View.INVISIBLE);
        ArrayList<Playlist> playlists = new PlaylistManager(HomeActivity.this, null).getAllPlaylistInPlayingOrder();

        for (Playlist event : playlists) {

            boolean isFound = false;
            // check if the event name exists in noRepeat
            for (Playlist e : AllPlaylistsDateWise) {
                if (e.getsplPlaylist_Id().equalsIgnoreCase(event.getsplPlaylist_Id()))
                    isFound = true;
            }

            if (!isFound) {
                AllPlaylistsDateWise.add(event);
            }
        }

        if (AllPlaylistsDateWise != null && AllPlaylistsDateWise.size() > 0) {
            playlistAdapter = new PlaylistAdapter(HomeActivity.this, AllPlaylistsDateWise, false, lvPlaylist);
            lvPlaylist.setOnItemClickListener(playlistClickListener);
            lvPlaylist.setVisibility(View.VISIBLE);
            lvPlaylist.setAdapter(playlistAdapter);
            lvPlaylist.deferNotifyDataSetChanged();

        }
    }

    private void getSongsForPlaylist(Playlist playlist) {
        if (AlenkaMedia.currentPlaylistId.equals("")) {
            AlenkaMedia.currentPlaylistId = playlist.getsplPlaylist_Id();
        }

        if (!AlenkaMedia.currentPlaylistId.equals(playlist.getsplPlaylist_Id())) {
            AlenkaMedia.currentPlaylistId = playlist.getsplPlaylist_Id();
        }

        currentlyPlayingSongAtIndex = 0;

        currentPlaylist = playlist;

        if (currentPlaylist.getIsFadingActive() == 1) {
            videoView.setVolume(0);
        }

        txtCurrentPlaylist.setText(arrPlaylists.get(0).getsplPlaylist_Name());

        if (arrSongs.size() > 0) arrSongs.clear();

        ArrayList<Songs> songs = new PlaylistManager(HomeActivity.this, null).getSongsForPlaylist(playlist.getsplPlaylist_Id());

        if ((songs != null) && (songs.size() > 0)) {
            arrSongs.addAll(songs);
        }

        if ((arrSongs != null) && (arrSongs.size() > 0)) {

            if (playlist.getIsSeparatinActive() == 0) {

                sort(arrSongs);
            } else {
                Collections.shuffle(arrSongs);
            }

            txtDownload.setVisibility(View.GONE);
            lvSongs.setOnItemClickListener(songClickListener);
        } else {

            ArrayList<Songs> songNotDownloaded = new PlaylistManager(HomeActivity.this, null).getSongsThatAreNotDownloaded(playlist.getsplPlaylist_Id());

            if (songNotDownloaded != null) {
                if (songNotDownloaded.size() > 0) {

                    if (!Utilities.isMyServiceRunning(DownloadService.class, HomeActivity.this)) {
                        startService(new Intent(HomeActivity.this, DownloadService.class).putExtra(Constants.TAG_START_DOWNLOAD_SERVICE, true));
                        doBindService();
                    }

                }
            } else {
                Utilities.showToast(HomeActivity.this, "No songs to play");
            }
        }

        try {
            if (arrSongs.size() > 0) {
                Handler mHandler = new Handler(getMainLooper());
                mHandler.post(() -> {
                    enableControls();
                    txtCurrentPlaylist.setText(arrPlaylists.get(0).getsplPlaylist_Name());
                    videoView.setVisibility(View.VISIBLE);
                    videoView.setTag(VIDEO_VIEW_TAG);
                    if (arrAdvertisementsSong.size() > 0) {
                        PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
                        PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER++;

                        //  incrementAdsValue(true, false, currentlyPlayingSongAdAtIndex);
                                //  incrementAdsValue(false, false, currentlyPlayingSongAdAtIndex);
                                /*PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
                                if (currentlyPlayingSongAdAtIndex != -1)
                                    arrAdvertisementsSong.get(currentlyPlayingSongAdAtIndex).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);
                                PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER++;
                                if (currentlyPlayingSongAdAtIndex != -1)
                                    arrAdvertisementsSong.get(currentlyPlayingSongAdAtIndex).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);*/
                            }


                    txtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtSongTitleinList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtPreSongArtistinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtPreSongTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtArtistTitleinList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtSongTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtsongstitlesmrtsong.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtartisttitlesmrtsong.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtArtistTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtArtistTitlesearchartist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtSongTitlesearchartist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtSongTitleinplayListGrid.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtArtistTitleinplayListGrid.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtSongTitleinplayListGridtolist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtArtistTitleinplayListGridtolist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtSongTitleadvt.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtArtistTitleadvt.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtSongTitlesearch.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtArtistTitlesearch.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtSongTitlesetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtArtistTitlesetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txttitleplayersetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtartistplayersetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                    txtSongTitlecm.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                    txtArtistTitlecm.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());

                    if (arrSongs.size() > 1) {
                        NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                        NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                        NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());
                    }
                    Starttag = 2;

                    setVideoPath(arrSongs.get(currentlyPlayingSongAtIndex).getSongPath());
                    sendStatusOfWeb();
                });
            } else {
                videoView.setVisibility(View.INVISIBLE);
            }
        } catch (Exception e) {
            e.getCause().toString();
        }
    }


    protected void onDestroy() {
        doUnbindService();
        insertTasklog("Player stop");
        if (broadcastReceiver != null) {
            unregisterReceiver(broadcastReceiver);
        }
        if (networkChangeReceiver != null) {
            unregisterReceiver(networkChangeReceiver);
        }
        if(onDownloadComplete!=null) {
            unregisterReceiver(onDownloadComplete);
        }
        stopService(new Intent(HomeActivity.this, DownloadService.class));
        if (videoView != null) {
            if (videoView.isPlaying())
                videoView.stop();
        }
        super.onDestroy();
    }




    /*@Override
    protected void onPause() {
        try {
            super.onPause();
            if(videoView.isPlaying())
            {
                videoView.stop();
            }

            if (networkChangeReceiver !=null) {
                unregisterReceiver(networkChangeReceiver);
            }
            finish();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }*/


    private void sendDatabaseToServer() {
        new SendDatabaseToServerAsyncTask().execute();
    }

    @Override
    protected void onStart() {
        super.onStart();
        sendDatabaseToServer();
        insertTasklog("Starting Player");
        if (!isServiceRunning(ApplicationChecker.class)) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                startForegroundService(new Intent(this, ApplicationChecker.class));//service will run in the background indefinitely // Android P change: https://developer.android.com/about/versions/oreo/android-8.0-changes.html
            } else {
                startService(new Intent(HomeActivity.this, ApplicationChecker.class));
            }
        } else {
            Utilities.showToast(HomeActivity.this, "Service Already Running");
        }
       // getApkver();
       // checkApkver();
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

    @Override
    protected void onResume() {
        super.onResume();
        Log.e(TAG, "Starting timer");
      //  startRepeatingTimer(null);
        //sendLastCrashLog();
        updatePlayerLoginStatus();
    }

    private boolean haveNetworkConnection() {

        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {

        if (Integer.parseInt(String.valueOf(Build.VERSION.SDK_INT)) > 5 && keyCode == KeyEvent.KEYCODE_BACK && event.getRepeatCount() == 0) {
            Log.d("CDA", "onKeyDown Called");
            onBackPressed();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void shouldUpdateTimeOnServer() {

        if (Utilities.isConnected()) {
            updatePlayerSongsStatus();
            updateDownloadedSongsStatusOnServer();
            checkForUpdateData();
            lastreportstatus=Utilities.currentTime();
        }
    }

    @Override
    public void checkForPendingDownloads() {
//        checkForUnfinishedDownloads();
    }

    @Override
    public void playAdvertisement(final ArrayList<Advertisements> arrAdvertisements, final String type) {

        if (arrAdvertisements == null || arrAdvertisements.size() == 0) {
            PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
            //PlaylistWatcher.ADVERTISEMENT_TIME_COUNTER = 0;
            if(alarm!=null)
            {
               alarm.setGapMin("Gap");
            }
            shouldPlaySoftStopAd = false;
            return;
        }

        String adPlayType = "";
        if (type.equals("1")) {
            adPlayType="Hard Stop";
           /* if (currentlyPlayingMinAdAtIndex < 0) {
                adPlayType = arrAdvertisements.get(0).getPlayingType();
            } else if ((currentlyPlayingMinAdAtIndex == arrAdvertisementsMin.size() - 1)) { // If ad playing is at the last index
                adPlayType = arrAdvertisements.get(0).getPlayingType();
            } else {
                adPlayType = arrAdvertisements.get(currentlyPlayingMinAdAtIndex).getPlayingType();
            }*/

        }
        else {
            if (type.equals("3")) {
                adPlayType="Hard Stop";
              /*  if (currentlyPlayingFixedAdAtIndex < 0) {

                    adPlayType = arrAdvertisements.get(0).getPlayingType();
                } else if ((currentlyPlayingFixedAdAtIndex == arrAdvertisementsFixed.size() - 1)) { // If ad playing is at the last index

                    adPlayType = arrAdvertisements.get(0).getPlayingType();
                } else {
                    adPlayType = arrAdvertisements.get(currentlyPlayingFixedAdAtIndex).getPlayingType();
                }*/
            }
        }

        /*else if (type.equals("2")) {                        //RR 20 June
            if (currentlyPlayingSongAdAtIndex < 0) {

                adPlayType = arrAdvertisements.get(0).getPlayingType();
            } else if ((currentlyPlayingSongAdAtIndex == arrAdvertisementssong.size() - 1)) { // If ad playing is at the last index

                adPlayType = arrAdvertisements.get(0).getPlayingType();
            } else {
                adPlayType = arrAdvertisements.get(currentlyPlayingSongAdAtIndex).getPlayingType();
            }

        }*/
        if (adPlayType.equals("Hard Stop")) {
            Utilities.showToast(HomeActivity.this, "Time to Play AD");
            // Stop current song and play song
            runOnUiThread(() -> {
                if (arrAdvertisements.size() > 0) {
                    if (type.equals("1")) {
                        if(!FixedAd.equals("playing")) {
                            if (videoView.isPlaying()) {
                                videoView.stop();
                            }
                            setVisibilityAndPlayAdvertisement(arrAdvertisements, currentlyPlayingMinAdAtIndex, "Min");
                        }
                        else {
                            if(alarm!=null)
                            {
                                alarm.setGapMin("Gap");
                            }

                        }
                    }
                    if (type.equals("3")) {
                        FixedAd="playing";
                        if (videoView.isPlaying()) {
                            videoView.stop();
                        }
                        setVisibilityAndPlayAdvertisement(arrAdvertisements, currentlyPlayingFixedAdAtIndex, "Fixed");
                    }

                }
            });
        } else if (adPlayType.equals("Soft Stop")) {
            shouldPlaySoftStopAd = true;
        }
    }


    @Override
    public void getAdvertisementAfterPlaying(String type) {
        if(arrAdvertisementsMin.isEmpty()) {
            ArrayList<Advertisements> advertisements = new AdvertisementsManager(HomeActivity.this).getAdvertisementsThatAreDownloaded();
            arrAdvertisementsMin.clear();
            if (advertisements != null && advertisements.size() > 0) {
                for (Advertisements ad : advertisements) {
                    if (ad.getIsMinute().equals("1")) {
                        arrAdvertisementsMin.add(ad);
                    }
                }
            }

        }
        if (!arrAdvertisementsMin.isEmpty()) {
            checkMinadsaccordingtimelimit();
            if(alarm!=null)
            {
                if(arrAdvertisementsMintimeslotsubset.size()>0) {
                    String min = arrAdvertisementsMintimeslotsubset.get(0).getTotalMinutes();
                    SharedPreferenceUtil.setStringPreference(HomeActivity.this, AlenkaMediaPreferences.total_minute_after_adv_play, min);
                    alarm.setMinindex(currentlyPlayingMinAdAtIndex, arrAdvertisementsMintimeslotsubset);
                    alarm.setGapMin("Continue");
                }
                else {
                    alarm.setGapMin("Gap");
                }

            }
        }
    }

    public void pauseplayer() {
        runOnUiThread(() -> {
            try {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                    btnPlayPause.setSelected(true);
                }
                if (fadingMediaPlayer != null && fadingMediaPlayer.isFadingMediaPlaying()) {
                    fadingMediaPlayer.pause();
                    SelectionMiniPlayerPlay();
                    btnPlayPause.setSelected(true);
                }
            } catch (Exception e) {
                Log.e("Media Player", "Playing Error: " + e.getCause().toString());
                Toast.makeText(HomeActivity.this, e.getCause().toString(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void playprayer() {
        runOnUiThread(() -> {
            try {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                    btnPlayPause.setSelected(true);
                    insertPrayerStatus();
                    prayerstatus = 1;
                } else {
                    insertPrayerStatus();
                    prayerstatus = 1;
                }
            } catch (Exception e) {
                e.getCause().toString();
                Log.e("Media Player", "Playing Error: " + e.getCause().toString());
                Toast.makeText(HomeActivity.this, e.getCause().toString(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void stopprayer() {
        runOnUiThread(() -> {
            if (isplayingAzan == 1) {
                isplayingAzan = 0;
                currentlyPlayingSongAtIndex = 0;
                playSong(false);
                SelectionMiniPlayerPause();
                btnPlayPause.setSelected(false);
            } else {
                prayerstatus = 0;
                currentlyPlayingSongAtIndex = 0;
                playSong(false);
                btnPlayPause.setSelected(false);
                SelectionMiniPlayerPause();
            }
        });
    }


    public void checkMinadsaccordingtimelimit() {
        if(arrAdvertisementsMin.size()>0)
        {
            arrAdvertisementsMintimeslotsubset.clear();
            arrAdvertisementsMintimeslot.clear();
            arrAdvertisementsMintimeslot.addAll(arrAdvertisementsMin);

            for (int i=0;i<arrAdvertisementsMintimeslot.size();i++) {
                SimpleDateFormat sdf = new SimpleDateFormat("hh:mm aa", Locale.US);
                String currentTime = sdf.format(new Date());
                long currentTimeMillis = convertAMPMtoMilliseconds(currentTime);
                long startTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsMintimeslot.get(i).getBetweenStartTime());
                long endTimeInMillis = convertAMPMtoMilliseconds(arrAdvertisementsMintimeslot.get(i).getBetweenEndTime());
                if ((currentTimeMillis >= startTimeInMillis) && (currentTimeMillis <= endTimeInMillis)) {
                    arrAdvertisementsMintimeslotsubset.add(arrAdvertisementsMintimeslot.get(i));
                }

            }
        }

    }

    /*This method inserts the status of song as played in database.*/

    @Override
    public void onBackPressed() {

        if (doubleBackToExitPressedOnce) {
            super.onBackPressed();
            if (videoView.isPlaying()) {
                videoView.stop();
            }
        //    insertTasklog("Player Stop");
            AlenkaMedia.playlistStatus = -12;
            AlenkaMedia.currentPlaylistId = "";
            //  System.exit(2);
            updateLogoutStatus();
            return;
        }

        this.doubleBackToExitPressedOnce = true;
        Utilities.showToast(HomeActivity.this, "Please click BACK again to exit");
        new Handler().postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);
    }

    @Override
    protected void onStop() {
        cancelRepeatingTimer(null);
        videoView.stop();
        stopService(new Intent(HomeActivity.this, DownloadService.class));
        super.onStop();
    }


    public void startRepeatingTimer(View view) {
        if (alarm != null) {
            alarm.setWatcher();
        }
    }

    public void cancelRepeatingTimer(View view) {
        if (alarm != null) {
            alarm.cancelWatcher();
        }
    }

    public void onPlaylistTimeChanged(int playlistCode) {

        switch (playlistCode) {
            case PlaylistWatcher.NO_PLAYLIST: {
                if (videoView.isPlaying()) {
                    videoView.stop();
                    videoView.setVisibility(View.GONE);
                }
            }
            break;

            case PlaylistWatcher.PLAYLIST_PRESENT: {
                getPlaylistsForCurrentTime();
            }
            break;
        }
    }

    public void switchPlaylist() {

        if (videoView.isPlaying()) {
            videoView.stop();
            getPlaylistsForCurrentTime();
        }
    }

    public void insertSongStatus(final int index) {
        try {
            String artist_id = arrSongs.get(index).getArtist_ID();
            String title_id = arrSongs.get(index).getTitle_Id();
            // String timeid=arrSongs.get(index).getT_Time();
            String spl_plalist_id = arrSongs.get(index).getSpl_PlaylistId();

            PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
            playerStatusManager.artist_id = artist_id;
            playerStatusManager.title_id = title_id;
            playerStatusManager.spl_playlist_id = spl_plalist_id;
            playerStatusManager.insertSongPlayedStatus();

            playerStatusManager = null;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void insertTasklog(String task) {
        PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
        playerStatusManager.inserttasklogs(task);
    }



    public void insertAdvertisementStatus(String advId) {
        String currentDate = Utilities.currentDate();
        String currentTime = Utilities.currentTime();
        PlayerStatus playerStatus = new PlayerStatus();
        playerStatus.setAdvPlayedDate(currentDate);
        playerStatus.setAdvPlayedTime(currentTime);
        playerStatus.setAdvIdStatus(advId);
        playerStatus.setPlayerStatusAll("adv");
        PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
        playerStatusManager.insertAdvPlayerStatus(playerStatus);
    }

    public void insertPrayerStatus() {

        String currentDate = Utilities.currentDate();
        String currentTime = Utilities.currentTime();

        PlayerStatus playerStatus = new PlayerStatus();
        playerStatus.setPrayerPlayedDate(currentDate);
        playerStatus.setPrayerPlayedTime(currentTime);
        playerStatus.setPlayerStatusAll("pry");
        PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
        playerStatusManager.insertPrayerPlayerStatus(playerStatus);
    }

    private void updatePlayerLoginStatus() {

        PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
        playerStatusManager.updateLoginStatus();
        playerStatusManager.updateHeartBeatStatus();
        playerStatusManager.updateDataOnServer();
    }

    private void updatePlayerSongsStatus() {
        PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
        playerStatusManager.sendPlayedSongsStatusOnServer();
    }

    private void updateLogoutStatus() {

        PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
        playerStatusManager.updateLogoutStatus();
    }

    @Override
    public void onResponse(String response, int tag) {
        if (response == null || response.equals("") || response.length() < 1) {
            Utilities.showToast(HomeActivity.this, "Empty response for player statuses");
            //  Utilities.showToast(HomeActivity.this, String.valueOf(tag));
        } else {
            switch (tag) {

                case Constants.Get_TAG: {
                    tagForSongs(response);
                }
                break;

                case Constants.GetGenreTagSearch_Tag: {
                    tagSearch(response);
                }
                break;

                case Constants.GetSongs_TAG: {
                    SongsForPlaylist(response);
                }
                break;

                case Constants.Update_PrySchd_Tag: {
                    if (response != null) {
                        Utilities.showToast(HomeActivity.this, "Timings Updated");
                    }
                }
                break;

                case Constants.GetMyPlaylist_TAG: {
                    try {

                        if (response != null) {
                            fillMyPlaylist(response);
                        }

                    } catch (Exception e) {
                        e.getCause();
                    }
                }
                break;

                case Constants.GET_SPL_PLAY_LIST_TITLES_TAG: {
                    try {
                        if (response != null) {
                            getTitlesFromPlayList(response);
                        }

                    } catch (Exception e) {
                        e.getCause();
                    }
                }
                break;

                case Constants.GetMyPlaylistSchdule_TAG: {
                    if (response != null) {
                        FillSchdSpinner(response);
                        FillPlayListSpinner(response);
                        FillSchdSpinnerAssignToken(response);
                        FillSchdSpinnerView(response);
                    }
                }
                break;

                case Constants.SaveSchedule_TAG: {
                    if (response != null) {
                        pickerDialogschd.dismiss();
                        Utilities.showToast(HomeActivity.this, "Schedule Created");
                        if (Utilities.isConnected()) {
                            getNewCreatePlayList();
                        }
                    }
                }
                break;

                case Constants.Send_SMRT_PLAY_LIST_Tag: {
                    if (response != null) {
                        Utilities.showToast(HomeActivity.this, "SmartPlaylist Created");
                        getMyPlaylist();
                    }
                }
                break;

                case Constants.GET_SMRT_PLAY_LIST_TITLES_TAG: {
                    if (response != null) {
                        getTitlesForSmrtPlayList(response);
                    }
                }
                break;

                case Constants.Send_ViewSchd_Tag: {
                    if (response != null) {
                        getschddaywisedisp(response);
                    } else {
                        lvschdview.setVisibility(View.INVISIBLE);
                        lvschd.setVisibility(View.INVISIBLE);
                    }
                }
                break;


                case Constants.GetAssignSchdToken_TAG: {
                    if (response != null) {
                        spinnerfrschd.setSelection(0);
                        if (tokenassignschd == 1) {
                            Utilities.showToast(HomeActivity.this, "Assigned to Player");
                            //new PlaylistManager(getApplicationContext(), null).getPlaylistsFromServer();
                            if (videoView.isPlaying()) {
                                videoView.stop();
                                tokenassignschd = 0;
                            }

                            if (progressschd != null) {
                                progressschd.stopAnimation();
                                progressschd.setVisibility(View.INVISIBLE);
                            }

                            if (pickerDialogassgnschd != null)
                                pickerDialogassgnschd.dismiss();

                            restartPlayer();
                        }
                    }

                }
                break;

                case Constants.SavePlaylistSchedule_TAG: {
                    if (response != null) {
                        Utilities.showToast(HomeActivity.this, "PlaylistScheduleSaved ");
                    }
                }
                break;

                case Constants.GetSmartPlaylist_TAG: {
                    try {

                        if (response != null) {
                            fillsmartplaylistsubcat(response);

                        }
                    } catch (Exception e) {
                        e.getCause();
                    }
                }
                break;

                case Constants.Update_ViewSchd_Tag: {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String res = jsonObject.getString("Response");
                        if (res != null) {
                            if (res.equals("2")) {
                                pickerDialogmodify.dismiss();
                                openDialogForConfirmation();
                            } else {
                                Toast.makeText(HomeActivity.this, "Updated Schedule", Toast.LENGTH_LONG).show();
                                pickerDialogmodify.dismiss();

                            }
                        }
                    } catch (Exception e) {
                        e.getCause();
                    }
                }
                break;


                case Constants.RENEW_TAG: {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String res = jsonObject.getString("Response");
                        if (res != null) {
                            if (res.equals("1")) {
                                resendlicensekey();
                            }
                        }
                    } catch (Exception e) {
                        e.getCause();
                    }
                }
                break;

                case Constants.Resendkey_TAG: {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String res = jsonObject.getString("Response");
                        if (res != null) {
                            if (res.equals("1")) {
                                Utilities.showToast(HomeActivity.this, "License key send ");
                            }
                        }
                    } catch (Exception e) {
                        e.getCause();
                    }
                }
                break;

                case Constants.UpdateAds_Tag: {
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String res = jsonObject.getString("Response");
                        if (res.equals("1")) {
                            Utilities.showToast(HomeActivity.this, "AdsUpdated ");
                            advschedule.setVisibility(View.INVISIBLE);
                            advertisement.setVisibility(View.VISIBLE);
                            clearAdvUpdateForm();
                            new PlaylistManager(HomeActivity.this, null).getAdvertisements();
                            try {
                                TimeUnit.SECONDS.sleep(10);
                            } catch (InterruptedException e) {
                                e.getCause();
                            }

                            getAdvertisements();
                            expAdvertisement();
                            alarm.setAdvertisements();

                        } else {
                            Utilities.showToast(HomeActivity.this, "No Internet connection");
                        }
                    } catch (Exception e) {
                        e.getCause();
                    }
                }
                break;

                case Constants.UNSCHEDULED_ADVERTISEMENTS_TAG:
                    unScheduledAds();
                    break;


            }
        }
    }

   public void checkverApi(String resp)
   {
        try {
            JSONObject jsonObject = new JSONObject(resp);
            String ver = jsonObject.getString("latest_version");
            String apkurl = jsonObject.getString("apk_url");
            downloadApkFile(HomeActivity.this,apkurl,"app-v1.2.0");

        }
        catch (Exception e)
        {
            
        }

   }


    @Override
    public void onError(Exception e, int tag) {

    }

    @Override
    public void onPlaylistStatusChanged(int status, String type) {
        ActiveSchdType=type;
        if((arrPlaylists!=null) && (arrPlaylists.size()>0)) {
            String p = arrPlaylists.get(0).getsplPlaylist_Id();
            String h=PlaylistWatcher.currentPlaylistID;
            ArrayList<Playlist> playlistArrayList;
            if(h.equals(""))
            {
                if(ActiveSchdType.equals("Temp"))
                {
                    playlistArrayList = new PlaylistManager(HomeActivity.this, null).getTempPlaylistForCurrentTimeOnly();
                }
                else {
                     playlistArrayList = new PlaylistManager(HomeActivity.this, null).getPlaylistForCurrentTimeOnly();
                }
                if((playlistArrayList!=null) && (playlistArrayList.size() > 0)) {
                    // Utilities.showToast(HomeActivity.this,"Return");
                    return;
                }
            }

            if(p.equals(h))
            {
                return;
            }
        }
        else
        {

        }
        switch (status) {
            case PlaylistWatcher.NO_PLAYLIST: {
                runOnUiThread(() -> {
                    if (videoView.isPlaying()) {
                        if (Starttag == 1) {
                            return;
                        } else {
                            if (videoView.isPlaying()) {
                                videoView.stop();
                            }
                            txtSongTitle.setVisibility(View.INVISIBLE);
                            txtSongArtist.setVisibility(View.INVISIBLE);
                            btnPlayPause.setSelected(true);
                            arrSongs.clear();
                            seekBar.setProgress(0);
                            NextxtSongTitle.setVisibility(View.INVISIBLE);
                            NexttxtSongArtist.setVisibility(View.INVISIBLE);
                            txtCurrentDuration.setText("00:00");
                            txtTotalDuration.setText("00:00");
                            //  PlaylistWatcher.currentDayOfTheWeek = -1;
                            File dir = getApplicationContext().getCacheDir();
                            deleteDir(dir);
                            getPlaylistsForCurrentTime();
                        }
                    }
                });
            }
            break;

            case PlaylistWatcher.PLAYLIST_PRESENT: {

                runOnUiThread(() -> {
                    if (videoView.isPlaying()) {
                        videoView.stop();
                    }
                    PlaylistWatcher.ADVERTISEMENT_TIME_COUNTER = 0;
                    PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;
                    /*if (currentlyPlayingSongAdAtIndex != -1)
                        arrAdvertisementsSong.get(currentlyPlayingSongAdAtIndex).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);*/
                    txtSongTitle.setVisibility(View.VISIBLE);
                    txtSongArtist.setVisibility(View.VISIBLE);
                    NextxtSongTitle.setVisibility(View.VISIBLE);
                    NexttxtSongArtist.setVisibility(View.VISIBLE);
                    insertTasklog("Playlist Starting");
                    getPlaylistsForCurrentTime();
                    pryStrtCounter = 0;

                });
            }
            break;

            case PlaylistWatcher.PLAYLIST_CHANGE: {

                runOnUiThread(() -> {
                    insertTasklog("Playlist Change");
                    if (videoView.isPlaying()) {
                        videoView.stop();
                    }
                    Utilities.showToast(HomeActivity.this, "Time To Change Playlist");
                    String id = PlaylistWatcher.currentPlaylistID;
                    // Check if the songs of next playlist have been downloaded, if not, restart the player.

                    ArrayList<Songs> downloadedSongs = new PlaylistManager(HomeActivity.this, null).getDownloadedSongsForPlaylist(PlaylistWatcher.currentPlaylistID);

                    if (downloadedSongs == null || downloadedSongs.size() == 0) {

                        if (Utilities.isMyServiceRunning(DownloadService.class, HomeActivity.this)) {

                            stopService(new Intent(HomeActivity.this, DownloadService.class));
                        }
                    }
                    PlaylistWatcher.ADVERTISEMENT_TIME_COUNTER = 0;
                    PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER = 0;

                    //  arrAdvertisementsSong.get(currentlyPlayingSongAdAtIndex).setTotalSongCounting(PlaylistWatcher.PLAY_AD_AFTER_SONGS_COUNTER);
                    getPlaylistsForCurrentTime();
                });
            }
            break;
        }
    }

    public void getschddaywisedisp(String mMessage) {
        try {
            arrViewSchd.clear();
            JSONArray jsonArray = new JSONArray(mMessage);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String playlistname = jsonObject.getString("Playlistname");
                String strtime = jsonObject.getString("StartTime");
                String endtime = jsonObject.getString("EndTime");
                String weekid = jsonObject.getString("weekid");
                String schid = jsonObject.getString("pschid");
                ViewSchedulePlaylist model = new ViewSchedulePlaylist();
                model.setsplPlaylist_Name(playlistname);
                model.setStarttime(strtime);
                model.setEndTime(endtime);
                model.setweekid(weekid);
                model.setschid(schid);

                arrViewSchd.add(model);
            }

            ScheduleAdapter schdadapter = new ScheduleAdapter(HomeActivity.this, R.layout.viewschdlistitems, arrViewSchd);

            if (ctrselschd == 1) {

                lvschd.setVisibility(View.VISIBLE);
                lvschd.setAdapter(schdadapter);
            } else {
                lvschdview.setVisibility(View.VISIBLE);
                lvschdview.setAdapter(schdadapter);

            }

        } catch (Exception e) {
            e.getCause();
            e.getCause().toString();
        }
    }

    public void fillsmartplaylistsubcat(String mMessage) {
        try {
            arrsubsmartplaylist.clear();
            JSONArray jsonArray = new JSONArray(mMessage);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String playlistName = jsonObject.getString("splPlaylistName");
                String playlistId = jsonObject.getString("splPlaylistId");
                SubSmartPlaylist model = new SubSmartPlaylist();
                model.setsplPlaylist_Name(playlistName);
                model.setsplPlaylist_Id(playlistId);
                arrsubsmartplaylist.add(model);

            }
            fillPreListCatAfterGridList();
        } catch (Exception e) {
            e.getCause();
        }

    }

    public void resendlicensekey() {
        try {
            JSONObject jsonObject = new JSONObject();

            jsonObject.put("CompanyName", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.Registeremail));
            jsonObject.put("RegsiterEmail", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.Username));
            new OkHttpUtil(HomeActivity.this, Constants.Resendkey, jsonObject.toString(), HomeActivity.this, false, Constants.Resendkey_TAG).callRequest();

        } catch (Exception e) {
            e.getCause();
        }
    }

    public void sendpaymentdetailsrenew() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("ClientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            jsonObject.put("Currency", selCurrency);
            jsonObject.put("cardNo", edtxtcvv.getText().toString());
            jsonObject.put("cVV", edtxtcvv.getText().toString());
            jsonObject.put("month", monthtosend);
            jsonObject.put("year", yeartosend);
            new OkHttpUtil(HomeActivity.this, Constants.RenewLicense, jsonObject.toString(), HomeActivity.this, false, Constants.RENEW_TAG).callRequest();

        } catch (Exception e) {
            e.getCause();
        }
    }

    private void sort(ArrayList<Songs> songsArrayList) {
        try {
            Collections.sort(songsArrayList, (songs, t1) -> {

                long song1 = songs.getSerialNo();
                long song2 = t1.getSerialNo();

                return Long.compare(song1, song2);
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sortAlphabetically(ArrayList<Songs> songsArrayList) {

        try {

            Collections.sort(songsArrayList, (songs, t1) -> {

                String song1 = songs.getTitle();
                String song2 = t1.getTitle();

                return song1.compareToIgnoreCase(song2);
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent resultData) {

        super.onActivityResult(requestCode, resultCode, resultData);
        if (resultCode != RESULT_OK) return;

        if (requestCode == 43) {

            Uri treeUri = resultData.getData();

            String path = FileUtil.getFullPathFromTreeUri(treeUri, HomeActivity.this);

            if (path != null) {

                File sourceDirectory = new File(path);

                if (sourceDirectory != null) {

                    AlenkaMedia.globalDocumentFile = sourceDirectory;

                    if (!AlenkaMedia.getInstance().isDownloadServiceRunning) {

                        startService(new Intent(this, DownloadService.class).putExtra(Constants.TAG_START_DOWNLOAD_SERVICE, treeUri.toString()));
                        doBindService();
                    }
                }
            }
        }
    }

    private void updateDownloadedSongsStatusOnServer() {

        //ArrayList<Songs> totalSongsThatAreDownloaded = new PlaylistManager(HomeActivity.this,null).getAllDownloadedSongs();

        int totalSongs = new PlaylistManager(HomeActivity.this, null).getTotalDownloadedSongs();

        if (totalSongs >= 0) {

            PlayerStatusManager playerStatusManager = new PlayerStatusManager(HomeActivity.this);
            playerStatusManager.songsDownloaded = "" + totalSongs;
            playerStatusManager.updateDownloadedSongsCountOnServer();
            //txtDownload.setText("Songs Downloaded= "+totalSongs);

        }
    }

    private void checkForUpdateData() {

        boolean shouldUpdateData = AlenkaMedia.getInstance().isUpdateInProgress;

        if (!shouldUpdateData)
            new PlaylistManager(HomeActivity.this, playlistLoaderListener).checkUpdatedPlaylistData();
    }

    private void restartPlayer() {

        AlenkaMedia.playlistStatus = -12;
        AlenkaMedia.currentPlaylistId = "";
        startActivity(new Intent(HomeActivity.this, Splash_Activity.class));
        HomeActivity.this.finish();
    }

    public void playPause() {
        Handler handler = new Handler(HomeActivity.this.getMainLooper());
        handler.post(() -> {

            if (buttchk == 1) {
                getSongsForPlaylist(arrPlaylists.get(0));
                lvSongs.setVisibility(View.VISIBLE);
                txtSongTitle.setVisibility(View.VISIBLE);
                txtSongArtist.setVisibility(View.VISIBLE);
                NextxtSongTitle.setVisibility(View.VISIBLE);
                NexttxtSongArtist.setVisibility(View.VISIBLE);
                buttchk = 0;
            }

            if (videoView.isPlaying()) {
                videoView.pause();
                // btnplay.setVisibility(View.VISIBLE);
                // btnPlayPause.setVisibility(View.INVISIBLE);

                if (fadingMediaPlayer != null && fadingMediaPlayer.isFadingMediaPlaying()) {
                    fadingMediaPlayer.pause();
                }
                SelectionMiniPlayerPlay();
                btnPlayPause.setSelected(true); //Shows play button

                if (alarm != null) {
                    alarm.pausePlaylistWatcher();
                }
            } else {
                videoView.start();

                if (fadingMediaPlayer != null && !fadingMediaPlayer.isFadingMediaPlaying()) {
                    fadingMediaPlayer.resume();
                }

                btnPlayPause.setSelected(false);
                SelectionMiniPlayerPause();

                if (alarm != null) {
                    alarm.resumePlaylistWatcher();
                }
            }
        });
    }

    @OptIn(markerClass = UnstableApi.class)
    @Override
    public void onClick(View view) {
        switch (view.getId()) {

            case (R.id.playPause): {

                if (buttchk == 1) {
                    getSongsForPlaylist(arrPlaylists.get(0));
                    lvSongs.setVisibility(View.VISIBLE);
                    txtSongTitle.setVisibility(View.VISIBLE);
                    txtSongArtist.setVisibility(View.VISIBLE);
                    NextxtSongTitle.setVisibility(View.VISIBLE);
                    NexttxtSongArtist.setVisibility(View.VISIBLE);
                    buttchk = 0;
                }
                if (videoView.isPlaying()) {

                    videoView.pause();

                    if (fadingMediaPlayer != null && fadingMediaPlayer.isFadingMediaPlaying()) {
                        fadingMediaPlayer.pause();
                    }
                    SelectionMiniPlayerPlay();
                    btnPlayPause.setSelected(true); //Shows play button

                    if (alarm != null) {
                        alarm.pausePlaylistWatcher();
                    }
                } else {
                    videoView.start();

                    if (fadingMediaPlayer != null && !fadingMediaPlayer.isFadingMediaPlaying()) {
                        fadingMediaPlayer.resume();
                    }
                    SelectionMiniPlayerPause();
                    btnPlayPause.setSelected(false);


                    if (alarm != null) {
                        alarm.resumePlaylistWatcher();
                    }
                }

            }
            break;

            case (R.id.volume): {

                if (btnVolume.isSelected()) {
                    videoView.setVolume(1);
                    btnVolume.setSelected(false);

                } else {

                    videoView.setVolume(0);
                    btnVolume.setSelected(true);
                }
            }
            break;

            case (R.id.next): {

                playSong(false);

            }
            break;

            case (R.id.asssignschdbtn): {
                if (Utilities.isConnected()) {
                    getAssignSchdToken();
                    progressschd.startAnimation();
                    progressschd.setVisibility(View.VISIBLE);
                }
            }
            break;


            case (R.id.currentplaylistsongslist): {
                ctrsonglist = 1;
                player_bar.setVisibility(View.INVISIBLE);
                currentplaylistsonglistview.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.renewlicense): {
                accountinfo.setVisibility(View.INVISIBLE);
                FillYear();
                FillMonth();
                FillCurrency();
                renewlicense.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.bkrenewtoaccount): {
                renewlicense.setVisibility(View.INVISIBLE);
                spinnerfrcurrency.setSelection(0);
                spinnerfrYear.setSelection(0);
                spinnerfrMonth.setSelection(0);
                edttxtcardno.setText("");
                edtxtcvv.setText("");
                accountinfo.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.weeklyschedulebackicon): {
                spinnerfrviewschd.setSelection(0);
                weeklyschd.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.playlistbackcontentmenuicon): {
                myplaylist.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.recommendplaylistbackicon): {
                recommendplaylist.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.createschedulebackicon): {
                clearCreateSchdForm();
                createschd.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.addschdicon): {
                showDialogToCreateSchedule();
            }
            break;

            case (R.id.btnCreateSchd): {
                if (Utilities.isConnected()) {
                    getSchName();
                }
            }
            break;

            case (R.id.smrtsonglistbackicon): {
                if (txtassignsmartplaylist.getVisibility() == View.VISIBLE) {
                    smartsongsActivity.setVisibility(View.INVISIBLE);
                    predefinetypeaftergridlist.setVisibility(View.VISIBLE);
                } else {
                    smartsongsActivity.setVisibility(View.INVISIBLE);
                    myplaylist.setVisibility(View.VISIBLE);
                }
            }
            break;

            case (R.id.txttagssearch): {
            }
            break;

            case (R.id.searchtag): {
                if (Utilities.isConnected()) {
                    fillTagRequestDialog();
                }
            }
            break;

            case (R.id.createsplaylistbackicon): {
                createplaylist.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
                clearPlayListForm();
            }
            break;

            case (R.id.advertisementback_icon): {
                advertisement.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.contentmenuicon): {
                currentplaylistsonglistview.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.predefinelistbackicon): {
                predefinetypeaftergridlist.setVisibility(View.INVISIBLE);
                recommendplaylist.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.updateadvtschd): {
                if (Utilities.isConnected()) {
                    UpdateAdsChd(gblchild);
                }
            }
            break;

            case (R.id.prayericon): {
                playersetting.setVisibility(View.INVISIBLE);
                prayer.setVisibility(View.VISIBLE);
                prayerSelector();
                adhanSelector();

                ActivityManager actManager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
                ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
                actManager.getMemoryInfo(memInfo);
                long totalMemory = memInfo.totalMem;
                Log.e("memory", "total size: " + totalMemory);
            }
            break;

            case (R.id.prayerback_icon): {
                prayer.setVisibility(View.INVISIBLE);
                playersetting.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.btpausesearch): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }

            }
            break;

            case (R.id.btpausecm): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }

            }
            break;

            case (R.id.btpauseplayersetting): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }

            }
            break;

            case (R.id.btpausesearchartist): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }

            }
            break;


            case (R.id.btpausesetting): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }
            }
            break;

            case (R.id.btpausemyplaylist): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }
            }
            break;

            case (R.id.btpauseplaylistlist): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }
            }
            break;

            case (R.id.btpausepredefinelistparticular): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }
            }
            break;

            case (R.id.btpauseplaylistgrid): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }
            }
            break;


            case (R.id.btpausecommon): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }
            }
            break;

            case (R.id.btpausesmrtsong): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }
            }
            break;

            case (R.id.contentmenuartist): {
                artistlist.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.addiconplaylist): {
                myplaylist.setVisibility(View.INVISIBLE);
                createplaylist.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.artistbkicon): {
                if (ctrartistlist == 1) {
                    artistlist.setVisibility(View.INVISIBLE);
                    searchSongArtist.setVisibility(View.VISIBLE);
                    lvSearch.setVisibility(View.INVISIBLE);
                    btnsongSearch.setBackgroundColor(Color.TRANSPARENT);
                    segmented.setTintColor(R.color.chip);
                    ctrartistlist = 0;
                } else {
                    artistlist.setVisibility(View.INVISIBLE);
                    contentmenu.setVisibility(View.VISIBLE);
                    ctrartistlist = 0;
                }
            }
            break;

            case (R.id.recommplaylistinlisback_icon): {
                predefineplaylistlistformat.setVisibility(View.INVISIBLE);
                recommendplaylist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.myplaylistcontentmenu): {
                myplaylist.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.myplaylistsearch): {
                myplaylist.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.myplaylistplayer): {
                myplaylist.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.myplaylistsetting): {
                myplaylist.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.recplaylistcontentmenu): {
                recommendplaylist.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.createedtschdbkbackicon): {
                advschedule.setVisibility(View.INVISIBLE);
                advertisement.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.txttelephone): {
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", "123985642251", null));
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
            break;

            case (R.id.registermail): {
                try {
                    Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", txtregisteremail.toString(), null));
                    emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Subject");
                    emailIntent.putExtra(Intent.EXTRA_TEXT, "Body");
                    emailIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(emailIntent);
                } catch (Exception e) {
                    e.getCause().toString();
                }
            }
            break;

            case (R.id.txtwebsite): {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://support@alenkamedia.com"));
                browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(browserIntent);
            }
            break;

            case (R.id.ivOurWebsite): {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://alenkamedia.com/"));
                browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(browserIntent);
            }
            break;

            case (R.id.ivFAQ): {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://alenkamedia.com/faq/"));
                browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(browserIntent);
            }
            break;

            case (R.id.ivTerms): {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://alenkamedia.com/terms-conditions/"));
                browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(browserIntent);
            }
            break;

            case (R.id.recplaylistsearch): {
                recommendplaylist.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.recplaylistsetting): {
                recommendplaylist.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.homecontentmenu): {
                player_bar.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.homesearch): {
                player_bar.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.homesetting): {
                player_bar.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.recmyplaylistinlistviewcontentmenu): {
                predefineplaylistlistformat.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.recmyplaylistinlistviewsearch): {
                predefineplaylistlistformat.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.recmyplaylistinlistviewsetting): {
                predefineplaylistlistformat.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.advtcontentmenu): {
                advertisement.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.advtsearch): {
                advertisement.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.advtsetting): {
                advertisement.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.playersettingcontentmenu): {
                playersetting.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.playersettingsearch): {
                playersetting.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);

            }
            break;
            case (R.id.playersettingsetting): {
                playersetting.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.recmylistcontentmenu): {
                predefinetypeaftergridlist.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.recmylistsearch): {
                predefinetypeaftergridlist.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.recmylistsetting): {
                predefinetypeaftergridlist.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.settingscm): {
                settings.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.advtplayerscreen): {
                advertisement.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.recmylistplayer): {
                predefinetypeaftergridlist.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.assignviewschd): {
                showDialogToPlayAnySongFromDialog();
            }
            break;

            case (R.id.playerscreeniconSrch): {
                searchSongArtist.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.playericon): {
                currentplaylistsonglistview.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.recplaylistplayerscreen): {
                recommendplaylist.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.recmyplaylistinlistviewplayer): {
                predefineplaylistlistformat.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.doneprayer): {
                if (startmusicafterstop.getVisibility() == View.GONE) {
                    if (!customcounterprymin.equals("")) {
                        timerStartMusic = customcounterprymin;
                    }
                } else {
                    if (!chipfrmusicstoptime.equals("")) {
                        timerStartMusic = chipfrmusicstoptime.substring(0, chipfrmusicstoptime.lastIndexOf(" "));
                    }
                }
                UpdateTimeForPrayerSettings();
            }
            break;

            case (R.id.contentmenuplayerscreen): {
                artistlist.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.settingplayerscr): {
                settings.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.playersettingplayerscr): {
                playersetting.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.playersmrtsong): {
                player_bar.setVisibility(View.VISIBLE);
                smartsongsActivity.setVisibility(View.INVISIBLE);
            }
            break;

            case (R.id.contentmenusmrtsong): {

                contentmenu.setVisibility(View.VISIBLE);
                smartsongsActivity.setVisibility(View.INVISIBLE);
            }
            break;

            case (R.id.searchimagesmrtsong): {
                searchSongArtist.setVisibility(View.VISIBLE);
                smartsongsActivity.setVisibility(View.INVISIBLE);
            }
            break;

            case (R.id.settingimagesmrtsong): {
                settings.setVisibility(View.VISIBLE);
                smartsongsActivity.setVisibility(View.INVISIBLE);
            }
            break;

            case (R.id.contentmenuplayer): {
                contentmenu.setVisibility(View.INVISIBLE);
                player_bar.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.settingssearch): {
                settings.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.Searchartist): {
                artistlist.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.Settingartist): {
                artistlist.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.songlistbackicon): {
                if (ctrsonglist == 1) {
                    songsActivity.setVisibility(View.INVISIBLE);
                    player_bar.setVisibility(View.VISIBLE);
                    ctrsonglist = 0;
                } else {
                    songsActivity.setVisibility(View.INVISIBLE);
                    contentmenu.setVisibility(View.VISIBLE);
                    ctrsonglist = 0;
                }
            }
            break;

            case (R.id.settingimageicon): {
                currentplaylistsonglistview.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.contentmenubackicon): {
                contentmenu.setVisibility(View.INVISIBLE);
                songsActivity.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.contentmenuiconSrch): {
                searchSongArtist.setVisibility(View.INVISIBLE);
                contentmenu.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.settingSrch): {
                searchSongArtist.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);

            }
            break;

            case (R.id.settingsbackicon): {
                settings.setVisibility(View.INVISIBLE);
                songsActivity.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.updatemodify): {
                if (Utilities.isConnected()) getModifyPlayListSettings();
            }
            break;

            case (R.id.stop): {
                videoView.stop();
                lvSongs.setVisibility(View.GONE);
                txtSongTitle.setVisibility(View.GONE);
                txtSongArtist.setVisibility(View.GONE);
                btnPlayPause.setSelected(true);
                seekBar.setProgress(0);
                NextxtSongTitle.setVisibility(View.GONE);
                NexttxtSongArtist.setVisibility(View.GONE);
                txtCurrentDuration.setText("00:00");
                txtTotalDuration.setText("00:00");
                buttchk = 1;
            }
            break;

            case (R.id.helpimg): {
                // help();
                // pickerDialog.dismiss();
            }
            break;

            case (R.id.btnaddtoplaylist): {
                if (Utilities.isConnected()) {
                    AddSongsToPlayList();
                }
            }
            break;

            case (R.id.saveschd): {
                if (Utilities.isConnected()) {
                    saveSchedule();
                }
            }
            break;

            case (R.id.resetschd): {
                clearCreateSchdForm();
            }
            break;

            case (R.id.dialogenddate): {
                cntrchkdialogcal = 2;
                endtimeadvdate = "";
                dialogForCalendar(txtdialogenddate);
            }
            break;

            case (R.id.dialogstrdate): {
                cntrchkdialogcal = 1;
                strtimeadvdate = "";
                dialogForCalendar(txtdialogstrdate);
            }
            break;

            case (R.id.dialogstrTime): {
                cntrchkdialog = 1;
                strtimeplaylist = "";
                dialogForTime(txtdialogstrtime);
            }
            break;

            case (R.id.dialogtimeadv): {
                cntrchkdialog = 3;
                strtimeadv = "";
                dialogForTime(txtdialogstrtimeadv);
            }
            break;

            case R.id.dialogendTime: {
                cntrchkdialog = 2;
                endtimeplaylist = "";
                dialogForTime(txtdialogendtime);

            }
            break;

            case (R.id.dialogstrTimemodify): {
                cntrchkdialog = 4;
                strtimeplaylistmodify = "";
                dialogForTime(txtsrttimemodify);
            }
            break;

            case (R.id.dialogendTimemodify): {
                cntrchkdialog = 5;
                endtimeplaylistmodify = "";
                dialogForTime(txtendtimemodify);
            }
            break;

            case (R.id.btnPlayNow): {
                TextView button = (TextView) view;
                Integer tag = (Integer) button.getTag();
                if (songsActivity.getVisibility() == View.VISIBLE) {
                    playSelectedSong(tag);
                    songsActivity.setVisibility(View.INVISIBLE);
                    player_bar.setVisibility(View.VISIBLE);
                } else if (smartsongsActivity.getVisibility() == View.VISIBLE) {
                    playSelectedSong(tag);
                    smartsongsActivity.setVisibility(View.INVISIBLE);
                    player_bar.setVisibility(View.VISIBLE);
                } else {
                    playSelectedSongFromSearch(tag);
                    searchSongArtist.setVisibility(View.INVISIBLE);
                    player_bar.setVisibility(View.VISIBLE);
                }
                pickerDialog.dismiss();
            }
            break;

            case (R.id.btnPlayNext): {
                TextView button = (TextView) view;

                Integer tag = (Integer) button.getTag();

                addSelectedSongToTheQueueToBePlayedNext(tag);

                pickerDialog.dismiss();

            }
            break;

            case (R.id.myaccounticon): {
                settings.setVisibility(View.INVISIBLE);
                setBasicInfo();
                accountinfo.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.accountback): {
                runOnUiThread(() -> {
                    accountinfo.setVisibility(View.INVISIBLE);
                    settings.setVisibility(View.VISIBLE);

                });
            }
            break;

            case (R.id.playersettingsback): {
                playersetting.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.playersettingicon): {
                settings.setVisibility(View.INVISIBLE);
                playersetting.setVisibility(View.VISIBLE);
            }
            break;

           /* case (R.id.langsettingicon): {
                playersetting.setVisibility(View.INVISIBLE);
                lngsetting.setVisibility(View.VISIBLE);
                FillLang();
            }
            break;*/

            case (R.id.langsettingsback): {
                lngsetting.setVisibility(View.INVISIBLE);
                playersetting.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.btnYes): {
                Button button = (Button) view;
                Integer tag = (Integer) button.getTag();
                if (lvSongs.getVisibility() == View.VISIBLE) {
                    deleteSelectedSong(tag);
                } else {
                    deleteSelectedSongSearch(tag);
                }
                pickerDialog.dismiss();
            }
            break;

            case (R.id.addicongrid): {
                recommendplaylist.setVisibility(View.INVISIBLE);
                predefineplaylistlistformat.setVisibility(View.VISIBLE);
                displayRecommendPlayListForList();
            }
            break;

            case (R.id.addicongridlist): {
                predefineplaylistlistformat.setVisibility(View.INVISIBLE);
                recommendplaylist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.searchimageicon): {
                songsActivity.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.searchimageicononContentmenu): {
                contentmenu.setVisibility(View.INVISIBLE);
                searchSongArtist.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.settingimageicononContentmenu): {
                contentmenu.setVisibility(View.INVISIBLE);
                settings.setVisibility(View.VISIBLE);
            }
            break;

            case (R.id.srchSongs): {
                lvSearch.setVisibility(View.VISIBLE);
                btnsongSearch.setBackgroundColor(Color.BLUE);
                btnsongSearch.setTextColor(Color.WHITE);
                String srchquery = edtextSearch.getText().toString();
                searchSong(srchquery);
            }
            break;

            case (R.id.btnSchedule): {
                btnSchedule.setBackground(getResources().getDrawable(R.drawable.schedule_bg));
                btnUnSchedule.setBackground(getResources().getDrawable(R.drawable.unschedule_right_bg));
                advdisp.setVisibility(View.VISIBLE);
                rvUnScheduleads.setVisibility(View.GONE);
                expAdvertisement();
            }
            break;

            case (R.id.btnUnSchedule): {
                btnUnSchedule.setBackground(getResources().getDrawable(R.drawable.schedule_right_bg));
                btnSchedule.setBackground(getResources().getDrawable(R.drawable.unschedule_bg));
                //advdisp.setVisibility(View.GONE);
                rvUnScheduleads.setVisibility(View.VISIBLE);
                unScheduledAds();
            }
            break;

            case (R.id.srchArtist): {
                btnsongSearch.setBackgroundColor(Color.BLUE);
                btnsongSearch.setTextColor(Color.WHITE);
                searchSongArtist.setVisibility(View.INVISIBLE);
                artistlist.setVisibility(View.VISIBLE);
                expArtist.setVisibility(View.VISIBLE);
                ctrartistlist = 1;
                expArtistView();
            }
            break;

            case R.id.btnpaynowrenew: {
                if (Utilities.isConnected()) {
                    sendpaymentdetailsrenew();
                }
            }
            break;

            case (R.id.btpauseadvt): {
                if (videoView.isPlaying()) {
                    videoView.pause();
                    SelectionMiniPlayerPlay();
                } else {
                    videoView.start();
                    SelectionMiniPlayerPause();
                }
            }
            break;

            case (R.id.closeSearchimg): {
                arrSearch.clear();
                edtextSearch.setText("");
                lvSearch.setVisibility(View.INVISIBLE);
                btnsongSearch.setBackgroundColor(Color.TRANSPARENT);
                segmented.setTintColor(R.color.chip);
            }
            break;

            case (R.id.btnCancelplaylist): {
                Button button = (Button) view;
                pickerDialog.dismiss();
            }
            break;

            case (R.id.btnOk): {
                TextView button = (TextView) view;

                Integer tag = (Integer) button.getTag();

                playSelectedPlaylist(tag);

                pickerDialog.dismiss();
            }
            break;

            case (R.id.btnContinue): {
                TextView button = (TextView) view;

                Integer tag = (Integer) button.getTag();

                addSelectedPlaylistToTheQueueToBePlayedNext(tag);

                pickerDialog.dismiss();
            }
            break;

            default:
                break;
        }
    }

    private void playSelectedSong(int index) {
        videoView.setTag(VIDEO_VIEW_TAG);
        currentlyPlayingSongAtIndex = index;
        btnPlayPause.setSelected(false);
        SelectionMiniPlayerPause();
        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            txtSongTitle.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtSongArtist.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleinList.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleinList.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtPreSongArtistinplayList.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtPreSongTitleinplayList.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtSongTitleinplayList.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtsongstitlesmrtsong.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtartisttitlesmrtsong.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtArtistTitleinplayList.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleinplayListGrid.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleinplayListGrid.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleinplayListGridtolist.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleinplayListGridtolist.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleadvt.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleadvt.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitlesearch.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitlesearch.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtArtistTitlesearchartist.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitlesearchartist.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtSongTitlesetting.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitlesetting.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txttitleplayersetting.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtartistplayersetting.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitlecm.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitlecm.setText(arrTotSong.get(currentlyPlayingSongAtIndex).getAr_Name());

            if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());

            } else {
                NextxtSongTitle.setText(arrSongs.get(0).getTitle());
                NexttxtSongArtist.setText(arrSongs.get(0).getAr_Name());
                NexttxtSongTime.setText(arrSongs.get(0).getT_Time());
            }
            Starttag = 2;
            setVideoPath(arrTotSong.get(currentlyPlayingSongAtIndex).getSongPath());
        });
    }

    private void playSelectedSongFromSearch(int index) {

        videoView.setTag(VIDEO_VIEW_TAG);

        currentlyPlayingSongAtIndex = index;

        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            txtSongTitle.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtSongArtist.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleinList.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleinList.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtPreSongArtistinplayList.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtPreSongTitleinplayList.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtsongstitlesmrtsong.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtartisttitlesmrtsong.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleinplayList.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleinplayList.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleinplayListGrid.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleinplayListGrid.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleinplayListGridtolist.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleinplayListGridtolist.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitleadvt.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitleadvt.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitlesearch.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitlesearch.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitlesetting.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitlesetting.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txttitleplayersetting.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtartistplayersetting.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());
            txtSongTitlecm.setText(arrSearch.get(currentlyPlayingSongAtIndex).getTitle());
            txtArtistTitlecm.setText(arrSearch.get(currentlyPlayingSongAtIndex).getAr_Name());

            Starttag = 2;

            setVideoPath(arrSearch.get(currentlyPlayingSongAtIndex).getSongPath());
        });
    }

    public void showDialogForAds(int index) {
        // custom dialog
        pickerDialog = new Dialog(HomeActivity.this);
        pickerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pickerDialog.setContentView(R.layout.custom_alert_dialog);
        pickerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        //dialog.getWindow().setLayout(400,300);

        pickerDialog.setTitle(R.string.alert_dialog_OnplaylistClick_title);

        TextView btnok = (TextView) pickerDialog.findViewById(R.id.btnOk);
        TextView btnContinue = (TextView) pickerDialog.findViewById(R.id.btnContinue);
        TextView btnCancel = (TextView) pickerDialog.findViewById(R.id.btnCancelplaylist);

        btnok.setTag(index);
        btnContinue.setTag(index);

        btnCancel.setOnClickListener(v -> pickerDialog.dismiss());
        btnok.setOnClickListener(view -> {
            playSelectedSongFromAds(index);
            pickerDialog.dismiss();
        });

        btnContinue.setOnClickListener(view -> {
            addSelectedAdsToTheQueueToBePlayedNext(index);
            pickerDialog.dismiss();
        });

        pickerDialog.show();
    }

    private void addSelectedAdsToTheQueueToBePlayedNext(int index) {
        playNextSongIndex = index;
        // listtype = 2;

        NextxtSongTitle.setText(expAdvList.get(index).getAdvtName());
        NexttxtSongArtist.setText(expAdvList.get(index).getPlayingType());

        Utilities.showToast(this, "Ads added to queue.");
    }

    public void playSelectedSongFromAds(int index) {
        videoView.setTag(VIDEO_VIEW_TAG);
        currentlyPlayingSongAtIndex = index;
        btnPlayPause.setSelected(false);
        //   listtype = 2;

        if (fadingMediaPlayer != null && fadingMediaPlayer.isFadingMediaPlaying()) {
            fadingMediaPlayer.pause();
        }
        SelectionMiniPlayerPause();

        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            txtSongTitle.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtSongArtist.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtSongTitleinList.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtArtistTitleinList.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtPreSongArtistinplayList.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtPreSongTitleinplayList.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtsongstitlesmrtsong.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtartisttitlesmrtsong.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtSongTitleinplayList.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtArtistTitleinplayList.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtSongTitleinplayListGrid.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtArtistTitleinplayListGrid.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtSongTitleinplayListGridtolist.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtArtistTitleinplayListGridtolist.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtSongTitleadvt.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtArtistTitleadvt.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtSongTitlesearch.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtArtistTitlesearch.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtSongTitlesetting.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtArtistTitlesetting.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txttitleplayersetting.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtartistplayersetting.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());
            txtSongTitlecm.setText(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtName());
            txtArtistTitlecm.setText(expAdvList.get(currentlyPlayingSongAtIndex).getPlayingType());

            Starttag = 2;
            setVideoPath(expAdvList.get(currentlyPlayingSongAtIndex).getAdvtFilePath());
        });
    }

    public void deleteSelectedSong(final int index) {

        videoView.setTag(VIDEO_VIEW_TAG);

        deletePlayingSongAtIndex = index;
        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            String titleiddel = arrSongs.get(index).getTitle_Id();
            arrSongs.remove(deletePlayingSongAtIndex);
            songAdapter.notifyDataSetChanged();
            MySQLiteHelper sd = new MySQLiteHelper(HomeActivity.this);
            boolean y = sd.InsertData(titleiddel);
        });
    }

    public void deleteSelectedSongsearch(final int index) {

        videoView.setTag(VIDEO_VIEW_TAG);
        deletePlayingSongAtIndex = index;
        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            String titleiddel = arrSongs.get(index).getTitle_Id();
            arrSearch.remove(deletePlayingSongAtIndex);
            searchAdapter.notifyDataSetChanged();
            MySQLiteHelper sd = new MySQLiteHelper(HomeActivity.this);
            boolean y = sd.InsertData(titleiddel);
        });

    }

    public void deleteSelectedSongExpandable(final int index) {

        videoView.setTag(VIDEO_VIEW_TAG);
        deletePlayingSongAtIndex = index;
        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            String titleiddel = arrSongs.get(index).getTitle_Id();
            artistchildList.remove(deletePlayingSongAtIndex);
           // expArtistListAdapter.notifyDataSetChanged();
            MySQLiteHelper sd = new MySQLiteHelper(HomeActivity.this);
            boolean y = sd.InsertData(titleiddel);
        });
    }

    public void deleteSelectedAdvtExpandable(final int index) {

        videoView.setTag(VIDEO_VIEW_TAG);

        deletePlayingAdvttAtIndex = index;
        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            arrAdvertisements.remove(deletePlayingAdvttAtIndex);
            expAdvList.remove(deletePlayingAdvttAtIndex);
           // expadvListAdapter.notifyDataSetChanged();

        });
    }

    private void saveSchedule() {
        try {
            cntrchkdialog = 0;
            JSONObject jsonObject = new JSONObject();
            if (schddayslist.contains("M")) {
                jsonObject.put("Mon", "True");
            } else {
                jsonObject.put("Mon", "False");
            }

            if (schddayslist.contains("Tu")) {
                jsonObject.put("Tue", "True");
            } else {
                jsonObject.put("Tue", "False");
            }

            if (schddayslist.contains("W")) {
                jsonObject.put("Wed", "True");
            } else {
                jsonObject.put("Wed", "False");
            }

            if (schddayslist.contains("Th")) {
                jsonObject.put("Thu", "True");
            } else {
                jsonObject.put("Thu", "False");
            }

            if (schddayslist.contains("F")) {
                jsonObject.put("Fri", "True");
            } else {
                jsonObject.put("Fri", "False");
            }

            if (schddayslist.contains("S")) {
                jsonObject.put("Sat", "True");
            } else {
                jsonObject.put("Sat", "False");
            }

            if (schddayslist.contains("Su")) {
                jsonObject.put("Sun", "True");
            } else {
                jsonObject.put("Sun", "False");
            }
            jsonObject.put("dfclientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            jsonObject.put("scheduleid", selschd);
            jsonObject.put("dtpStartTime", strtimeplaylist);
            jsonObject.put("dtpEndTime", endtimeplaylist);
            jsonObject.put("playlistid", selplaylist);
            new OkHttpUtil(HomeActivity.this, Constants.SavePlaylistSchedule, jsonObject.toString(), HomeActivity.this, false, Constants.SavePlaylistSchedule_TAG).callRequest();
        } catch (Exception e) {
            e.getCause();
        }

    }

    private void fiterschdweek() {
        schddayslist.clear();
        S = findViewById(R.id.S);
        M = findViewById(R.id.M);
        T = findViewById(R.id.T);
        W = findViewById(R.id.W);
        Thur = findViewById(R.id.thur);
        F = findViewById(R.id.F);
        Sat = findViewById(R.id.sat);

        S.setBackgroundResource(R.drawable.compoundbutton);
        M.setBackgroundResource(R.drawable.compoundbutton);
        T.setBackgroundResource(R.drawable.compoundbutton);
        W.setBackgroundResource(R.drawable.compoundbutton);
        Thur.setBackgroundResource(R.drawable.compoundbutton);
        F.setBackgroundResource(R.drawable.compoundbutton);
        Sat.setBackgroundResource(R.drawable.compoundbutton);
        CompoundButton.OnCheckedChangeListener filterChipListener = (buttonView, isChecked) -> {
            if (isChecked) {
                Log.i(TAG, buttonView.getId() + "");
                selDaysSchd = buttonView.getText().toString() + "";
                schddayslist.add(selDaysSchd);
            } else {
                schddayslist.remove(buttonView.getText());
            }
        };
        S.setOnCheckedChangeListener(filterChipListener);
        M.setOnCheckedChangeListener(filterChipListener);
        T.setOnCheckedChangeListener(filterChipListener);
        W.setOnCheckedChangeListener(filterChipListener);
        Thur.setOnCheckedChangeListener(filterChipListener);
        F.setOnCheckedChangeListener(filterChipListener);
        Sat.setOnCheckedChangeListener(filterChipListener);
    }

    private void getNewCreatePlayList() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("dfclientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            new OkHttpUtil(HomeActivity.this, Constants.GetMyPlaylistandSchedule, jsonObject.toString(), HomeActivity.this, false, Constants.GetMyPlaylistSchdule_TAG).callRequest();
        } catch (Exception e) {
            e.getCause();
        }
    }

    private void FillPlayListSpinner(String response) {
        try {
            arrspin.clear();
            arrplaylistkey.clear();
            if (response != null) {
                JSONObject jsonObj = new JSONObject(response);
                JSONArray jsonArray = jsonObj.getJSONArray("lstPlaylist");
                arrspin.add("--Select Playlist--");
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String playlistname = jsonObject.getString("splPlaylistName");
                    String playlistid = jsonObject.getString("splPlaylistId");
                    arrspin.add(playlistname);
                    arrplaylistkey.put(playlistname, playlistid);
                }
                runOnUiThread(() -> {
                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(HomeActivity.this, android.R.layout.simple_spinner_item, arrspin);
                    arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerfrPlaylist.setAdapter(arrayAdapter);
                    spinnerfrPlaylist.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                            selplaylist = "";
                            Object item = adapterView.getItemAtPosition(position);
                            if ((item != null) && (!item.equals("--Select Playlist--"))) {
                                selplaylist = arrplaylistkey.get(item);
                            }
                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                            // TODO Auto-generated method stub
                        }
                    });
                });
            }
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void FillCurrency() {
        selCurrency = "";
        arrcurrency.clear();
        try {
            arrcurrency.add("--Select currency--");
            arrcurrency.add("USD");
            arrcurrency.add("CAD");
            arrcurrency.add("EUR");

            runOnUiThread(() -> {
                ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(HomeActivity.this, android.R.layout.simple_spinner_item, arrcurrency);
                arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerfrcurrency.setAdapter(arrayAdapter);
                spinnerfrcurrency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                        Object item = adapterView.getItemAtPosition(position);
                        if ((item != null) && (!item.equals("--Select currency--"))) {
                            selCurrency = item.toString();
                        }
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> adapterView) {
                        // TODO Auto-generated method stub
                    }
                });

            });

        } catch (Exception e) {
            e.getCause();
        }
    }

    private void FillSchdSpinner(String response) {
        try {
            arrspinschd.clear();
            arrschdkey.clear();
            if (response != null) {
                JSONObject jsonObj = new JSONObject(response);
                JSONArray jsonArray = jsonObj.getJSONArray("lstSchedule");
                arrspinschd.add("--Select Schedule--");
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String schid = jsonObject.getString("ScheduleId");
                    String schname = jsonObject.getString("ScheduleName");
                    arrspinschd.add(schname);
                    arrschdkey.put(schname, schid);

                }
                runOnUiThread(() -> {
                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(HomeActivity.this, android.R.layout.simple_spinner_item, arrspinschd);
                    arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerfrschd.setAdapter(arrayAdapter);
                    if (!schdtext.equals("")) {
                        spinnerfrschd.setSelection(arrspinschd.indexOf(edtxtplaylistcreatenameschd.getText().toString()));
                    }
                    spinnerfrschd.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                            selschd = "";
                            Object item = adapterView.getItemAtPosition(position);
                            if ((item != null) && (!item.equals("--Select Schedule--"))) {
                                selschd = arrschdkey.get(item);
                                ctrselschd = 1;
                                if (Utilities.isConnected()) {
                                    getViewScd();
                                }

                            } else {
                                lvschd.setVisibility(View.INVISIBLE);
                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                            // TODO Auto-generated method stub
                        }
                    });
                });
            }
        } catch (Exception e) {
            e.getCause();
        }

    }

    private void FillSchdSpinnerView(String response) {
        try {
            arrspinschdtoken.clear();
            arrschdkeytoken.clear();
            if (response != null) {
                JSONObject jsonObj = new JSONObject(response);
                JSONArray jsonArray = jsonObj.getJSONArray("lstSchedule");
                arrspinschdtoken.add("--Select Schedule--");
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String schid = jsonObject.getString("ScheduleId");
                    String schname = jsonObject.getString("ScheduleName");
                    arrspinschdtoken.add(schname);
                    arrschdkeytoken.put(schname, schid);

                }
                runOnUiThread(() -> {
                    ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(HomeActivity.this, android.R.layout.simple_spinner_item, arrspinschd);
                    arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinnerfrviewschd.setAdapter(arrayAdapter);
                    spinnerfrviewschd.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                        @Override
                        public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                            selschdview = "";
                            Object item = adapterView.getItemAtPosition(position);
                            if ((item != null) && (!item.equals("--Select Schedule--"))) {
                                selschdview = arrschdkeytoken.get(item);
                                ctrselschd = 0;
                                if (Utilities.isConnected()) {
                                    getViewScd();
                                }
                            } else {
                                lvschdview.setVisibility(View.INVISIBLE);
                            }

                        }

                        @Override
                        public void onNothingSelected(AdapterView<?> adapterView) {
                            // TODO Auto-generated method stub
                        }
                    });
                });
            }
        } catch (Exception e) {
            e.getCause();
        }
    }

    private void FillSchdSpinnerAssignToken(String response) {
        try {
            arrspinschdtoken.clear();
            arrschdkeytoken.clear();
            if (response != null) {
                JSONObject jsonObj = new JSONObject(response);
                JSONArray jsonArray = jsonObj.getJSONArray("lstSchedule");
                arrspinschdtoken.add("--Select Schedule--");
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    String schid = jsonObject.getString("ScheduleId");
                    String schname = jsonObject.getString("ScheduleName");
                    arrspinschdtoken.add(schname);
                    arrschdkeytoken.put(schname, schid);
                }
            }
        } catch (Exception e) {
            e.getCause();
        }
    }

    private void searchSong(String query) {
        arrSearch.clear();
        ArrayList<Songs> searchQue = new MySQLiteHelper(HomeActivity.this).searchDictionaryWords(query);
        arrSearch.addAll(searchQue);
        if (arrSearch.size() > 0) {
            searchAdapter = new SearchAdapter(HomeActivity.this, arrSearch);
            lvSearch.setAdapter(searchAdapter);
        } else {

            searchNotFound();
        }
    }

    private void UpdateTimeForPrayerSettings() {
        try {
            if ((timerStartMusic != "") && (timerStopMusic != "")) {

                SharedPreferenceUtil.setStringPreference(HomeActivity.this, AlenkaMediaPreferences.TurnoffBef, timerStopMusic);
                SharedPreferenceUtil.setStringPreference(HomeActivity.this, AlenkaMediaPreferences.TurnoffFor, timerStartMusic);

                new PlaylistManager(HomeActivity.this, null).getPrayers();
                final Handler mHandler = new Handler();
                mHandler.postDelayed(() -> runOnUiThread(() -> {
                    alarm.setPrayersStartTime();
                    alarm.setPrayersEndTime();
                    HomeActivity.pryStrtCounter = 0;
                    if (Utilities.isConnected()) {
                        UpdatePlySettingsToServer();
                    }
                }), 20000);

            }
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void UpdatePlySettingsToServer() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("tokenid", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            jsonObject.put("BeforeDuration", timerStopMusic);
            jsonObject.put("Duration", timerStartMusic);
            jsonObject.put("isPlayPrayerFile", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.Is_PlayAzan));
            new OkHttpUtil(HomeActivity.this, Constants.UpdatePrayerSchd, jsonObject.toString(), HomeActivity.this, false, Constants.Update_PrySchd_Tag).callRequest();
        } catch (Exception e) {
            e.getCause();
        }
    }

    private void deleteSelectedSongSearch(int index) {

        videoView.setTag(VIDEO_VIEW_TAG);

        deletePlayingSongAtIndex = index;
        Handler mHandler = new Handler(getMainLooper());
        mHandler.post(() -> {
            SharedPreferenceUtil.getStringPreference(HomeActivity.this, "TitleidDelete");
            SharedPreferences prefs = getSharedPreferences("listviewdelete", MODE_PRIVATE);
            String titleIdDel = prefs.getString("TitleidDelete", "Default");
            arrSearch.remove(deletePlayingSongAtIndex);
            searchAdapter.notify();
            MySQLiteHelper sd = new MySQLiteHelper(HomeActivity.this);
            boolean y = sd.InsertData(titleIdDel);
        });
    }

    private void setControlStatesForAdvertisement(boolean shouldEnable) {
        btnPlayPause.setEnabled(shouldEnable);
        btnVolume.setEnabled(shouldEnable);
        lvPlaylist.setEnabled(shouldEnable);
        lvSongs.setEnabled(shouldEnable);
    }

    private void addSelectedSongToTheQueueToBePlayedNext(int index) {
        playNextSongIndex = index;
        if (searchSongArtist.getVisibility() == View.VISIBLE) {
            listtype = 1;
            NextxtSongTitle.setText(arrSearch.get(playNextSongIndex).getTitle());
            NexttxtSongArtist.setText(arrSearch.get(playNextSongIndex).getAr_Name());
            NexttxtSongTime.setText(arrSearch.get(playNextSongIndex).getT_Time());
        } else {
            NextxtSongTitle.setText(arrTotSong.get(playNextSongIndex).getTitle());
            NexttxtSongArtist.setText(arrTotSong.get(playNextSongIndex).getAr_Name());
            NexttxtSongTime.setText(arrTotSong.get(playNextSongIndex).getT_Time());
        }
        Utilities.showToast(this, "Song added to queue.");
    }

    private void addSelectedPlaylistToTheQueueToBePlayedNext(int index) {
        value = 2;
    }

    private void playSelectedPlaylist(int index) {
        Playlist selectedPlaylist;
        if (p == 0) {
            selectedPlaylist = AllPlaylistsDateWise.get(index);
        } else {
            selectedPlaylist = namesListMyPlaylist.get(index);
        }
        currentPlaylist = selectedPlaylist;

        ArrayList<Songs> arrSongsForSelectedPlaylist = new PlaylistManager(HomeActivity.this, null).getSongsForPlaylist(selectedPlaylist.getsplPlaylist_Id());

        final String h = selectedPlaylist.getsplPlaylist_Name();
        Toast.makeText(HomeActivity.this, h, Toast.LENGTH_LONG).show();

        if (arrSongsForSelectedPlaylist != null && arrSongsForSelectedPlaylist.size() > 0) {

            arrSongs.clear();
            arrSongs.addAll(arrSongsForSelectedPlaylist);

            if (selectedPlaylist.getIsSeparatinActive() == 0) {
                sort(arrSongs);
            }

            Handler mHandler = new Handler(getMainLooper());
            mHandler.post(() -> {
                videoView.setTag(VIDEO_VIEW_TAG);
                currentlyPlayingSongAtIndex = 0;

                txtCurrentPlaylist.setText(h);
                txtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleinList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtArtistTitlesearchartist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitlesearchartist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtPreSongArtistinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtPreSongTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtsongstitlesmrtsong.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtartisttitlesmrtsong.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleinplayList.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinplayListGrid.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleinplayListGrid.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleinplayListGridtolist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleinplayListGridtolist.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitleadvt.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitleadvt.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitlesearch.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlesearch.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitlesetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlesetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txttitleplayersetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtartistplayersetting.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());
                txtSongTitlecm.setText(arrSongs.get(currentlyPlayingSongAtIndex).getTitle());
                txtArtistTitlecm.setText(arrSongs.get(currentlyPlayingSongAtIndex).getAr_Name());

                if (arrSongs.size() - 1 > currentlyPlayingSongAtIndex) {
                    NextxtSongTitle.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(currentlyPlayingSongAtIndex + 1).getT_Time());

                } else {
                    NextxtSongTitle.setText(arrSongs.get(0).getTitle());
                    NexttxtSongArtist.setText(arrSongs.get(0).getAr_Name());
                    NexttxtSongTime.setText(arrSongs.get(0).getT_Time());

                }
                Starttag = 2;
                setVideoPath(arrSongs.get(currentlyPlayingSongAtIndex).getSongPath());
            });
        }
    }

    public void DeleteSongsListView(int index) {

        pickerDialog = new Dialog(HomeActivity.this);

        pickerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        pickerDialog.setContentView(R.layout.custom_alert_dialog_deletesongs);

        pickerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        pickerDialog.setTitle(R.string.alert_dialog_OnSongClick_title);

        Button mBtnYes = (Button) pickerDialog.findViewById(R.id.btnYes);

        Button mBtnNo = (Button) pickerDialog.findViewById(R.id.btnNo);

        ImageView btnCancel = (ImageView) pickerDialog.findViewById(R.id.recycleCanceltags);

        mBtnYes.setTag(index);
        mBtnYes.setOnClickListener(HomeActivity.this);
        mBtnNo.setOnClickListener(v -> pickerDialog.dismiss());

        btnCancel.setOnClickListener(v -> pickerDialog.dismiss());

        pickerDialog.show();
    }

    public void searchNotFound() {
        lvSearch.setVisibility(View.INVISIBLE);
        pickerDialog = new Dialog(HomeActivity.this);

        pickerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        pickerDialog.setContentView(R.layout.sustom_alet_dialog_searchnotfound);

        pickerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        pickerDialog.setTitle(R.string.alert_dialog_OnSongClick_title);

        ImageView btnCancel = (ImageView) pickerDialog.findViewById(R.id.helpCancel);

        btnCancel.setOnClickListener(v -> pickerDialog.dismiss());

        pickerDialog.show();
    }

    public void PlaySongFromWeb(String songId) {
        int p = lvSongs.getCount();
        for (int i = 0; i < p; i++) {
            String f = arrSongs.get(i).getTitle_Id();
            if (f.equals(songId)) {
                playNextSongIndex = i;
                playNextSong();
                break;
            }
        }
    }

    public void PlaySongFromWebNext(String songId) {
        int p = lvSongs.getCount();

        for (int i = 0; i < p; i++) {
            String f = arrSongs.get(i).getTitle_Id();
            if (f.equals(songId)) {
                addSelectedSongToTheQueueToBePlayedNext(i);
                break;
            }
        }
    }

    public void PlayListFromWebNow(String playListId) {
        int p = lvPlaylist.getCount();
        for (int i = 0; i < p; i++) {
            String f = "";
            if (f.equals(playListId)) {
                playSelectedPlaylist(i);
                break;
            }
        }
    }

    public void FillMonth() {
        monthtosend = "";
        final ArrayList<String> monthsList = new ArrayList<>();
        monthsList.add("--Select Month--");
        String[] months = new DateFormatSymbols().getMonths();
        for (int i = 0; i < months.length; i++) {
            String month = months[i];
            System.out.println("month = " + month);
            monthsList.add(months[i]);
        }
        runOnUiThread(() -> {
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(HomeActivity.this, android.R.layout.simple_spinner_item, monthsList);
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerfrMonth.setAdapter(arrayAdapter);
            spinnerfrMonth.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                    Object item = adapterView.getItemAtPosition(position);
                    if ((item != null) && !item.equals("--Select Month--")) {
                        monthtosend = monthsList.get(position);
                        getMonthId(monthtosend);
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                    // TODO Auto-generated method stub

                }
            });

        });
    }

    public int getMonthId(String monthToSend) {
        int monthid = 0;
        if (monthToSend.equals("January")) {
            monthid = 1;
            return monthid;
        }
        if (monthToSend.equals("February")) {
            monthid = 2;
            return monthid;
        }
        if (monthToSend.equals("March")) {
            monthid = 3;
            return monthid;
        }
        if (monthToSend.equals("April")) {
            monthid = 4;
            return monthid;
        }
        if (monthToSend.equals("May")) {
            monthid = 5;
            return monthid;
        }
        if (monthToSend.equals("June")) {
            monthid = 6;
            return monthid;
        }
        if (monthToSend.equals("July")) {
            monthid = 7;
        }
        if (monthToSend.equals("August")) {
            monthid = 8;
            return monthid;
        }
        if (monthToSend.equals("September")) {
            monthid = 9;
        }
        if (monthToSend.equals("October")) {
            monthid = 10;
            return monthid;
        }
        if (monthToSend.equals("November")) {
            monthid = 11;
            return monthid;
        }
        if (monthToSend.equals("December")) {
            monthid = 12;
            return monthid;
        }
        return monthid;
    }

    public void FillYear() {
        yeartosend = "";
        final ArrayList<String> yearList = new ArrayList<String>();
        yearList.add("--Select Year--");
        for (int i = 2020; i < 2040; i++) {
            yearList.add(Integer.toString(i));
        }
        runOnUiThread(() -> {
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(HomeActivity.this, android.R.layout.simple_spinner_item, yearList);
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerfrYear.setAdapter(arrayAdapter);
            spinnerfrYear.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {

                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                    Object item = adapterView.getItemAtPosition(position);
                    if ((item != null) && !item.equals("--Select Year--")) {
                        yeartosend = yearList.get(position);
                    }

                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                    // TODO Auto-generated method stub

                }
            });
        });
    }

    public void PlayListFromWebNext(String playListId) {
        int p = lvPlaylist.getCount();
        for (int i = 0; i < p; i++) {
            String f = "";
            if (f.equals(playListId)) {
                addSelectedPlaylistToTheQueueToBePlayedNext(i);
                break;
            }
        }
    }

    public void stopWeb() {
        try {
            Handler handler = new Handler(HomeActivity.this.getMainLooper());
            handler.post(() -> {
                Log.d(TAG, "Harjot ");
                videoView.stop();
                buttchk = 1;
                lvSongs.setVisibility(View.GONE);
                txtSongTitle.setVisibility(View.GONE);
                txtSongArtist.setVisibility(View.GONE);
                NextxtSongTitle.setVisibility(View.GONE);
                NexttxtSongArtist.setVisibility(View.GONE);
                txtCurrentDuration.setText("00:00");
                txtTotalDuration.setText("00:00");
            });
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void showDialogToPlayAnySongFromExpand(int gp, int chd) {
        Object child = expArtistListAdapter.getGroup(gp);
        String k = expArtistcollection.get(child).get(chd).getSongPath();
        if(!k.equals("")) {
            txtSongTitle.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtSongArtist.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtSongTitleinList.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtArtistTitleinList.setText(artistchildList.get(chd).getAr_Name());
            txtPreSongArtistinplayList.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtPreSongTitleinplayList.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtsongstitlesmrtsong.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtartisttitlesmrtsong.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtSongTitleinplayList.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtArtistTitleinplayList.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtSongTitleinplayListGrid.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtArtistTitleinplayListGrid.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtSongTitleinplayListGridtolist.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtArtistTitleinplayListGridtolist.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtSongTitleadvt.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtArtistTitleadvt.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtSongTitlesearch.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtArtistTitlesearch.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtSongTitlesetting.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtArtistTitlesetting.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txttitleplayersetting.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtartistplayersetting.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            txtSongTitlecm.setText(expArtistcollection.get(child).get(chd).getTitle());
            txtArtistTitlecm.setText(expArtistcollection.get(child).get(chd).getAr_Name());
            setVideoPath(k);
        }

    }

    public void showDialogToCreateSchedule() {
        pickerDialogschd = new Dialog(HomeActivity.this);
        pickerDialogschd.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pickerDialogschd.setContentView(R.layout.custom_alert_dialog_playlist_song);
        pickerDialogschd.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        TextView btncreateschd = (TextView) pickerDialogschd.findViewById(R.id.btnCreateSchd);
        edtxtplaylistcreatenameschd = (EditText) pickerDialogschd.findViewById(R.id.playlistcreatenameschd);
        TextView btnCancel = (TextView) pickerDialogschd.findViewById(R.id.btnCancel1);
        btncreateschd.setOnClickListener(HomeActivity.this);
        btnCancel.setOnClickListener(v -> pickerDialogschd.dismiss());
        pickerDialogschd.show();
    }

    public void showDialogToPlayAnySong(int index) {
        pickerDialog = new Dialog(HomeActivity.this);

        pickerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        pickerDialog.setContentView(R.layout.custom_alert_dialog_toplaysong);

        pickerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));

        pickerDialog.setTitle(R.string.alert_dialog_OnSongClick_title);

        TextView btnPlayNow = (TextView) pickerDialog.findViewById(R.id.btnPlayNow);

        TextView btnPlayNext = (TextView) pickerDialog.findViewById(R.id.btnPlayNext);

        TextView btnCancel = (TextView) pickerDialog.findViewById(R.id.btnCancel);

        btnPlayNow.setOnClickListener(HomeActivity.this);
        btnPlayNow.setTag(index);

        btnPlayNext.setOnClickListener(HomeActivity.this);
        btnPlayNext.setTag(index);

        btnCancel.setOnClickListener(v -> pickerDialog.dismiss());

        pickerDialog.show();
    }

    public void dialogForCalendar(final TextView DisplayCalendar) {
        try {
            pickerDialogCal = new Dialog(HomeActivity.this);
            pickerDialogCal.requestWindowFeature(Window.FEATURE_NO_TITLE);
            pickerDialogCal.setContentView(R.layout.custom_alert_dialog_help);
            pickerDialogCal.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
            ImageButton btnCancel = (ImageButton) pickerDialogCal.findViewById(R.id.btnCancelcalendar);
            CalendarView mCalendarView;
            mCalendarView = (CalendarView) pickerDialogCal.findViewById(R.id.calendarView);
            mCalendarView.setOnDateChangeListener((CalendarView, year, month, dayOfMonth) -> {
                NumberFormat f = new DecimalFormat("00");
                //String date = f.format(dayOfMonth) + "/" + f.format(month+1) + "/" + year;
                String date1 = f.format(month + 1) + "/" + f.format(dayOfMonth) + "/" + year;
                if (cntrchkdialogcal == 1) {
                    DisplayCalendar.setText(date1);
                    strtimeadvdate = DisplayCalendar.getText().toString();
                    pickerDialogCal.dismiss();
                }
                if (cntrchkdialogcal == 2) {
                    DisplayCalendar.setText(date1);
                    endtimeadvdate = DisplayCalendar.getText().toString();
                    pickerDialogCal.dismiss();
                }

            });
            btnCancel.setOnClickListener(v -> pickerDialogCal.dismiss());
            pickerDialogCal.show();
        } catch (Exception e) {
            e.getCause();
        }

    }

    public void dialogForTime(final TextView DisplayTime) {
        pickerDialogtime = new Dialog(HomeActivity.this);
        pickerDialogtime.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pickerDialogtime.setContentView(R.layout.custom_dialog_time);
        pickerDialogtime.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        pickerDialogtime.setTitle(R.string.alert_dialog_time);
        ImageButton btnCancel = (ImageButton) pickerDialogtime.findViewById(R.id.btnCanceltimer);
        TextView getTime = (TextView) pickerDialogtime.findViewById(R.id.txtgettime);
        getTime.setOnClickListener(v -> {
            int hour, minute;
            String am_pm;
            if (Build.VERSION.SDK_INT >= 23) {
                hour = ((TimePicker) pickerDialogtime.findViewById(R.id.timePickerfrschd)).getHour();
                minute = ((TimePicker) pickerDialogtime.findViewById(R.id.timePickerfrschd)).getMinute();
            } else {
                hour = ((TimePicker) pickerDialogtime.findViewById(R.id.timePickerfrschd)).getCurrentHour();
                minute = ((TimePicker) pickerDialogtime.findViewById(R.id.timePickerfrschd)).getCurrentMinute();
            }

            if (hour > 12) {
                am_pm = "PM";
                hour = hour - 12;
            } else {
                am_pm = "AM";
            }
            NumberFormat f = new DecimalFormat("00");
            DisplayTime.setText("" + f.format(hour) + ":" + f.format(minute) + " " + am_pm);
            if (cntrchkdialog == 1) {
                strtimeplaylist = DisplayTime.getText().toString();
            }
            if (cntrchkdialog == 2) {
                endtimeplaylist = DisplayTime.getText().toString();
            }
            if (cntrchkdialog == 3) {
                DisplayTime.setText("" + f.format(hour) + ":" + f.format(minute));
                strtimeadv = DisplayTime.getText().toString();
            }

            if (cntrchkdialog == 4) {
                strtimeplaylistmodify = DisplayTime.getText().toString();

            }
            if (cntrchkdialog == 5) {
                endtimeplaylistmodify = DisplayTime.getText().toString();

            }
            pickerDialogtime.dismiss();
        });

        btnCancel.setOnClickListener(v -> pickerDialogtime.dismiss());
        pickerDialogtime.show();
    }

    public void showDialogToPlayAnySongFromDialog() {
        pickerDialogassgnschd = new Dialog(HomeActivity.this);
        pickerDialogassgnschd.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pickerDialogassgnschd.setContentView(R.layout.custom_alert_dialog_tplaysong_dialog);
        pickerDialogassgnschd.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        spinnerfrassignschd = (Spinner) pickerDialogassgnschd.findViewById(R.id.dropdownschdasssign);
        Button btnassignschdtokn = (Button) pickerDialogassgnschd.findViewById(R.id.asssignschdbtn);
        progressschd = (CircularProgressView) pickerDialogassgnschd.findViewById(R.id.progressviewassignschd);
        runOnUiThread(() -> {
            ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(HomeActivity.this, android.R.layout.simple_spinner_item, arrspinschd);
            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerfrassignschd.setAdapter(arrayAdapter);
            spinnerfrassignschd.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {
                    selschdtoken = "";
                    Object item = adapterView.getItemAtPosition(position);
                    if ((item != null) && (!item.equals("--Select Schedule--"))) {
                        selschdtoken = arrschdkeytoken.get(item);
                    }

                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {
                    // TODO Auto-generated method stub
                }
            });
        });


        btnassignschdtokn.setOnClickListener(this);


        pickerDialogassgnschd.show();
    }

    public void getAssignSchdToken() {
        try {

            tokenassignschd = 1;
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("ScheduleId", selschdtoken);
            jsonObject.put("TokenId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            jsonObject.put("ClientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            new OkHttpUtil(HomeActivity.this, Constants.GetAssignSchdToken, jsonObject.toString(), HomeActivity.this, false, Constants.GetAssignSchdToken_TAG).callRequest();

        } catch (Exception e) {
            e.getCause();
        }
    }

    public void startDownloadingManualPlayList(int position) {
        getSmrtSngs = 1;
        if (Utilities.isConnected()) {
            getTitlesFrView(position);
        }
    }

    public void showDialogToPlayAnyPlaylist(int index) {
        // custom dialog
        pickerDialog = new Dialog(HomeActivity.this);
        pickerDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        pickerDialog.setContentView(R.layout.custom_alert_dialog);
        pickerDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        //dialog.getWindow().setLayout(400,300);

        pickerDialog.setTitle(R.string.alert_dialog_OnplaylistClick_title);

        TextView btnok = (TextView) pickerDialog.findViewById(R.id.btnOk);
        TextView btnContinue = (TextView) pickerDialog.findViewById(R.id.btnContinue);
        TextView btnCancel = (TextView) pickerDialog.findViewById(R.id.btnCancelplaylist);

        btnok.setTag(index);
        btnContinue.setTag(index);

        btnCancel.setOnClickListener(v -> pickerDialog.dismiss());
        btnok.setOnClickListener(this);

        btnContinue.setOnClickListener(this);
        pickerDialog.show();
    }

    public void getSmartPlayList() {
        try {
            String url = Constants.SERVER + "GetVenueType";

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).header("Accept", "application/json").header("Content-Type", "application/json").build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    String mMessage = e.getMessage();
                    Log.w("failure Response", mMessage);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {

                    String mMessage = response.body().string();
                    Log.e(TAG, mMessage);
                    if (response != null) {
                        getContentSmartPlayList(mMessage);
                    }
                }
            });
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void getApkver() {
        try {
            String url = "https://api.alenkamedia.com/andriodUpdate.json";

            OkHttpClient client = new OkHttpClient();
            Request request = new Request.Builder().url(url).header("Accept", "application/json").header("Content-Type", "application/json").build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    String mMessage = e.getMessage();
                    Log.w("failure Response", mMessage);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {

                    String mMessage = response.body().string();
                    checkverApi(mMessage);
                }
            });
        } catch (Exception e) {
            e.getCause();
        }
    }


    public void resendRequest() {
        try {
            JSONObject json = new JSONObject();
            arrmodifydays.size();
            if (arrmodifydays.contains("M")) {
                json.put("Mon", "True");
            } else {
                json.put("Mon", "False");
            }

            if (arrmodifydays.contains("Tu")) {
                json.put("Tue", "True");
            } else {
                json.put("Tue", "False");
            }

            if (arrmodifydays.contains("W")) {
                json.put("Wed", "True");
            } else {
                json.put("Wed", "False");
            }

            if (arrmodifydays.contains("Th")) {
                json.put("Thu", "True");
            } else {
                json.put("Thu", "False");
            }

            if (arrmodifydays.contains("F")) {
                json.put("Fri", "True");
            } else {
                json.put("Fri", "False");
            }

            if (arrmodifydays.contains("S")) {
                json.put("Sat", "True");
            } else {
                json.put("Sat", "False");
            }

            if (arrmodifydays.contains("Su")) {
                json.put("Sun", "True");
            } else {
                json.put("Sun", "False");
            }
            json.put("tokenid", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            json.put("dfClientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            json.put("UpdateType", "Force");
            json.put("schid", selschd);
            json.put("id", arrViewSchd.get(gblposition).getSchid());
            json.put("dtEnd", endtimeplaylistmodify);
            json.put("dtStart", strtimeplaylistmodify);

            Log.e(TAG, "json" + json);

            new OkHttpUtil(HomeActivity.this, Constants.UpdateViewSchd, json.toString(), HomeActivity.this, false,
                    Constants.Update_ViewSchd_Tag).callRequest();
        } catch (Exception e) {
            e.getCause();
            e.getCause().toString();
        }
    }

    public void getModifyPlayListSettings() {
        try {

            JSONObject json = new JSONObject();
            arrmodifydays.size();
            json.put("Mon", arrmodifydays.contains("M"));

            json.put("Tue", arrmodifydays.contains("Tu"));

            json.put("Wed", arrmodifydays.contains("W"));

            json.put("Thu", arrmodifydays.contains("Th"));

            json.put("Fri", arrmodifydays.contains("F"));

            json.put("Sat", arrmodifydays.contains("S"));

            json.put("Sun", arrmodifydays.contains("Su"));
            json.put("tokenid", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            json.put("dfClientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            json.put("UpdateType", "Normal");
            json.put("schid", selschd);
            json.put("pType", "12");
            json.put("id", arrViewSchd.get(gblposition).getSchid());
            json.put("dtEnd", endtimeplaylistmodify);
            json.put("dtStart", strtimeplaylistmodify);
            Log.e(TAG, "json" + json);

            new OkHttpUtil(HomeActivity.this, Constants.UpdateViewSchd, json.toString(), HomeActivity.this, false,
                    Constants.Update_ViewSchd_Tag).callRequest();
        } catch (Exception e) {
            e.getCause();
            e.getCause().toString();
        }
    }

    public void getContentSmartPlayList(String mMessage) {
        try {
            JSONArray jsonArray = new JSONArray(mMessage);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                String playlistName = jsonObject.getString("VenueName");
                String playlistId = jsonObject.getString("VenueId");
                SmartPlaylist model = new SmartPlaylist();
                model.setsplPlaylist_Name(playlistName);
                model.setsplPlaylist_Id(playlistId);
                arrsmartplaylist.add(model);

            }
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void disPlayerCommendPlayListForGrid() {
        PlaylistGridAdapter gridPlaylistAdapter = new PlaylistGridAdapter(HomeActivity.this, arrsmartplaylist);
        playlistGrid.setAdapter(gridPlaylistAdapter);
        playlistGrid.setOnItemClickListener((parent, view, position, id) -> {
            String txtPre = arrsmartplaylist.get(position).getsplPlaylist_Name();
            txtpredefineplaylistaftergridlist.setText(txtPre);
            recommendplaylist.setVisibility(View.INVISIBLE);
            predefinetypeaftergridlist.setVisibility(View.VISIBLE);
            if (Utilities.isConnected()) {
                getPlayListUnderVenue(position);
            }
        });
    }

    public void fillPreListCatAfterGridList() {

        PlaylistlistAdapter listPlayListAdapter = new PlaylistlistAdapter(HomeActivity.this, R.layout.smartplaylistlistitem, arrsubsmartplaylist);
        lvSmartPlaylist.setAdapter(listPlayListAdapter);
        lvSmartPlaylist.setOnItemClickListener((parent, view, position, id) -> {

            if (Utilities.isConnected()) {
                DisplaySmartPlayList(position);
            }
        });
    }

    public void sendSmartPlayListToServer(int position) {
        try {

            JSONObject json = new JSONObject();
            json.put("SmartPlaylistId", arrsubsmartplaylist.get(position).getsplPlaylist_Id());
            json.put("PlaylistName", arrsubsmartplaylist.get(position).getsplPlaylist_Name());
            json.put("TokenId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            json.put("dfclientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            Log.e(TAG, "json" + json);

            new OkHttpUtil(HomeActivity.this, Constants.Send_SMRT_PLAY_LIST, json.toString(), HomeActivity.this, false, Constants.Send_SMRT_PLAY_LIST_Tag).callRequest();
        } catch (Exception e) {
            e.getCause();
            e.getCause().toString();
        }
    }

    public void getPlayListUnderVenue(int position) {
        try {
            JSONObject json = new JSONObject();
            json.put("VenueId", arrsmartplaylist.get(position).getsplPlaylist_Id());
            Log.e(TAG, "json" + json);

            new OkHttpUtil(HomeActivity.this, Constants.GetSmartPlaylist, json.toString(), HomeActivity.this, false, Constants.GetSmartPlaylist_TAG).callRequest();
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void SelectionMiniPlayerPlay() {
        btnPlayPause.setSelected(true);
        btpausecm.setSelected(true);
        btnpausesmrtsong.setSelected(true);
        btnpausefooteradvt.setSelected(true);
        btnpauseplayersetting.setSelected(true);
        btnpausefootersearch.setSelected(true);
        btnpauseartistsearch.setSelected(true);
        btnpausefootersetting.setSelected(true);
        btnpausemyplaylist.setSelected(true);
        btnpausefooterplaylistgridlist.setSelected(true);
        btnpausefooterplaylistgridlistpar.setSelected(true);
        btnpausefooterrecplaylist.setSelected(true);
        btnpausefootersong.setSelected(true);

    }

    public void SelectionMiniPlayerPause() {
        btnPlayPause.setSelected(false);
        btnpauseplayersetting.setSelected(false);
        btpausecm.setSelected(false);
        btnpausesmrtsong.setSelected(false);
        btnpausefooteradvt.setSelected(false);
        btnpausefootersearch.setSelected(false);
        btnpauseartistsearch.setSelected(false);
        btnpausefootersetting.setSelected(false);
        btnpausemyplaylist.setSelected(false);
        btnpausefooterplaylistgridlist.setSelected(false);
        btnpausefooterplaylistgridlistpar.setSelected(false);
        btnpausefooterrecplaylist.setSelected(false);
        btnpausefootersong.setSelected(false);
    }

    public void DisplaySmartPlayList(int position) {
        try {
            gblposition = position;
            String smartPlayListId = arrsubsmartplaylist.get(position).getsplPlaylist_Id();
            JSONObject json = new JSONObject();
            json.put("splPlaylistId", smartPlayListId);
            Log.e(TAG, "json" + json);


            new OkHttpUtil(HomeActivity.this, Constants.GET_SMRT_PLAY_LIST_TITLES, json.toString(), HomeActivity.this, false, Constants.GET_SMRT_PLAY_LIST_TITLES_TAG).callRequest();

        } catch (Exception e) {
            e.getCause();
        }
    }

    public void getViewScd() {
        try {

            JSONObject json = new JSONObject();
            if (ctrselschd == 1) {
                json.put("ScheduleId", selschd);
            } else {
                json.put("ScheduleId", selschdview);

            }
            json.put("TokenId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID));
            json.put("ClientId", SharedPreferenceUtil.getStringPreference(HomeActivity.this, AlenkaMediaPreferences.DFCLIENT_ID));
            Log.e(TAG, "json" + json);


            new OkHttpUtil(HomeActivity.this, Constants.Send_ViewSchd, json.toString(), HomeActivity.this, false, Constants.Send_ViewSchd_Tag).callRequest();
        } catch (Exception e) {
            e.getCause().toString();
        }
    }

    public void getTitlesForSmrtPlayList(String response) {
        try {
            txtassignsmartplaylist.setVisibility(View.VISIBLE);
            smartsongsActivity.setVisibility(View.VISIBLE);
            txtplaylistnameuniv.setText(arrsubsmartplaylist.get(gblposition).getsplPlaylist_Name());
            predefinetypeaftergridlist.setVisibility(View.INVISIBLE);
            if (response.equals("[]")) {
                lvSongsSmrt.setVisibility(View.INVISIBLE);
                return;
            }
            JSONArray jsonArray = new JSONArray(response);
            arrsmrttitle.clear();
            if (jsonArray != null && jsonArray.length() > 0) {

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    Songs modal = new Songs();
                    modal.setAlbum_ID(jsonObject.getString("AlbumID"));
                    modal.setArtist_ID(jsonObject.getString("ArtistID"));
                    modal.setTitle(jsonObject.getString("Title"));
                    modal.setTitle_Url(jsonObject.getString("TitleUrl"));
                    modal.setAl_Name(jsonObject.getString("alName"));
                    modal.setIs_Downloaded(0);
                    modal.setAr_Name(jsonObject.getString("arName"));
                    modal.setSpl_PlaylistId(jsonObject.getString("splPlaylistId"));
                    modal.setT_Time(jsonObject.getString("tTime"));
                    modal.setTitle_Id(jsonObject.getString("titleId"));
                    modal.setSerialNo(jsonObject.getLong("srno"));
                    arrsmrttitle.add(modal);
                }

                if (arrsmrttitle.size() > 0) {
                    lvSongsSmrt.setVisibility(View.VISIBLE);
                    sortAlphabetically(arrsmrttitle);
                    smartsongAdapter = new SmartplaylistSongAdapter(HomeActivity.this, arrsmrttitle);
                    lvSongsSmrt.setAdapter(smartsongAdapter);
                    lvSongsSmrt.deferNotifyDataSetChanged();

                } else {
                    lvSongsSmrt.setVisibility(View.INVISIBLE);
                }
            }
        } catch (Exception e) {
            e.getCause();
        }
    }

    PlaylistLoaderListener playlistLoaderListener = new PlaylistLoaderListener() {
        @Override
        public void startedGettingPlaylist() {

            Log.e(TAG, "Started getting playlist");
        }

        @Override
        public void finishedGettingPlaylist() {

            Log.e(TAG, "Finished getting playlist");

            ArrayList<Songs> songs = getSongsToBeDownloaded();
            ArrayList<Advertisements> ads = getAdvertisementsToBeDownloaded();

            /*
            If new songs are present. Start downloading them, else restart the player for playlist time changes sync.
             */
            if (songs != null && songs.size() > 0 || ads != null && ads.size() > 0) {

                if (!AlenkaMedia.getInstance().isDownloadServiceRunning) {
                    startService(new Intent(HomeActivity.this, DownloadService.class).putExtra(Constants.TAG_START_DOWNLOAD_SERVICE, true));
                    doBindService();
                }
            } else {

                PlaylistManager playlistManager = new PlaylistManager(HomeActivity.this, playlistLoaderListener);
                playlistManager.publishTokenForUpdatedData();
            }
        }

        @Override
        public void errorInGettingPlaylist(final Exception e) {
            Utilities.showToast(HomeActivity.this, e.getLocalizedMessage());
        }

        @Override
        public void recordSaved(boolean isSaved) {

        }

        @Override
        public void tokenUpdatedOnServer() {

            AlenkaMedia.getInstance().isUpdateInProgress = false;
        }
    };

    public void getTitlesFromPlayList(String response) {
        try {
            if (getSmrtSngs == 1) {
                if (response.equals("[]")) {
                    Toast.makeText(HomeActivity.this, "No songs present in playlist", Toast.LENGTH_LONG).show();
                    getSmrtSngs = 0;
                    return;
                }
                songsDataSource = new SongsDataSource(HomeActivity.this);
                songsDataSource.open();
                JSONArray jsonArray1 = new JSONArray(response);
                if (jsonArray1 != null && jsonArray1.length() > 0) {

                    for (int i = 0; i < jsonArray1.length(); i++) {
                        JSONObject jsonObject = jsonArray1.getJSONObject(i);
                        Songs modal = new Songs();
                        modal.setAlbum_ID(jsonObject.getString("AlbumID"));
                        modal.setArtist_ID(jsonObject.getString("ArtistID"));
                        modal.setTitle(jsonObject.getString("Title"));
                        modal.setTitle_Url(jsonObject.getString("TitleUrl"));
                        modal.setAl_Name(jsonObject.getString("alName"));
                        String h = jsonObject.getString("arName");
                        if (h.contains("'")) {
                            String p = h.replaceAll("'", "");
                            modal.setAr_Name(p);
                        } else {
                            modal.setAr_Name(jsonObject.getString("arName"));
                        }
                        modal.setSpl_PlaylistId(jsonObject.getString("splPlaylistId"));
                        modal.setT_Time(jsonObject.getString("tTime"));
                        modal.setTitle_Id(jsonObject.getString("titleId"));
                        modal.setSerialNo(jsonObject.getLong("srno"));
                        modal.setIs_Downloaded(0);
                        songsDataSource.checkifSongExist(modal, HomeActivity.this);
                    }
                }
                if (!AlenkaMedia.getInstance().isDownloadServiceRunning) {
                    startService(new Intent(HomeActivity.this, DownloadService.class).putExtra(Constants.TAG_START_DOWNLOAD_SERVICE, true));
                    doBindService();
                } else {
                    Toast.makeText(HomeActivity.this, "Downloading playlist under Queue", Toast.LENGTH_LONG).show();
                }

                getSmrtSngs = 0;
                songsDataSource.close();
            } else {

                txtassignsmartplaylist.setVisibility(View.GONE);
                String k = namesListMyPlaylist.get(gblpositionmy).getsplPlaylist_Name();
                txtplaylistnameuniv.setText(namesListMyPlaylist.get(gblpositionmy).getsplPlaylist_Name());
                smartsongsActivity.setVisibility(View.VISIBLE);
                myplaylist.setVisibility(View.INVISIBLE);
                JSONArray jsonArray = new JSONArray(response);
                if (response.equals("[]")) {
                    lvSongsSmrt.setVisibility(View.INVISIBLE);
                    return;
                }
                arrsmrttitle.clear();
                if (jsonArray != null && jsonArray.length() > 0) {

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject jsonObject = jsonArray.getJSONObject(i);
                        Songs modal = new Songs();
                        modal.setAlbum_ID(jsonObject.getString("AlbumID"));
                        modal.setArtist_ID(jsonObject.getString("ArtistID"));
                        modal.setTitle(jsonObject.getString("Title"));
                        modal.setTitle_Url(jsonObject.getString("TitleUrl"));
                        modal.setAl_Name(jsonObject.getString("alName"));
                        modal.setAr_Name(jsonObject.getString("arName"));
                        modal.setSpl_PlaylistId(jsonObject.getString("splPlaylistId"));
                        modal.setT_Time(jsonObject.getString("tTime"));
                        modal.setTitle_Id(jsonObject.getString("titleId"));
                        modal.setSerialNo(jsonObject.getLong("srno"));
                        modal.setIs_Downloaded(0);

                        arrsmrttitle.add(modal);
                        // songsDataSource.checkifSongExist(modal,HomeActivity.this);
                    }
                    if (arrsmrttitle.size() > 0) {
                        lvSongsSmrt.setVisibility(View.VISIBLE);
                        sortAlphabetically(arrsmrttitle);
                        smartsongAdapter = new SmartplaylistSongAdapter(HomeActivity.this, arrsmrttitle);
                        lvSongsSmrt.setAdapter(smartsongAdapter);
                        lvSongsSmrt.deferNotifyDataSetChanged();

                    } else {
                        lvSongsSmrt.setVisibility(View.INVISIBLE);
                    }
                }
            }
        } catch (Exception e) {
            e.getCause();
        }
    }

    public void displayRecommendPlayListForList() {
        smartplaylistadapter listPlayListAdapter = new smartplaylistadapter(HomeActivity.this, R.layout.playlist_item, arrsmartplaylist);
        lvPlaylistgrid.setAdapter(listPlayListAdapter);
        lvPlaylistgrid.setOnItemClickListener((parent, view, position, id) -> {
            recommendplaylist.setVisibility(View.INVISIBLE);
            predefinetypeaftergridlist.setVisibility(View.VISIBLE);
            String txtpre = arrsmartplaylist.get(position).getsplPlaylist_Name();
            txtpredefineplaylistaftergridlist.setText(txtpre);
            if (Utilities.isConnected()) {
                getPlayListUnderVenue(position);
            }
        });
    }

    class SendDatabaseToServerAsyncTask extends AsyncTask<String, Void, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
        }

        @Override
        protected void onPostExecute(String s) {
            super.onPostExecute(s);
        }

        @Override
        protected String doInBackground(String... strings) {

            String path = HomeActivity.this.getApplicationInfo().dataDir + separator + Constants.ROOT_FOLDER + separator + MySQLiteHelper.DATABASE_NAME;

            if (path != null) {

                File dbFile = new File(path);

                if (dbFile.exists()) {

                    MediaType mediaType = MediaType.parse("multipart/form-data;");

                    String token = SharedPreferenceUtil.getStringPreference(HomeActivity.this, Constants.TOKEN_ID);

                    RequestBody requestBody = new MultipartBody.Builder().setType(MultipartBody.FORM).addFormDataPart("", token + "-" + dbFile.getName(), RequestBody.create(mediaType, dbFile)).build();

                    Request request = new Request.Builder().url("https://api.alenkamedia.com/ReceiveUpload.aspx").post(requestBody).build();

                    OkHttpClient client = new OkHttpClient();

                    client.newCall(request).enqueue(new Callback() {
                        @Override
                        public void onFailure(Call call, IOException e) {
                            e.printStackTrace();
                        }

                        @Override
                        public void onResponse(Call call, Response response) {

                            String responseString = response.body().toString();
                        }
                    });
                }
            }
            return null;
        }
    }

    public void downloadApkFile(Context context, String url, String fileName) {
        try {

            DownloadManager downloadManager = (DownloadManager) context.getSystemService(Context.DOWNLOAD_SERVICE);
            Uri uri = Uri.parse(url);
            DownloadManager.Request request = new DownloadManager.Request(uri);
            request.setTitle("App Update Download")
                    .setDescription("Downloading new APK file...")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "update.apk");


            long downloadId = downloadManager.enqueue(request);

        }
        catch(Exception e)
        {
            e.printStackTrace();
        }

    }

    private BroadcastReceiver onDownloadComplete = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            long downloadId = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
            installApk(context, "update.apk"); // Use the same filename as in downloadApkFile
        }
    };

    public void installApk(Context context, String fileName) {
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "update.apk");
        if (file.exists()) {
            String apkPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + "/update.apk";

            // Execute the silent install
            executeRootCommand("pm install -r " + apkPath);
            // Generate URI using your FileProvider authority defined in Manifest
           /* Uri apkUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", file);
            Intent installIntent = new Intent(Intent.ACTION_VIEW);
            installIntent.setDataAndType(apkUri, "application/vnd.android.package-archive");
            installIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(installIntent);*/
        }
    }

    private void executeRootCommand(String command) {
        try {
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            process.waitFor();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}
