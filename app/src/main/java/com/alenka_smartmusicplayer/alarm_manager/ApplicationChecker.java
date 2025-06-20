package com.alenka_smartmusicplayer.alarm_manager;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.OptIn;
import androidx.core.app.NotificationCompat;
import androidx.media3.common.util.UnstableApi;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.alenka_smartmusicplayer.activities.Splash_Activity;
import com.alenka_smartmusicplayer.utils.Utilities;

import java.util.List;

/**
 * Created by love on 22/7/18.
 */

public class ApplicationChecker extends Service {

    static final String TAG = ApplicationChecker.class.getSimpleName();
    private static int CHECK_TIME = 300000;
    private Handler mHandler = null;
    private HandlerThread mHandlerThread = null;

    public ApplicationChecker() {
    }

    @Override
    public IBinder onBind(Intent intent) {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    public void onCreate() {
        // code to execute when the service is first created
        super.onCreate();
        Log.d(TAG, "Service Started.");
        mHandlerThread = new HandlerThread("HandlerThread");
        mHandlerThread.start();
        mHandler = new Handler(mHandlerThread.getLooper());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Intent broadcastIntent = new Intent(this, ApplicationChecker.class);
        sendBroadcast(broadcastIntent);
    }

    @SuppressLint("ForegroundServiceType")
    @Override
    public int onStartCommand(Intent intent, int flags, int startid) {
        startForeground();
        mHandler.postDelayed(runnable, CHECK_TIME);
        return START_STICKY;
    }

    @OptIn(markerClass = UnstableApi.class) protected Boolean isAppRunning() {
        ActivityManager activityManager = (ActivityManager) getBaseContext().getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> tasks = activityManager.getRunningTasks(Integer.MAX_VALUE);

        /*
        In case of any failure we assume the app is running.
         */
        if (tasks == null) {
            return true;
        }

        for (ActivityManager.RunningTaskInfo task : tasks) {

            if (Splash_Activity.class.getCanonicalName().equalsIgnoreCase(task.baseActivity.getClassName()) ||
                    HomeActivity.class.getCanonicalName().equalsIgnoreCase(task.baseActivity.getClassName()))
                return true;

        }

        return false;
    }

    @SuppressLint("ForegroundServiceType")
    private void startForeground() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            String NOTIFICATION_CHANNEL_ID = getPackageName();
            String channelName = "Audio background service";
            NotificationChannel channel = new NotificationChannel(NOTIFICATION_CHANNEL_ID, channelName, NotificationManager.IMPORTANCE_LOW);
            NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            manager.createNotificationChannel(channel);
            NotificationCompat.Builder builder = new NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID);
            Notification notification = builder.setOngoing(true)
                    .setContentTitle("Audio service")
                    .setContentText("Running in the background.")
                    .setSmallIcon(R.drawable.logoupd)
                    .setPriority(Notification.PRIORITY_DEFAULT)
                    .setCategory(Notification.CATEGORY_SERVICE)
                    .build();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(2, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC);
            }else
                startForeground(2, notification);
        } else {
            startForeground(1, new Notification());
        }

    }    Runnable runnable = new Runnable() {
        @Override
        public void run() {

            ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
            List<ActivityManager.RunningAppProcessInfo> runningAppProcessInfo = am.getRunningAppProcesses();

            if (runningAppProcessInfo != null) {
                Log.d(TAG, "Currently running activities" + runningAppProcessInfo.size());
                boolean isApplicationRunning = false;

                String appRunningStatus = "App is in state ";

                if (isAppRunning()) {
                    Log.d(TAG, "App is in running state = ");
                    isApplicationRunning = true;
                    appRunningStatus += "Running";
                } else {
                    appRunningStatus += "Not Running";
                }

                Utilities.showToast(ApplicationChecker.this, appRunningStatus);

                if (!isApplicationRunning) {
                    Context ctx = ApplicationChecker.this; // or you can replace **'this'** with your **ActivityName.this**
                    Intent i = ctx.getPackageManager().getLaunchIntentForPackage("com.alenka_smartmusicplayer");
                    ctx.startActivity(i);
                }
            }

            mHandler.postDelayed(runnable, CHECK_TIME);
        }
    };




}
