package com.alenkasmartaudioplayer.activities;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.OptIn;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.media3.common.util.UnstableApi;

import com.alenkasmartaudioplayer.R;
import com.alenkasmartaudioplayer.api_manager.DownloadService;
import com.alenkasmartaudioplayer.api_manager.OkHttpUtil;
import com.alenkasmartaudioplayer.database.PlaylistDataSource;
import com.alenkasmartaudioplayer.interfaces.PlaylistLoaderListener;
import com.alenkasmartaudioplayer.mediamanager.PlaylistManager;
import com.alenkasmartaudioplayer.utils.AlenkaMediaPreferences;
import com.alenkasmartaudioplayer.utils.ConnectivityReceiver;
import com.alenkasmartaudioplayer.utils.Constants;
import com.alenkasmartaudioplayer.utils.FileUtil;
import com.alenkasmartaudioplayer.utils.MyFirebaseMessagingService;
import com.alenkasmartaudioplayer.utils.SharedPreferenceUtil;
import com.alenkasmartaudioplayer.utils.StorageUtils;
import com.alenkasmartaudioplayer.utils.Utilities;
import com.google.firebase.FirebaseApp;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.orhanobut.logger.AndroidLogAdapter;
import com.orhanobut.logger.Logger;
import com.razzaghimahdi78.dotsloading.circle.LoadingCircleRotation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Splash_Activity extends Activity implements ConnectivityReceiver.ConnectivityReceiverListener,
        OkHttpUtil.OkHttpResponse, PlaylistLoaderListener {

    private static final String TAG = "Splash Activity";
    private final int SPLASH_DISPLAY_LENGTH = 2000;
    Context context = Splash_Activity.this;
    TextView txtTokenId, txtCurrentTask;
    PlaylistDataSource pd;
    ArrayList<String> permissions = new ArrayList<>();
    LoadingCircleRotation progress;

    //  UsbManager mUsbManager = null;

   /* private final BroadcastReceiver mUsbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (UsbManager.ACTION_USB_DEVICE_DETACHED.equals(action)) {
                synchronized (this) {
                    UsbDevice device = (UsbDevice) intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);

                    if (device != null) {
                        Log.e("1", "DE-ATTACHED-" + device);
                    }
                }
            }

            if (UsbManager.ACTION_USB_DEVICE_ATTACHED.equals(action)) {
                synchronized (this) {
                    UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                    if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {

                        if (device != null) {
                            Log.e("1", "ATTACHED-" + device);
                        }
                    } else {
                        PendingIntent mPermissionIntent;
                        mPermissionIntent = PendingIntent.getBroadcast(Splash_Activity.this, 0, new Intent(ACTION_USB_PERMISSION), PendingIntent.FLAG_ONE_SHOT);
                        mUsbManager.requestPermission(device, mPermissionIntent);

                    }

                }
            }

            if (ACTION_USB_PERMISSION.equals(action)) {
                synchronized (this) {
                    UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
                    if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {

                        if (device != null) {
                            Log.e("1", "PERMISSION-" + device);
                        }
                    }

                }
            }

        }
    };*/

    //  private final FirebaseIDService fb = new FirebaseIDService();
    private String fbIdUpd = "";

    @Override
    public void tokenUpdatedOnServer() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_splash_);
        FirebaseApp.initializeApp(this);
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(true);

        Logger.addLogAdapter(new AndroidLogAdapter());
        clearCache();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        pd = new PlaylistDataSource(this);
        txtTokenId = findViewById(R.id.txtTokenId);

        txtCurrentTask = findViewById(R.id.txtCurrentProgress);

        progress = findViewById(R.id.spinner);

        /*progress.recreateWithParams(Splash_Activity.this,DialogUtils.getColor(this, R.color.colorPrimaryDark),60,true);*/

        progress.setVisibility(View.VISIBLE);
        String token = SharedPreferenceUtil.getStringPreference(context, Constants.TOKEN_ID);
        String tokenName = SharedPreferenceUtil.getStringPreference(context, AlenkaMediaPreferences.Username);
        if (!token.isEmpty() && token.length() > 0) {
            txtTokenId.setText(token + " " + tokenName);
        } else {
            txtTokenId.setText("");
        }

        if (false) {
            List<StorageUtils.StorageInfo> list = StorageUtils.getStorageList();

            if (list.size() > 1) {

                try {
                    File root = new File(list.get(1).path, "Notes");
                    if (!root.exists()) {
                        root.mkdirs();
                    }
                    File gpxFile = new File(root, "LOve");
                    FileWriter writer = new FileWriter(gpxFile);
                    writer.append("This is a test file");
                    writer.flush();
                    writer.close();
                    Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show();
                } catch (IOException e) {
                    e.printStackTrace();
                }


                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.setType("video/mp4");
                intent.putExtra(Intent.EXTRA_TITLE, "LOVE");
                startActivityForResult(intent, 11);

                File[] pathsss = getExternalFilesDirs(null);

                if (pathsss.length > 1) {

                    File usbDrive = pathsss[1];

                    String pathToUsb = usbDrive.getAbsolutePath();

                    String[] components = pathToUsb.split("/");

                    if (components.length > 2) {

                        String storage = components[1];
                        String driveName = components[2];

                        String finalPath = "/" + storage + "/" + driveName + "/" + "AlenkaMedia";
                        File file = new File(finalPath);

                        if (file.exists()) {
                            Log.e(TAG, file.getAbsolutePath());
                        }
                    }
                }


                String m_sdcardDirectory = list.get(1).path;

                Log.e(TAG, m_sdcardDirectory);

                String path = m_sdcardDirectory + "/AlenkaMedia";

                Log.e("Files", "Path: " + path);

                File directory = new File(path);

                File[] files = directory.listFiles();

                Log.d("Files", "Size: " + files.length);

                for (int i = 0; i < files.length; i++) {
                    Log.d("Files", "FileName:" + files[i].getName());
                }
            }

            return;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        try {
            String sessionId = getIntent().getStringExtra("LauchType");
           // Utilities.showToast(context,sessionId);
            if(sessionId==null)
            {
                sessionId="";
               // Utilities.showToast(context,"nullval"+sessionId);

            }
            else {
                //Utilities.showToast(context,"Starts in 70 sec after Reboot");
            }
            if(sessionId.equals("123")) {

                new CountDownTimer(120000, 1000) {

                    public void onTick(long millisUntilFinished) {
                    }

                    public void onFinish() {
                        check();
                    }
                }.start();
            }
            else {
                stopService(new Intent(Splash_Activity.this, DownloadService.class));
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    checkUserRights();
                } else {
                    if (checkPermissions().size() > 0) {
                        ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), 100);
                    } else {

                        checkUserRights();
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void check()
    {
        stopService(new Intent(Splash_Activity.this, DownloadService.class));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            checkUserRights();
        } else {
            if (checkPermissions().size() > 0) {
                ActivityCompat.requestPermissions(this, permissions.toArray(new String[0]), 100);
            } else {

                checkUserRights();
            }
        }
    }

    private void clearCache() {
        try {
            File dir = context.getCacheDir();
            FileUtil.deleteDir(dir);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 111) {

            String folderLocation = data.getExtras().getString("data");
            Log.i("folderLocation", folderLocation);
        } else if (requestCode == 100) {
            checkUserRights();
        }
    }

    @Override
    public void onNetworkConnectionChanged(boolean isConnected) {

    }

    private ArrayList<String> checkPermissions() {

        boolean hasWritePermission =false;
        boolean hasReadPermission = false;
        boolean hasReadAudioPer = false;

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            //hasReadImagePer = (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED);
          //  hasReadVideoPer = (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED);
            hasReadAudioPer = (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_AUDIO) == PackageManager.PERMISSION_GRANTED);
        }else{
             hasWritePermission = (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED);
             hasReadPermission = (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED);
        }


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (!hasReadAudioPer) {
                permissions.add(Manifest.permission.READ_MEDIA_AUDIO);
            }
        }else{
            if (!hasWritePermission) {
                permissions.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            }
            if (!hasReadPermission) {
                permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
            }
        }

        return permissions;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions1, int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions1, grantResults);

        permissions.clear();

        if (!checkPermissions().isEmpty()) {

            ActivityCompat.requestPermissions(this, permissions.toArray(new String[permissions.size()]), 100);

        } else {

            checkUserRights();
        }
    }

    @OptIn(markerClass = UnstableApi.class) private void checkUserRights() {
        if (Utilities.isConnected()) {
            new Handler().postDelayed(() -> checkDeviceIdOnServer(), SPLASH_DISPLAY_LENGTH);
        } else {
            String deviceID = SharedPreferenceUtil.getStringPreference(context, AlenkaMediaPreferences.DEVICE_ID);
            if (deviceID.equals("")) {
                showDialogBox();
            } else {
                new Handler().postDelayed(() -> {
                    progress.setVisibility(View.GONE);
                    Intent intent = new Intent(Splash_Activity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                }, SPLASH_DISPLAY_LENGTH);

            }
        }
    }

    private void checkDeviceIdOnServer() {
        progress.setVisibility(View.VISIBLE);
        txtCurrentTask.setText("Checking device ID");
        JSONObject json = new JSONObject();
        Log.e("Device Id",Utilities.getDeviceID(context));

        try {
            json.put("DeviceId", Utilities.getDeviceID(context));
            Log.e(TAG, Utilities.getDeviceID(context));

            new OkHttpUtil(context, Constants.CHECK_USER_RIGHTS, json.toString(),
                    Splash_Activity.this, false,
                    Constants.CHECK_USER_RIGHTS_TAG).
                    callRequest();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onResponse(String response, int tag) {
        if (response == null) {
            Utilities.showToast(Splash_Activity.this, "Response returned null");
            return;
        }

        if (tag == Constants.CHECK_USER_RIGHTS_TAG) {
            handleCheckDeviceIdResponse(response);
        }
    }

    @OptIn(markerClass = UnstableApi.class) @Override
    public void onError(Exception e, int tag) {
        if (tag == Constants.CHECK_USER_RIGHTS_TAG) {
            String deviceID = SharedPreferenceUtil.getStringPreference(context, AlenkaMediaPreferences.DEVICE_ID);
            if (deviceID.equals("")) {
                showDialogBox();
            } else {
                /*Start the app in offline mode.*/
                new Handler(Looper.getMainLooper()).postDelayed(() -> {
                    progress.setVisibility(View.GONE);
                    Intent intent = new Intent(Splash_Activity.this, HomeActivity.class);
                    startActivity(intent);
                    finish();
                }, SPLASH_DISPLAY_LENGTH);
            }
        }
        e.printStackTrace();
    }

    private void updateFirebaseId() {
        JSONObject json = new JSONObject();
        try {
            json.put("TokenId", SharedPreferenceUtil.
                    getStringPreference(Splash_Activity.this.context, Constants.TOKEN_ID));
            json.put("fcmId", fbIdUpd);

            Log.e(TAG, Utilities.getDeviceID(context));
            new OkHttpUtil(context, Constants.UpdateFcm, json.toString(),
                    Splash_Activity.this, false,
                    Constants.UpdateFcm_TAG).
                    execute();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @OptIn(markerClass = UnstableApi.class) private void handleCheckDeviceIdResponse(String response) {
        try {
            if (response.equals("[]")) {
                Intent intent = new Intent(Splash_Activity.this, HomeActivity.class);
                startActivity(intent);
                finish();
                return;
            }

            String Response = new JSONArray(response).getJSONObject(0).getString("Response");
            String Left_Days = new JSONArray(response).getJSONObject(0).getString("LeftDays");
            String TokenID = new JSONArray(response).getJSONObject(0).getString("TokenId");

            int left_days = Integer.parseInt(Left_Days);

            if (Response.equals("1")) {

                String Cityid = new JSONArray(response).getJSONObject(0).getString("Cityid");
                String CountryId = new JSONArray(response).getJSONObject(0).getString("CountryId");

                String StateId = new JSONArray(response).getJSONObject(0).getString("StateId");
                String dfClientId = new JSONArray(response).getJSONObject(0).getString("dfClientId");
                String isStopControl = new JSONArray(response).getJSONObject(0).getString("IsStopControl");
                String Firebaseid = new JSONArray(response).getJSONObject(0).getString("FcmId");
                String Username = new JSONArray(response).getJSONObject(0).getString("PlayerName");
                String Licensecode = new JSONArray(response).getJSONObject(0).getString("LicenseCode");
                String email = new JSONArray(response).getJSONObject(0).getString("RegsiterEmail");
                String paymentmode = new JSONArray(response).getJSONObject(0).getString("PaymentMode");
                String playAzan = new JSONArray(response).getJSONObject(0).getString("IsPlayPrayerFile");
                String urlAzaan = new JSONArray(response).getJSONObject(0).getString("PrayerFileUrl");
                String beforepry = new JSONArray(response).getJSONObject(0).getString("TurnOffBefore");
                String afterpry = new JSONArray(response).getJSONObject(0).getString("TurnOffFor");

                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.DEVICE_ID, Utilities.getDeviceID(context));
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.DFCLIENT_ID, dfClientId);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TOKEN_ID, TokenID);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.City_ID, Cityid);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Country_ID, CountryId);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.State_Id, StateId);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Is_Stop_Control, isStopControl);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.licensecode, Licensecode);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Username, Username);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Registeremail, email);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Paymentmode, paymentmode);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Is_PlayAzan, playAzan);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.AzanUrl, urlAzaan);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TurnoffBef, beforepry);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TurnoffFor, afterpry);
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("Tokenid", SharedPreferenceUtil.
                            getStringPreference(Splash_Activity.this.context, Constants.TOKEN_ID));

                    new OkHttpUtil(context, Constants.CHECK_TOKEN_PUBLISH, jsonObject.toString(),
                            Splash_Activity.this, false,
                            Constants.CHECK_TOKEN_PUBLISH_TAG).
                            callRequest();

                } catch (Exception e) {
                    e.printStackTrace();
                }
                fbIdUpd = MyFirebaseMessagingService.readFromFile(getApplicationContext());

                if (!Firebaseid.equals(fbIdUpd)) {
                    updateFirebaseId();
                }
                new PlaylistManager(context, Splash_Activity.this).getPlaylistsFromServer();

               /* if (left_days >= 2 && left_days <= 7) {

                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);

                    // set title
                    alertDialogBuilder.setTitle(getResources().getString(R.string.app_name));

                    // set dialog message
                    alertDialogBuilder
                            .setMessage(left_days + " days left to renewal of subscription.Pay immediately  to keep your Music Online.")
                            .setCancelable(false)
                            .setPositiveButton("OK",
                                    (dialog, id) -> new PlaylistManager(context, Splash_Activity.this).getPlaylistsFromServer()
                            );

                    // create alert dialog
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                } else*/
               // if (left_days == 1) {
                   /* AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);

                    // set title
                    alertDialogBuilder.setTitle(getResources().getString(R.string.app_name));

                    // set dialog message
                    alertDialogBuilder
                            .setMessage(left_days + " day left to renewal of subscription.Pay immediately  to keep your Music Online.")
                            .setCancelable(false)
                            .setPositiveButton("OK",
                                    (dialog, id) -> new PlaylistManager(context, Splash_Activity.this).getPlaylistsFromServer());

                    // create alert dialog
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();*/
              //  } else if (left_days == 0) {
                    /*AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);

                    // set title
                    alertDialogBuilder.setTitle(getResources().getString(R.string.app_name));

                    // set dialog message
                    alertDialogBuilder
                            .setMessage("Last day left to renewal of subscription.Pay immediately  to keep your Music Online.")
                            .setCancelable(false)
                            .setPositiveButton("OK",
                                    (dialog, id) -> {

                                    });

                    // create alert dialog
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();*/
               // }

            }
            else
            {
                if (Response.equals("0")) {
                    SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TOKEN_ID, "");
                    progress.setVisibility(View.GONE);
                    txtTokenId.setText("");
                    Intent login = new Intent(context,
                            LoginActivity.class);
                    startActivity(login);
                    finish();
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
    }

    @Override
    protected void onStop() {
        super.onStop();
    }

    private void showDialogBox() {

        Handler handler = new Handler(Splash_Activity.this.getMainLooper());
        handler.post(() -> {

            AlertDialog alertDialog = new AlertDialog.Builder(
                    Splash_Activity.this).create();

            // Setting Dialog Title
            alertDialog.setTitle("Internet Connection Error");

            // Setting Dialog Message
            alertDialog.setMessage("Please connect to working Internet connection!");

            // Setting OK Button
            alertDialog.setButton("OK", (dialog, which) -> {
                // Write your code here to execute after dialog closed
                finish();
            });

            // Showing Alert Message
            alertDialog.show();
        });
    }

    @Override
    public void startedGettingPlaylist() {
        try {
            Handler mainHandler = new Handler(context.getMainLooper());

            Runnable myRunnable = () -> {
                progress.setVisibility(View.VISIBLE);
                txtCurrentTask.setText("Getting Songs...");
            };
            mainHandler.post(myRunnable);
        } catch (Exception e) {
            startedGettingPlaylist();
            e.getCause();
        }
    }

    @OptIn(markerClass = UnstableApi.class) @Override
    public void finishedGettingPlaylist() {
        try {

            Handler mainHandler = new Handler(context.getMainLooper());

            Runnable myRunnable = () -> {
                progress.setVisibility(View.GONE);
                txtCurrentTask.setText("");
                startActivity(new Intent(Splash_Activity.this, HomeActivity.class));

            };
            mainHandler.post(myRunnable);
        } catch (Exception e) {
            e.getCause();
        }

    }

    @Override
    public void errorInGettingPlaylist(final Exception e) {

        Utilities.showToast(Splash_Activity.this, e.getLocalizedMessage());

    }

    @Override
    public void recordSaved(boolean isSaved) {

    }

    @Override
    protected void onUserLeaveHint() {
        super.onUserLeaveHint();
        Splash_Activity.this.finish();
    }
}
