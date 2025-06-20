package com.alenka_smartmusicplayer.utils;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;

import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    //  HomeActivity hm=new HomeActivity();
    private static final String TAG = "FCM Service";

    public static String readFromFile(Context context) {

        String ret = "";
        String yourFilePath = context.getApplicationInfo().dataDir + "/app_mydir/" + "myfile.txt";
        File writeFile = new File(yourFilePath);
        try {

            if (writeFile != null) {
                FileReader inputStreamReader = new FileReader(writeFile);
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                String receiveString = "";
                StringBuilder stringBuilder = new StringBuilder();

                while ((receiveString = bufferedReader.readLine()) != null) {
                    stringBuilder.append(receiveString);
                }
                ret = stringBuilder.toString();
            }
        } catch (FileNotFoundException e) {
            Log.e("login activity", "File not found: " + e.toString());
        } catch (IOException e) {
            Log.e("login activity", "Can not read file: " + e.toString());
        }

        return ret;
    }

    @OptIn(markerClass = UnstableApi.class) @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        // TODO: Handle FCM messages here.
        // If the application is in the foreground handle both data and notification messages here.
        // Also if you intend on generating your own notifications as a result of a received FCM
        // message, here is where that should be initiated.
        Log.d(TAG, "From: " + remoteMessage.getFrom());
        Log.d(TAG, "Notification Message Body: " + remoteMessage.getNotification().getBody());
        String body = remoteMessage.getNotification().getBody();
        if (body != null) {
            try {
                JSONObject jsonObj = new JSONObject(body);
                String playtype = jsonObj.getString("playtype");
                String songid = jsonObj.getString("id");
                String type = jsonObj.getString("type");
                if (playtype.equals("Now") && type.equals("Song")) {
                    HomeActivity.getInstance().PlaySongFromWeb(songid);
                }
                if (playtype.equals("Next") && type.equals("Song")) {
                    HomeActivity.getInstance().PlaySongFromWebNext(songid);
                }
                if (playtype.equals("Now") && type.equals("Playlist")) {
                    HomeActivity.getInstance().PlayListFromWebNow(songid);
                }
                if (playtype.equals("Next") && type.equals("Playlist")) {
                    HomeActivity.getInstance().PlayListFromWebNext(songid);
                }
                if (playtype.equals("Skip")) {
                    HomeActivity.getInstance().playSong(false);
                }

                if (playtype.equals("Pause")) {
                    HomeActivity.getInstance().playPause();
                }

                if (playtype.equals("Play")) {
                    HomeActivity.getInstance().playPause();
                }
                if (playtype.equals("Stop")) {
                    HomeActivity.getInstance().stopWeb();
                }

            } catch (Exception e) {
                e.getCause();
            }
        }
        //MyNotificationManager.getInstance(this);
    }

    @Override
    public void onNewToken(@NonNull String s) {
        super.onNewToken(s);
        // String refreshedToken =FirebaseInstanceId.getInstance().getToken();
        Log.d(TAG, "Refreshed token: " + s);
        writeToFile(s);
        readFromFile(getApplicationContext());

    }

    public void writeToFile(String data) {
        // Get the directory for the user's public pictures directory.
        File mydir = getApplicationContext().getDir("mydir", Context.MODE_PRIVATE);
        if (!mydir.exists()) {
            mydir.mkdir();
            Log.d("App", " created directory");
        }
        File file = new File(mydir, "myfile.txt");
        try {
            FileOutputStream fOut = new FileOutputStream(file);
            OutputStreamWriter myOutWriter = new OutputStreamWriter(fOut);
            myOutWriter.append(data);
            myOutWriter.close();
            fOut.flush();
            fOut.close();
        } catch (IOException e) {
            Log.e("Exception", "File write failed: " + e.toString());
        }


    }
}
