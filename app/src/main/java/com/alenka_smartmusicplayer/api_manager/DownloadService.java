package com.alenka_smartmusicplayer.api_manager;

import android.annotation.TargetApi;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.StatFs;
import android.util.Log;

import androidx.core.content.ContextCompat;
import androidx.documentfile.provider.DocumentFile;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.application.AlenkaMedia;
import com.alenka_smartmusicplayer.interfaces.DownloadListener;
import com.alenka_smartmusicplayer.interfaces.PlaylistLoaderListener;
import com.alenka_smartmusicplayer.mediamanager.AdvertisementsManager;
import com.alenka_smartmusicplayer.mediamanager.PlaylistManager;
import com.alenka_smartmusicplayer.mediamanager.UnScheduledAdsManager;
import com.alenka_smartmusicplayer.models.Advertisements;
import com.alenka_smartmusicplayer.models.Playlist;
import com.alenka_smartmusicplayer.models.Songs;
import com.alenka_smartmusicplayer.models.UnScheduledAdvertisements;
import com.alenka_smartmusicplayer.utils.Constants;
import com.alenka_smartmusicplayer.utils.ExternalStorage;
import com.alenka_smartmusicplayer.utils.Utilities;
import com.koushikdutta.async.future.FutureCallback;
import com.koushikdutta.ion.Ion;
import com.koushikdutta.ion.ProgressCallback;
import com.orhanobut.logger.Logger;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import javax.crypto.Cipher;
import javax.crypto.CipherInputStream;
import javax.crypto.CipherOutputStream;
import javax.crypto.KeyGenerator;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.spec.SecretKeySpec;

public class DownloadService extends Service {

    public static final String TAG = "DownloadService";
    public static boolean serviceState = false;
    public static ArrayList<Songs> songsToBeDownloaded = new ArrayList<>();
    public static int downloadingFileAtIndex = 0;
    public static File sourceFileDirectory = null;
    private final ArrayList<DownloadListener> mListeners
            = new ArrayList<>();
    private final Handler mHandler = new Handler();
    private final IBinder mBinder = new LocalBinder();
    public File gblStorage;
    ArrayList<Advertisements> adsToBeDownloaded = new ArrayList<>();
    ArrayList<UnScheduledAdvertisements> unScheduledAdsToBeDownloaded = new ArrayList<>();
    int downloadingAdsAtIndex = 0;

    int downloadingScheduledAtIndex = 0;
    private Looper mServiceLooper;
    private ServiceHandler mServiceHandler;
    private File[] arrVideoFilesFromSDCard;
    private int COPY_SONG_AT_INDEX = 0;

    public void prepareForDownload() {

        if (arrVideoFilesFromSDCard == null) {

            arrVideoFilesFromSDCard = new File[sourceFileDirectory.listFiles().length + 1];
        }

        for (int count = 0; count < sourceFileDirectory.listFiles().length; count++) {

            File file = sourceFileDirectory.listFiles()[count];

            arrVideoFilesFromSDCard[count] = file;
            Utilities.showToast(DownloadService.this, "Added : " + file.getName());

            Log.e(TAG, "Added File " + file.getName());
        }

        if (arrVideoFilesFromSDCard.length > 0) {
            prepareForDownloadingAdsLocally();

            ArrayList<Songs> arrSongs = getSongsToBeDownloaded();

            if (arrSongs != null) {
                songsToBeDownloaded.addAll(arrSongs);
                downloadSongsLocally();
            } else { //Comment
                prepareForDownloadingAdsLocally();
            }
        }
    }

    private void downloadSongsLocally() {

       /* if (arrVideoFilesFromSDCard == null){
            arrVideoFilesFromSDCard = documentFile.listFiles();
        }*/

        if (songsToBeDownloaded != null && songsToBeDownloaded.size() > 0) {

            Songs songs = songsToBeDownloaded.get(COPY_SONG_AT_INDEX);

            if (songs != null) {

                if (arrVideoFilesFromSDCard == null || arrVideoFilesFromSDCard.length == 0) {
                    Utilities.showToast(DownloadService.this, "No songs found inside external storage.");
                }

                for (File file : arrVideoFilesFromSDCard) {

                    String fileNameWithoutExtension = Utilities.removeFileExtension(file.getName(), DownloadService.this);

//                    String decodedFileName = Utilities.decodeFromBase64(fileNameWithoutExtension)
//                            + DownloadService.this.getString(R.string.mp4_file_extension);
                    String fileName = fileNameWithoutExtension + DownloadService.this.getString(R.string.mp4_file_extension);

                    if (Utilities.removeSpecialCharacterFromFileName(songs.getTitle()).equals(fileName)) {
                        Log.e(TAG, "Matched");
                        startCopyFromExternalStorageTask(file, songs, fileName);
                        break;
                    }
                }
            }
        } else {
            Utilities.showToast(DownloadService.this, "No songs found.");
        }
    }

    private void startCopyFromExternalStorageTask(File file, Songs songs, String decodedFileName) {

        CopyFromExternalStorage videoWriteTask = new CopyFromExternalStorage();
        videoWriteTask.storageFile = file;
        videoWriteTask.songs = songs;
        videoWriteTask.copyingFileName = decodedFileName;
        videoWriteTask.execute();
    }

    private void startCopyAdFromExternalStorageTask(File file, Advertisements ad, String decodedFileName) {

        CopyAdsFromExternalStorage videoWriteTask = new CopyAdsFromExternalStorage();
        videoWriteTask.storageFile = file;
        videoWriteTask.ad = ad;
        videoWriteTask.copyingFileName = decodedFileName;
        videoWriteTask.execute();
    }

    private void startCopyUnScheduledAdFromExternalStorageTask(File file, UnScheduledAdvertisements ad, String decodedFileName) {

        CopyUnscheduledFromExternalStorage videoWriteTask = new CopyUnscheduledFromExternalStorage();
        videoWriteTask.storageFile = file;
        videoWriteTask.ad = ad;
        videoWriteTask.copyingFileName = decodedFileName;
        videoWriteTask.execute();
    }

    private void sendCopyIntimation(int current, int total, boolean isFinished) {
        for (int i = mListeners.size() - 1; i >= 0; i--) {
            mListeners.get(i).startedCopyingSongs(current, total, isFinished);
        }
    }

    private void sendUnScheduledCopyIntimation(int current, int total, boolean isFinished) {
        for (int i = mListeners.size() - 1; i >= 0; i--) {
            mListeners.get(i).startedCopyingSongs(current, total, isFinished);
        }
    }

    private void sendCopyIntimationForSongsCopied(int totalSongsCopied) {

        for (int i = mListeners.size() - 1; i >= 0; i--) {
            mListeners.get(i).finishedDownloadingSongs(totalSongsCopied);
        }
    }

    @Override
    public void onCreate() {
        serviceState = true;
        HandlerThread thread = new HandlerThread("ServiceStartArguments", 1);
        thread.start();

        mServiceLooper = thread.getLooper();
        mServiceHandler = new ServiceHandler(mServiceLooper);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        AlenkaMedia.getInstance().isDownloadServiceRunning = true;

        Object string = intent.getBooleanExtra(Constants.TAG_START_DOWNLOAD_SERVICE, false);
        boolean shouldDownloadFromInternet = intent.getBooleanExtra(Constants.TAG_START_DOWNLOAD_SERVICE, true);

        if (shouldDownloadFromInternet) {

            ArrayList<Songs> arrSongs = getSongsToBeDownloaded();
            ArrayList<Advertisements> arrAds = getAdvertisementsToBeDownloaded();

            if ((arrSongs != null) && (arrSongs.size() > 0)) {
                songsToBeDownloaded.clear();
                downloadingFileAtIndex = 0;
                songsToBeDownloaded.addAll(arrSongs);

                if (songsToBeDownloaded.size() > 0) {
                    downloadMedia();
                }
            } else if ((arrAds != null) && (arrAds.size() > 0)) {
                prepareForDownloadingAds();
            }
           /* if ((arrAds != null) && (arrAds.size() > 0)) {
                adsToBeDownloaded.clear();
                downloadingAdsAtIndex = 0;
                adsToBeDownloaded.addAll(arrAds);

                if (adsToBeDownloaded.size() > 0)
                    downloadMedia();
            } else if ((arrSongs != null && arrSongs.size() > 0)) {
                songsToBeDownloaded.clear();
                downloadingFileAtIndex = 0;
                songsToBeDownloaded.addAll(arrSongs);
                startDownloadingSongs();
            }*/
        } else {
            if (AlenkaMedia.globalDocumentFile != null) {
                sourceFileDirectory = AlenkaMedia.globalDocumentFile;
            }

            Message msg = mServiceHandler.obtainMessage();
            msg.arg1 = startId;
            mServiceHandler.sendMessage(msg);
            prepareForDownload();
        }
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        Log.d(TAG, "Destroyed");
        serviceState = false;
        mHandler.removeCallbacks(mTickRunnable);
        AlenkaMedia.getInstance().isDownloadServiceRunning = false;
        songsToBeDownloaded.clear();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return mBinder;
    }

    public void downloadMedia() {
        if (songsToBeDownloaded.size() > 0) {
            startDownloadingSongs();
        } else {
            prepareForDownloadingAds();
        }
        /*if (adsToBeDownloaded.size() > 0) {
            prepareForDownloadingAds();
        } else {
            startDownloadingSongs();
        }*/
    }

    private ArrayList<Songs> getSongsToBeDownloaded() {

        ArrayList<Playlist> playlists = new PlaylistManager(DownloadService.this, null)
                .getPlaylistFromLocallyToBedDownload();

        List<Playlist> noRepeat = new ArrayList<Playlist>();

        if ((playlists != null) && (playlists.size() > 0)) {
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
        }

        PlaylistManager songsLoader = new PlaylistManager(DownloadService.this, null);

        ArrayList<Songs> songsToBeDownloaded = null;

        if (noRepeat.size() > 0) {

            songsToBeDownloaded = new ArrayList<>();

            for (Playlist playlist : noRepeat) {

                ArrayList<Songs> songs = songsLoader.getSongsThatAreNotDownloaded(playlist.getsplPlaylist_Id());

                if (songs != null && songs.size() > 0) {
                    sort(songs);

                    for (Songs song : songs) {

                        if (!doesArrayContainsSongWithTitleId(song.getTitle_Id(), songsToBeDownloaded)) {
                            songsToBeDownloaded.add(song);
                        }
                    }
                }
            }
        }
        if ((songsToBeDownloaded == null) || (songsToBeDownloaded.size() == 0)) {
            ArrayList<Songs> songsntdwnload = songsLoader.getNewSongsThatAreNotDownloaded();
            if ((songsntdwnload != null) && (songsntdwnload.size() > 0)) {
                songsToBeDownloaded.addAll(songsntdwnload);
            }
        }
        songsLoader = null;

        if (songsToBeDownloaded.size() > 0) {
            return songsToBeDownloaded;
        }
        return null;
    }

    private boolean doesArrayContainsSongWithTitleId(String titleId, ArrayList<Songs> songsArrayList) {
        for (Songs song : songsArrayList) {
            if (song.getTitle_Id().equalsIgnoreCase(titleId)) {
                return true;
            }
        }

        return false;
    }

    private ArrayList<Advertisements> getAdvertisementsToBeDownloaded() {
        return new AdvertisementsManager(this).getAdvertisementsToBeDownloaded();
    }

    private void startDownloadingSongs() {
        String pathToUsb = "";
        try {
            if (Utilities.isVersionLowerThanLollipop()) {

                File[] pathsss = getExternalFilesDirs(null);

                Map<String, File> externalLocations = ExternalStorage.getAllStorageLocations();

                if (externalLocations.size() > 1) {

                    File usbDrive = pathsss[0];

                    pathToUsb = usbDrive.getAbsolutePath();

                } else {
                    pathToUsb = getApplicationInfo().dataDir;
                }

            } else {

                long bytesAvailable;
                long megAvailable;
                File[] pathsss = ContextCompat.getExternalFilesDirs(getApplicationContext(), null);
                //  Utilities.showToast(DownloadService.this, " upper ");
//                File[] pathsss = getExternalFilesDirs(getApplicationContext(),null);

                if (pathsss.length > 1) {
                    File intDrive = pathsss[0];
                    pathToUsb = intDrive.getAbsolutePath();
                    File usbDrive = pathsss[1];
                    StatFs stat = new StatFs(pathToUsb);
                    bytesAvailable = stat.getBlockSizeLong() * stat.getAvailableBlocksLong();
                    megAvailable = bytesAvailable / (1024 * 1024);
                    if (megAvailable > 1000) {
                        pathToUsb = intDrive.getAbsolutePath();
                        gblStorage = usbDrive;

                    } else {
                        File usbDrive1 = pathsss[1];
                        pathToUsb = usbDrive1.getAbsolutePath();
                        gblStorage = intDrive;
                    }

                } else {
                    File usbDrive2 = pathsss[0];
                    pathToUsb = getApplicationInfo().dataDir;
                    gblStorage = usbDrive2;
                    // 22 Jan 2025

                    // File usbDrive = pathsss[1];
                   // StatFs stat = new StatFs(pathToUsb);
                   // bytesAvailable = stat.getBlockSizeLong() * stat.getAvailableBlocksLong();

                   /* megAvailable = bytesAvailable / (1024 * 1024);
                    if (megAvailable > 1000) {
                         pathToUsb = getApplicationInfo().dataDir;
                    } else {
                        Utilities.showToast(DownloadService.this, "No spaceD left");
                        return;
                    }*/
                }
            }

            String applicationDirectory = pathToUsb;
            String fileURL = songsToBeDownloaded.
                    get(downloadingFileAtIndex).getTitle_Url();

            final String fileName = Utilities.removeSpecialCharacterFromFileName(songsToBeDownloaded.
                    get(downloadingFileAtIndex).getTitle());


            String originalFileFolderName = getString(R.string.original_files_folder);

            File originalFilesFolder = new File(applicationDirectory + File.separator + originalFileFolderName);

            if (!originalFilesFolder.exists())
                originalFilesFolder.mkdirs();

            String filePath = applicationDirectory + File.separator + originalFileFolderName + File.separator + songsToBeDownloaded.
                    get(downloadingFileAtIndex).getTitle_Id() + Constants.TAG_FILE_EXTENSION_MP3;

            //Ranjeet
            String MainfilePath = applicationDirectory + File.separator + songsToBeDownloaded.
                    get(downloadingFileAtIndex).getTitle_Id() + Constants.TAG_FILE_EXTENSION_MP3;
            Utilities.showToast(DownloadService.this, MainfilePath);
            String MainfilePath1 = gblStorage.getAbsolutePath() + File.separator + songsToBeDownloaded.
                    get(downloadingFileAtIndex).getTitle_Id() + Constants.TAG_FILE_EXTENSION_MP3;
            File file = new File(MainfilePath);
            File fileint = new File(MainfilePath1);
            if (file.exists() || fileint.exists()) {
                Utilities.showToast(DownloadService.this, " File found " + songsToBeDownloaded.

                        get(downloadingFileAtIndex).getTitle_Id());
                try {
                    final Songs song = songsToBeDownloaded.get(downloadingFileAtIndex);

                    song.setIs_Downloaded(1);
                    if (file.exists()) {
                        song.setSongPath(MainfilePath);
                    }
                    if (fileint.exists()) {
                        song.setSongPath(MainfilePath1);
                    }
                    new PlaylistManager(DownloadService.this, null).songDownloaded(song, new PlaylistLoaderListener() {
                        @Override
                        public void startedGettingPlaylist() {
                        }

                        @Override
                        public void finishedGettingPlaylist() {
                        }

                        @Override
                        public void errorInGettingPlaylist(final Exception e) {
                            Handler mainHandler = new Handler(DownloadService.this.getMainLooper());

                            Runnable myRunnable = () -> Utilities.showToast(DownloadService.this, e.getLocalizedMessage());

                            mainHandler.post(myRunnable);
                        }

                        @Override
                        public void tokenUpdatedOnServer() {
                        }

                        @Override
                        public void recordSaved(boolean isSaved) {

                            if (isSaved) {
                                // Tell all the listeners that song has been downloaded.

                                boolean shouldPlay = false;


                                if (downloadingFileAtIndex == 0) shouldPlay = true;

                                sendDownloadCompletionUpdate(shouldPlay, song);

                                // Start the next song in queue.

                                if (songsToBeDownloaded.size() - 1 > downloadingFileAtIndex) {
                                    downloadingFileAtIndex++;
                                    startDownloadingSongs();
                                } else {//Comment
                                    prepareForDownloadingAds();
                                }
                            }
                        }
                    });
                } catch (Exception e) {
                    Utilities.showToast(DownloadService.this, "Error " + e.getCause());
                }
            } else {
                //  Utilities.showToast(DownloadService.this, "Downloading Song ");

                Ion.with(DownloadService.this)
                        .load(fileURL)
                        .progress((downloaded, total) -> {

                            int percentage = (int) (downloaded * 100.0 / total + 0.5);

                            if (percentage == 0) {
                                percentage = 1;
                            }

                        //    Log.e("Song downloaded", percentage + "%");

                            //int progress = (int) (downloaded / total * 100.0);
                            sendUpdate(percentage);
                        })
                        .write(new File(filePath)).setCallback(new FutureCallback<File>() {
                            @Override
                            public void onCompleted(Exception e, File result) {

                                if (e != null) {
                                    Utilities.showToast(DownloadService.this, "Downloading failed for " + fileName);
                                    //startDownloadingSongs();
                                    return;
                                }

                                if (result != null) {
                                    if (result.exists()) {
                                        final Songs song = songsToBeDownloaded.get(downloadingFileAtIndex);

                                        if (true) {
                                            try {
                                                VideoWriteTask videoWriteTask = new VideoWriteTask();

                                                videoWriteTask.fileName = song.getTitle_Id();

                                                DocumentFile sourceFileDocumentFile = DocumentFile.fromFile(new File(applicationDirectory));

                                                videoWriteTask.pickerDirectory = sourceFileDocumentFile;

                                                videoWriteTask.sourceFileLocation = result.getAbsolutePath();

                                                videoWriteTask.appDirectory = applicationDirectory;

                                                videoWriteTask.originalFile = result;

                                                videoWriteTask.execute();

                                            } catch (Exception e2) {
                                                e2.printStackTrace();
                                            }
                                            return;
                                        }
                                    }

                                }
                            }

                        });
            }

        } catch (Exception e1) {
            // startDownloadingSongs();
            e1.printStackTrace();
        }
    }

    private void prepareForDownloadingAds() {

        ArrayList<Advertisements> advertisementsArrayList = new AdvertisementsManager(this).
                getAdvertisementsToBeDownloaded();

        if ((advertisementsArrayList != null) && (advertisementsArrayList.size() > 0)) {
            adsToBeDownloaded.addAll(advertisementsArrayList);
            startDownloadingAds();
        } else {

            sendCopyIntimationForSongsCopied(0);

            this.stopSelf();
        }

    }

    private void prepareForDownloadingUnscheduled() {

        ArrayList<UnScheduledAdvertisements> advertisementsArrayList = new UnScheduledAdsManager(this).
                getUnScheduledAdsToBeDownloaded();

        if ((advertisementsArrayList != null) && (advertisementsArrayList.size() > 0)) {
            unScheduledAdsToBeDownloaded.addAll(advertisementsArrayList);
            startDownloadingUnscheduled();
        } else {

            sendCopyIntimationForSongsCopied(0);

            this.stopSelf();
        }

    }

    private void prepareForDownloadingAdsLocally() {

        ArrayList<Advertisements> advertisementsArrayList = new AdvertisementsManager(this).
                getAdvertisementsToBeDownloaded();
        if (advertisementsArrayList != null && advertisementsArrayList.size() > 0) {
            adsToBeDownloaded.addAll(advertisementsArrayList);
            COPY_SONG_AT_INDEX = 0;
            downloadAdsLocally();
        } else {
            /*
            1 is being subtracted because array space was 1 more than actual number of files.
             */
            sendCopyIntimationForSongsCopied(arrVideoFilesFromSDCard.length - 1);
            sendCopyIntimation(0, 0, true);
            stopSelf();
        }
    }

    private void downloadAdsLocally() {

        if (adsToBeDownloaded != null) {

            Advertisements advertisements = adsToBeDownloaded.get(COPY_SONG_AT_INDEX);

            if (advertisements != null) {

                for (File file : arrVideoFilesFromSDCard) {

                    String fileNameWithoutExtension = Utilities.removeFileExtension(file.getName(), DownloadService.this);
//                    String decodedFileName = Utilities.decodeFromBase64(fileNameWithoutExtension)
//                            + DownloadService.this.getString(R.string.mp4_file_extension);

                    String fileName = fileNameWithoutExtension + DownloadService.this.getString(R.string.mp4_file_extension);

                    if (Utilities.removeSpecialCharacterFromFileName(advertisements.getAdvtName()).equals(fileName)) {
                        Log.e(TAG, "Matched");
                        startCopyAdFromExternalStorageTask(file, advertisements, fileName);
                        break;
                    }


                }
            }
            prepareForDownloadingUnscheduled();
        }
    }

    private void downloadScheduledLocally() {

        if (adsToBeDownloaded != null) {

            UnScheduledAdvertisements advertisements = unScheduledAdsToBeDownloaded.get(COPY_SONG_AT_INDEX);

            if (advertisements != null) {

                for (File file : arrVideoFilesFromSDCard) {

                    String fileNameWithoutExtension = Utilities.removeFileExtension(file.getName(), DownloadService.this);
//                    String decodedFileName = Utilities.decodeFromBase64(fileNameWithoutExtension)
//                            + DownloadService.this.getString(R.string.mp4_file_extension);

                    String fileName = fileNameWithoutExtension + DownloadService.this.getString(R.string.mp4_file_extension);

                    if (Utilities.removeSpecialCharacterFromFileName(advertisements.getAdvtName()).equals(fileName)) {
                        Log.e(TAG, "Matched");
                        startCopyUnScheduledAdFromExternalStorageTask(file, advertisements, fileName);
                        break;
                    }


                }
            }
        }
    }

    private void startDownloadingAds() {
        try {
            if (adsToBeDownloaded.size() > 0) {

                String pathToUsb = "";

                try {
                    File[] pathsss = getExternalFilesDirs(null);

                    if (pathsss.length > 1) {

                        File usbDrive = pathsss[1];

                        pathToUsb = usbDrive.getAbsolutePath();
                    } else {
                        pathToUsb = getApplicationInfo().dataDir;
                    }

                    final String applicationDirectory = pathToUsb;

//                final String applicationDirectory = getApplicationInfo().dataDir;

                    String fileURL = adsToBeDownloaded.
                            get(downloadingAdsAtIndex).getAdvFileUrl();//getAdvFileUrl

                    File advertisementFilesFolder = new File(applicationDirectory + File.separator +
                            Constants.ADVERTISEMENT_FOLDER);

                    if (!advertisementFilesFolder.exists())
                        advertisementFilesFolder.mkdir();

                    File originalAdvertisementFilesFolder = new File(applicationDirectory + File.separator +
                            Constants.ADVERTISEMENT_FOLDER + File.separator +
                            Constants.ADVERTISEMENT_FOLDER_ORIGINAL);

                    if (!originalAdvertisementFilesFolder.exists())
                        originalAdvertisementFilesFolder.mkdir();

                    String filePath =
                            applicationDirectory + File.separator +
                                    Constants.ADVERTISEMENT_FOLDER + File.separator +
                                    Constants.ADVERTISEMENT_FOLDER_ORIGINAL + File.separator +
                                    adsToBeDownloaded.get(downloadingAdsAtIndex).getAdvtID() +
                                    Constants.TAG_FILE_EXTENSION_MP3;

                    Ion.with(DownloadService.this).load(fileURL)
                            .progress(new ProgressCallback() {
                                @Override
                                public void onProgress(long downloaded, long total) {

                                    int percentage = (int) (downloaded * 100.0 / total + 0.5);

                                    //    Log.e("Adv downloaded", percentage + "%");
                                    sendUpdate(percentage);
//                   int progress = (int) (downloaded / total * 100.0);
                                }
                            })
                            .write(new File(filePath))
                            .setCallback(new FutureCallback<File>() {
                                @Override
                                public void onCompleted(Exception e, File result) {

                                    if (e != null) {
                                        e.printStackTrace();

                                        return;
                                    }

                                    if (result != null && result.exists()) {

                                        final Advertisements advertisements = adsToBeDownloaded.get(downloadingAdsAtIndex);

                                        try {
                                            VideoWriteTask videoWriteTask = new VideoWriteTask();

                                            videoWriteTask.fileName = advertisements.getAdvtID();

                                            DocumentFile sourceFileDocumentFile = DocumentFile.fromFile(new File(applicationDirectory + File.separator +
                                                    Constants.ADVERTISEMENT_FOLDER));

                                            videoWriteTask.pickerDirectory = sourceFileDocumentFile;

                                            videoWriteTask.sourceFileLocation = result.getAbsolutePath();

                                            videoWriteTask.appDirectory = applicationDirectory;

                                            videoWriteTask.originalFile = result;

                                            videoWriteTask.isEncryptingSong = false;

                                            videoWriteTask.execute();


                                            //  startDownloadingSongs();//Uncomment

                                        } catch (Exception e2) {
                                            e2.printStackTrace();
                                        }
                                    }
                                }
                            });

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    private void startDownloadingUnscheduled() {
        try {
            if (unScheduledAdsToBeDownloaded.size() > 0) {

                String pathToUsb = "";

                try {
                    File[] pathsss = getExternalFilesDirs(null);

                    if (pathsss.length > 1) {

                        File usbDrive = pathsss[1];

                        pathToUsb = usbDrive.getAbsolutePath();
                    } else {
                        pathToUsb = getApplicationInfo().dataDir;
                    }

                    final String applicationDirectory = pathToUsb;

//                final String applicationDirectory = getApplicationInfo().dataDir;

                    String fileURL = unScheduledAdsToBeDownloaded.
                            get(downloadingScheduledAtIndex).getAdvtFilePath();//getAdvFileUrl

                    File advertisementFilesFolder = new File(applicationDirectory + File.separator +
                            Constants.UNSCHEDULED_FOLDER);

                    if (!advertisementFilesFolder.exists())
                        advertisementFilesFolder.mkdir();

                    File originalAdvertisementFilesFolder = new File(applicationDirectory + File.separator +
                            Constants.UNSCHEDULED_FOLDER + File.separator +
                            Constants.UNSCHEDULED_FOLDER_ORIGINAL);

                    if (!originalAdvertisementFilesFolder.exists())
                        originalAdvertisementFilesFolder.mkdir();

                    String filePath =
                            applicationDirectory + File.separator +
                                    Constants.UNSCHEDULED_FOLDER + File.separator +
                                    Constants.UNSCHEDULED_FOLDER_ORIGINAL + File.separator +
                                    unScheduledAdsToBeDownloaded.get(downloadingScheduledAtIndex).getAdvtId()+
                                    Constants.TAG_FILE_EXTENSION_MP3;

                    Ion.with(DownloadService.this).load(fileURL)
                            .progress(new ProgressCallback() {
                                @Override
                                public void onProgress(long downloaded, long total) {

                                    int percentage = (int) (downloaded * 100.0 / total + 0.5);

                              //      Log.e("Adv downloaded", percentage + "%");
                                    sendUpdate(percentage);
//                   int progress = (int) (downloaded / total * 100.0);
                                }
                            })
                            .write(new File(filePath))
                            .setCallback(new FutureCallback<File>() {
                                @Override
                                public void onCompleted(Exception e, File result) {

                                    if (e != null) {
                                        e.printStackTrace();

                                        return;
                                    }

                                    if (result != null && result.exists()) {

                                        final UnScheduledAdvertisements advertisements = unScheduledAdsToBeDownloaded.get(downloadingScheduledAtIndex);

                                        try {
                                            AudioWriteTask videoWriteTask = new AudioWriteTask();

                                            videoWriteTask.fileName = advertisements.getAdvtId();

                                            DocumentFile sourceFileDocumentFile = DocumentFile.fromFile(new File(applicationDirectory + File.separator +
                                                    Constants.UNSCHEDULED_FOLDER));

                                            videoWriteTask.pickerDirectory = sourceFileDocumentFile;

                                            videoWriteTask.sourceFileLocation = result.getAbsolutePath();

                                            videoWriteTask.appDirectory = applicationDirectory;

                                            videoWriteTask.originalFile = result;

                                            videoWriteTask.isEncryptingSong = false;

                                            videoWriteTask.execute();


                                            //  startDownloadingSongs();//Uncomment

                                        } catch (Exception e2) {
                                            e2.printStackTrace();
                                        }
                                    }
                                }
                            });

                } catch (Exception e) {
                    e.printStackTrace();
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void registerListener(DownloadListener listener) {
        mListeners.add(listener);
    }

    public void unregisterListener(DownloadListener listener) {
        mListeners.remove(listener);
    }

    public void sendUpdate(long value) {
        for (int i = mListeners.size() - 1; i >= 0; i--) {
            mListeners.get(i).onUpdate(value);
        }
    }

    private void sendDownloadCompletionUpdate(boolean shouldPlay, Songs songs) {
        for (int i = mListeners.size() - 1; i >= 0; i--) {
            mListeners.get(i).downloadCompleted(shouldPlay, songs);
        }
    }

    private void sendAdvertisementDownloaded(Advertisements advertisements) {
        for (int i = mListeners.size() - 1; i >= 0; i--) {
            mListeners.get(i).advertisementDownloaded(advertisements);
        }
    }

    private void sendUnscheduledDownloaded(UnScheduledAdvertisements advertisements) {
        for (int i = mListeners.size() - 1; i >= 0; i--) {
            mListeners.get(i).unScheduledAdvertisementDownloaded(advertisements);
        }
    }

    private void sort(ArrayList<Songs> songsArrayList) {

        try {
            Collections.sort(songsArrayList, new Comparator<Songs>() {
                public int compare(Songs p1, Songs p2) {
                    return Long.valueOf(p1.getSerialNo()).compareTo(p2.getSerialNo());
                }
            });
        } catch (Exception e) {

            Log.e("Sort exception", "");
            e.printStackTrace();
        }

    }

    private final class ServiceHandler extends Handler {
        public ServiceHandler(Looper looper) {
            super(looper);
        }

        @TargetApi(Build.VERSION_CODES.LOLLIPOP)
        @Override
        public void handleMessage(Message msg) {

            /*  downloadMedia();*/
//            stopSelf(msg.arg1);
        }
    }

    private class CopyFromExternalStorage extends AsyncTask<String, String, String> {

        public File storageFile = null;
        public Songs songs = null;
        public String copyingFileName = null;
        Exception e = null;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            int songIndex = COPY_SONG_AT_INDEX + 1;
            sendCopyIntimation(songIndex, songsToBeDownloaded.size(), false);
        }

        @Override
        protected String doInBackground(String... params) {

            String success = "0";
            long total = 0;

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

                FileOutputStream out = openFileOutput(copyingFileName, Context.MODE_PRIVATE);
                CipherOutputStream cos = new CipherOutputStream(out, decipher);

                Uri uri = Uri.fromFile(storageFile);

                InputStream in = getContentResolver().openInputStream(uri);
                long file_size = storageFile.length();

                byte[] buf = new byte[1024];
                int len;

                while ((len = in.read(buf)) > 0) {
                    total += len;
                    int progress = (int) ((total * 100) / file_size);
                    publishProgress("" + progress);

                    cos.write(buf, 0, len);
                    cos.flush();
                }
                cos.close();
                in.close();
                out.close();
                success = "1";
            } catch (Exception e) {
                e.printStackTrace();
                this.e = e;
            }
            return success;
        }

        protected void onProgressUpdate(String... progress) {
            final int intProgress = Integer.parseInt(progress[0]);
            sendUpdate(intProgress);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);

            if (e != null) {
                e.printStackTrace();
                Utilities.showToast(DownloadService.this, e.getMessage());
            }
            if (result.equals("1")) {

                if (COPY_SONG_AT_INDEX < arrVideoFilesFromSDCard.length - 1) {

                    File downloadedFile = getFileStreamPath(this.copyingFileName);

                    songs.setIs_Downloaded(1);
                    songs.setSongPath(downloadedFile.getAbsolutePath());

                    new PlaylistManager(DownloadService.this, null).songDownloaded(songs, new PlaylistLoaderListener() {
                        @Override
                        public void startedGettingPlaylist() {

                        }

                        @Override
                        public void finishedGettingPlaylist() {

                        }

                        @Override
                        public void errorInGettingPlaylist(final Exception e) {
                            Utilities.showToast(DownloadService.this, e.getLocalizedMessage());
                        }

                        @Override
                        public void tokenUpdatedOnServer() {

                        }

                        @Override
                        public void recordSaved(boolean isSaved) {

                            if (isSaved) {

                                if (arrVideoFilesFromSDCard.length - 1 > COPY_SONG_AT_INDEX &&
                                        COPY_SONG_AT_INDEX < songsToBeDownloaded.size() - 1) {

                                    COPY_SONG_AT_INDEX++;
                                    downloadSongsLocally();

                                } else {
                                    Utilities.showToast(DownloadService.this, "ALL SONGS FINISHED");
                                    // All songs from external storage have been downloaded
                                    sendCopyIntimation(0, 0, false);

                                    prepareForDownloadingAdsLocally();

                                }
                            }

                        }
                    });
                }
            } else {
                Log.e("Error", "In writing video songs file...restarting");
                downloadSongsLocally();
            }
        }
    }

    public class VideoWriteTask extends AsyncTask<String, String, String> {

        public String targetLocation = null;
        public DocumentFile pickerDirectory = null;
        public String sourceFileLocation = "";
        public String fileName = "";

        public String appDirectory = "";
        public File originalFile;
        public boolean isEncryptingSong = true;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected String doInBackground(String... params) {

            String success = "0";
            long total = 0;

            try {
                {
                    String username = "bob@google.org";
                    String password = "Password1";
                    String secretID = "BlahBlahBlah";
                    String SALT2 = "deliciously salty";

                    byte[] key = (SALT2 + username + password).getBytes("UTF-8");
                    MessageDigest sha = MessageDigest.getInstance("SHA-1");
                    key = sha.digest(key);
                    key = Arrays.copyOf(key, 16); // use only first 128 bit


                    SecretKeySpec secretKeySpec = new SecretKeySpec(key, "AES");

                    OutputStream out = null;
                    Uri uri = null;

                    if (isEncryptingSong) {

                        File encodedFile = new File(appDirectory + File.separator + fileName + Constants.TAG_FILE_EXTENSION_MP3);

                        if (!encodedFile.exists()) {

                            encodedFile.createNewFile();

                        }
                        uri = Uri.fromFile(encodedFile);
                    } else {

                        File advertisementFile = new File(appDirectory + File.separator +
                                Constants.ADVERTISEMENT_FOLDER + File.separator + fileName + Constants.TAG_FILE_EXTENSION_MP3);

                        if (!advertisementFile.exists()) {

                            advertisementFile.createNewFile();

                        }
                        uri = Uri.fromFile(advertisementFile);
                    }


                    out = getContentResolver().openOutputStream(uri);

                    Cipher encipher = Cipher.getInstance("AES");

                    KeyGenerator kgen = KeyGenerator.getInstance("AES");

                    encipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

                    try {

                        InputStream in = new FileInputStream(sourceFileLocation);
                        CipherInputStream cis = new CipherInputStream(in, encipher);

                        File fileForSize = new File(sourceFileLocation);

                        byte[] buf = new byte[1024];
                        int len;

                        while ((len = cis.read(buf)) > 0) {
                            total += len;

                            out.write(buf, 0, len);
                        }
                        in.close();
                        out.close();

                        success = "1";
                    } finally {
                        out.close();
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Something went wrong : " + e.getMessage(), e);
            } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException e) {
                e.printStackTrace();
            }
            return success;
        }

        protected void onProgressUpdate(String... progress) {
            // setting progress percentage

            final int intProgress = Integer.parseInt(progress[0]);

            // circularProgressBar.setProgress(intProgress);

        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);


            if (result.equals("1")) {

                if (isEncryptingSong) {

                    if (songsToBeDownloaded == null || songsToBeDownloaded.size() == 0) {
                        return;
                    }

                    final Songs song = songsToBeDownloaded.get(downloadingFileAtIndex);

                    File savedFile = new File(appDirectory + File.separator + song.getTitle_Id() + Constants.TAG_FILE_EXTENSION_MP3);

                    if (!savedFile.exists()) {
                        Logger.d("File not found on path");
                        return;
                    }

                    song.setIs_Downloaded(1);
                    song.setSongPath(savedFile.getAbsolutePath());


                    new PlaylistManager(DownloadService.this, null).songDownloaded(song, new PlaylistLoaderListener() {
                        @Override
                        public void startedGettingPlaylist() {
                        }

                        @Override
                        public void finishedGettingPlaylist() {
                        }

                        @Override
                        public void errorInGettingPlaylist(final Exception e) {
                            Handler mainHandler = new Handler(DownloadService.this.getMainLooper());

                            Runnable myRunnable = new Runnable() {
                                @Override
                                public void run() {
                                    Utilities.showToast(DownloadService.this, e.getLocalizedMessage());
                                }
                            };
                            mainHandler.post(myRunnable);
                        }

                        @Override
                        public void tokenUpdatedOnServer() {
                        }

                        @Override
                        public void recordSaved(boolean isSaved) {

                            if (isSaved) {
                                // Tell all the listeners that song has been downloaded.

                                boolean shouldPlay = false;

                                //Delete the original file from storage.
                                VideoWriteTask.this.originalFile.delete();

                                if (downloadingFileAtIndex == 0) shouldPlay = true;

                                sendDownloadCompletionUpdate(shouldPlay, song);

                                // Start the next song in queue.

                                if (songsToBeDownloaded.size() - 1 > downloadingFileAtIndex) {
                                    downloadingFileAtIndex++;
                                    startDownloadingSongs();
                                } else {//Comment
                                    songsToBeDownloaded.clear();
                                    prepareForDownloadingAds();

                                }

                            }

                        }
                    });
                } else {

                    Advertisements advertisements = adsToBeDownloaded.get(downloadingAdsAtIndex);

                    String filePath =
                            appDirectory + File.separator +
                                    Constants.ADVERTISEMENT_FOLDER + File.separator +
                                    adsToBeDownloaded.get(downloadingAdsAtIndex).getAdvtID() +
                                    Constants.TAG_FILE_EXTENSION_MP3;


                    File savedFile = new File(filePath);

                    if (!savedFile.exists()) {
                        Logger.d("File not found on path");
                        return;
                    }

                    advertisements.setStatus_Download(1);
                    advertisements.setAdvtFilePath(savedFile.getAbsolutePath());
                    new AdvertisementsManager(DownloadService.this).advertisementDownloaded(advertisements);
                    sendAdvertisementDownloaded(advertisements);
                    originalFile.delete();
                    if (adsToBeDownloaded.size() - 1 > downloadingAdsAtIndex) {
                        downloadingAdsAtIndex++;
                        startDownloadingAds();
                    } else {
                        sendCopyIntimationForSongsCopied(0);
                        stopSelf();
                    }
                }

            } else {
                Log.e("Error", "In writing video file...restarting");

                if (!Utilities.isVersionLowerThanLollipop()) {
                    VideoWriteTask videoWriteTask = new VideoWriteTask();
                    videoWriteTask.pickerDirectory = this.pickerDirectory;
                    videoWriteTask.targetLocation = sourceFileLocation;
                    videoWriteTask.execute();
                }

            }
        }
    }
    public class AudioWriteTask extends AsyncTask<String, String, String> {

        public String targetLocation = null;
        public DocumentFile pickerDirectory = null;
        public String sourceFileLocation = "";
        public String fileName = "";

        public String appDirectory = "";
        public File originalFile;
        public boolean isEncryptingSong = true;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

        }

        @Override
        protected String doInBackground(String... params) {

            String success = "0";
            long total = 0;

            try {
                {
                    String username = "bob@google.org";
                    String password = "Password1";
                    String secretID = "BlahBlahBlah";
                    String SALT2 = "deliciously salty";

                    byte[] key = (SALT2 + username + password).getBytes("UTF-8");
                    MessageDigest sha = MessageDigest.getInstance("SHA-1");
                    key = sha.digest(key);
                    key = Arrays.copyOf(key, 16); // use only first 128 bit


                    SecretKeySpec secretKeySpec = new SecretKeySpec(key, "AES");

                    OutputStream out = null;
                    Uri uri = null;

                    if (isEncryptingSong) {

                        File encodedFile = new File(appDirectory + File.separator + fileName + Constants.TAG_FILE_EXTENSION_MP3);

                        if (!encodedFile.exists()) {

                            encodedFile.createNewFile();

                        }
                        uri = Uri.fromFile(encodedFile);
                    } else {

                        File advertisementFile = new File(appDirectory + File.separator +
                                Constants.UNSCHEDULED_FOLDER + File.separator + fileName + Constants.TAG_FILE_EXTENSION_MP3);

                        if (!advertisementFile.exists()) {

                            advertisementFile.createNewFile();

                        }
                        uri = Uri.fromFile(advertisementFile);
                    }


                    out = getContentResolver().openOutputStream(uri);

                    Cipher encipher = Cipher.getInstance("AES");

                    KeyGenerator kgen = KeyGenerator.getInstance("AES");

                    encipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

                    try {

                        InputStream in = new FileInputStream(sourceFileLocation);
                        CipherInputStream cis = new CipherInputStream(in, encipher);

                        File fileForSize = new File(sourceFileLocation);

                        byte[] buf = new byte[1024];
                        int len;

                        while ((len = cis.read(buf)) > 0) {
                            total += len;

                            out.write(buf, 0, len);
                        }
                        in.close();
                        out.close();

                        success = "1";
                    } finally {
                        out.close();
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException("Something went wrong : " + e.getMessage(), e);
            } catch (NoSuchAlgorithmException | NoSuchPaddingException | InvalidKeyException e) {
                e.printStackTrace();
            }
            return success;
        }

        protected void onProgressUpdate(String... progress) {
            // setting progress percentage

            final int intProgress = Integer.parseInt(progress[0]);

            // circularProgressBar.setProgress(intProgress);

        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);


            if (result.equals("1")) {

                UnScheduledAdvertisements advertisements = unScheduledAdsToBeDownloaded.get(downloadingScheduledAtIndex);

                String filePath =
                        appDirectory + File.separator +
                                Constants.UNSCHEDULED_FOLDER + File.separator +
                                unScheduledAdsToBeDownloaded.get(downloadingScheduledAtIndex).getAdvtId() +
                                Constants.TAG_FILE_EXTENSION_MP3;


                File savedFile = new File(filePath);

                if (!savedFile.exists()) {
                    Logger.d("File not found on path");
                    return;
                }

                advertisements.setStatus_Download(1);
                advertisements.setAdvtFilePath(savedFile.getAbsolutePath());
                new UnScheduledAdsManager(DownloadService.this).UnScheduledAdsDownloaded(advertisements);
                sendUnscheduledDownloaded(advertisements);
                originalFile.delete();
                if (unScheduledAdsToBeDownloaded.size() - 1 > downloadingScheduledAtIndex) {
                    downloadingScheduledAtIndex++;
                    startDownloadingUnscheduled();
                } else {
                    sendCopyIntimationForSongsCopied(0);
                    stopSelf();
                }

            } else {
                Log.e("Error", "In writing video file...restarting");

                if (!Utilities.isVersionLowerThanLollipop()) {
                    AudioWriteTask videoWriteTask = new AudioWriteTask();
                    videoWriteTask.pickerDirectory = this.pickerDirectory;
                    videoWriteTask.targetLocation = sourceFileLocation;
                    videoWriteTask.execute();
                }

            }
        }
    }
    private final Runnable mTickRunnable = new Runnable() {
        public void run() {
            sendUpdate(0);
            mHandler.postDelayed(mTickRunnable, 1000);
        }
    };

    public class LocalBinder extends Binder {
        public DownloadService getService() {
            return DownloadService.this;
        }
    }

    public class CopyAdsFromExternalStorage extends AsyncTask<String, String, String> {

        public File storageFile = null;
        public Advertisements ad = null;
        public String copyingFileName = null;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            int songIndex = COPY_SONG_AT_INDEX + 1;
            Utilities.showToast(DownloadService.this, "ADS DOWNLOAD STARTED");
            sendCopyIntimation(songIndex, adsToBeDownloaded.size(), false);
//            txtFileWriter.setText("Copying song " + songIndex + " of " + arrVideoFiles.size());
        }

        @Override
        protected String doInBackground(String... params) {

            String success = "0";
            long total = 0;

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

                FileOutputStream out = openFileOutput(copyingFileName, Context.MODE_PRIVATE);
                CipherOutputStream cos = new CipherOutputStream(out, decipher);

                Uri uri = Uri.fromFile(storageFile);


                InputStream in = getContentResolver().openInputStream(uri);
                long file_size = storageFile.length();

                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    total += len;
                    int progress = (int) ((total * 100) / file_size);
                    publishProgress("" + progress);
//                    out.write(buf, 0, len);
                    cos.write(buf, 0, len);
                    cos.flush();
                }
                cos.close();
                in.close();
//                out.close();
                success = "1";
            } catch (Exception e) {
                e.printStackTrace();
            }
            return success;
        }

        protected void onProgressUpdate(String... progress) {
            final int intProgress = Integer.parseInt(progress[0]);
            sendUpdate(intProgress);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            if (result.equals("1")) {

                if (COPY_SONG_AT_INDEX < arrVideoFilesFromSDCard.length - 1) {

                    File downloadedFile = getFileStreamPath(this.copyingFileName);

                    ad.setStatus_Download(1);
                    ad.setAdvtFilePath(downloadedFile.getAbsolutePath());

                    new AdvertisementsManager(DownloadService.this).advertisementDownloaded(ad);

                    if (arrVideoFilesFromSDCard.length - 1 > COPY_SONG_AT_INDEX &&
                            COPY_SONG_AT_INDEX < adsToBeDownloaded.size() - 1) {

                        COPY_SONG_AT_INDEX++;
                        downloadAdsLocally();
                    } else {
                        Utilities.showToast(DownloadService.this, "ADS DOWNLOAD FINISHED");
                        // All songs from external storage have been downloaded
                        sendCopyIntimation(0, 0, true);
                        sendCopyIntimationForSongsCopied(arrVideoFilesFromSDCard.length - 1);
                        stopSelf();
                    }
                } else {

//                    txtFileWriter.setText("Copying finished");
//                    Toast.makeText(HomeActivity.this, "All files transferred.", Toast.LENGTH_SHORT).show();

                }
            } else {
                Log.e("Error", "In writing video file...restarting");
                downloadAdsLocally();
            }
        }
    }

    public class CopyUnscheduledFromExternalStorage extends AsyncTask<String, String, String> {

        public File storageFile = null;
        public UnScheduledAdvertisements ad = null;
        public String copyingFileName = null;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();

            int songIndex = COPY_SONG_AT_INDEX + 1;
            Utilities.showToast(DownloadService.this, "UNSCHEDULED ADS DOWNLOAD STARTED");
            sendUnScheduledCopyIntimation(songIndex, unScheduledAdsToBeDownloaded.size(), false);
//            txtFileWriter.setText("Copying song " + songIndex + " of " + arrVideoFiles.size());
        }

        @Override
        protected String doInBackground(String... params) {

            String success = "0";
            long total = 0;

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

                FileOutputStream out = openFileOutput(copyingFileName, Context.MODE_PRIVATE);
                CipherOutputStream cos = new CipherOutputStream(out, decipher);

                Uri uri = Uri.fromFile(storageFile);


                InputStream in = getContentResolver().openInputStream(uri);
                long file_size = storageFile.length();

                byte[] buf = new byte[1024];
                int len;
                while ((len = in.read(buf)) > 0) {
                    total += len;
                    int progress = (int) ((total * 100) / file_size);
                    publishProgress("" + progress);
//                    out.write(buf, 0, len);
                    cos.write(buf, 0, len);
                    cos.flush();
                }
                cos.close();
                in.close();
//                out.close();
                success = "1";
            } catch (Exception e) {
                e.printStackTrace();
            }
            return success;
        }

        protected void onProgressUpdate(String... progress) {
            final int intProgress = Integer.parseInt(progress[0]);
            sendUpdate(intProgress);
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            if (result.equals("1")) {

                if (COPY_SONG_AT_INDEX < arrVideoFilesFromSDCard.length - 1) {

                    File downloadedFile = getFileStreamPath(this.copyingFileName);

                    ad.setStatus_Download(1);
                    ad.setAdvtFilePath(downloadedFile.getAbsolutePath());

                    new UnScheduledAdsManager(DownloadService.this).UnScheduledAdsDownloaded(ad);

                    if (arrVideoFilesFromSDCard.length - 1 > COPY_SONG_AT_INDEX &&
                            COPY_SONG_AT_INDEX < adsToBeDownloaded.size() - 1) {

                        COPY_SONG_AT_INDEX++;
                        downloadScheduledLocally();
                    } else {
                        Utilities.showToast(DownloadService.this, "SCHEDULED DOWNLOAD FINISHED");
                        // All songs from external storage have been downloaded
                        sendCopyIntimation(0, 0, true);
                        sendCopyIntimationForSongsCopied(arrVideoFilesFromSDCard.length - 1);
                        stopSelf();
                    }
                } else {

//                    txtFileWriter.setText("Copying finished");
//                    Toast.makeText(HomeActivity.this, "All files transferred.", Toast.LENGTH_SHORT).show();

                }
            } else {
                Log.e("Error", "In writing video file...restarting");
                downloadScheduledLocally();
            }
        }
    }
}