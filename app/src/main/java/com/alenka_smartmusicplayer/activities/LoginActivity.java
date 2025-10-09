package com.alenka_smartmusicplayer.activities;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;

import com.alenka_smartmusicplayer.R;
import com.alenka_smartmusicplayer.api_manager.OkHttpUtil;
import com.alenka_smartmusicplayer.interfaces.PlaylistLoaderListener;
import com.alenka_smartmusicplayer.mediamanager.PlaylistManager;
import com.alenka_smartmusicplayer.utils.AlenkaMediaPreferences;
import com.alenka_smartmusicplayer.utils.AlertDialogManager;
import com.alenka_smartmusicplayer.utils.Constants;
import com.alenka_smartmusicplayer.utils.MyFirebaseMessagingService;
import com.alenka_smartmusicplayer.utils.SharedPreferenceUtil;
import com.alenka_smartmusicplayer.utils.Utilities;
import com.google.firebase.FirebaseApp;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends Activity implements View.OnClickListener,
        OkHttpUtil.OkHttpResponse, PlaylistLoaderListener {

    public static final String TAG = "LoginActivity";
    Context context = LoginActivity.this;
    Button btn_Submit;
    TextView tvCrLink;
    //  private final FirebaseIDService fb = new FirebaseIDService();
    ProgressDialog progressDialog;
    private EditText edit_username, edit_token;
    private String fbIdUpd = "";

    @Override
    public void tokenUpdatedOnServer() {

    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        FirebaseApp.initializeApp(this);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        edit_username = findViewById(R.id.edit_username);
        tvCrLink = findViewById(R.id.crtaccountlink);
        edit_token = findViewById(R.id.edit_tokenNo);

        btn_Submit = findViewById(R.id.btn_Submit);

        btn_Submit.setOnClickListener(this);
        tvCrLink.setOnClickListener(this);
        context.deleteDatabase("alenkplayer");
    }

    @Override
    public void onClick(View view) {

        switch (view.getId()) {
            case (R.id.btn_Submit): {
                submitButtonClickHandler();
            }
            break;

            case (R.id.crtaccountlink): {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
                finishAffinity();
            }
            break;

            default:
                break;
        }
    }

    private void submitButtonClickHandler() {

        if (!Utilities.isConnected()) {
            AlertDialogManager alertDialogManager = null;
            alertDialogManager.showAlertDialog(LoginActivity.this,
                    getString(R.string.login_internet_not_connected),
                    getString(R.string.login_connect_to_internet),
                    true);

            return;
        } else {

            String user_Name = edit_username.getText().toString();
            String token_ID = edit_token.getText().toString();

            if (user_Name.equals("")) {

                edit_username.setError(getString(R.string.login_enter_username));

            } else if (token_ID.equals("")) {

                edit_token.setError(getString(R.string.login_enter_token));
            } else {
                showDialogBox(true);
                loginUser();
            }
        }
    }

    @Override
    public void onResponse(String response, int tag) {

        if (response == null) {
            Utilities.showToast(LoginActivity.this, "Response returned null");
            return;
        }

        switch (tag) {
            case Constants.CHECK_USER_LOGIN_TAG: {
                handleLoginResponse(response);
            }
            break;

            case Constants.CHECK_USER_RIGHTS_TAG: {
                handleCheckDeviceIdResponse(response);
            }
            break;
        }
    }

    @Override
    public void onError(Exception e, int tag) {

    }

    private void loginUser() {

        String user_Name = edit_username.getText().toString();
        String token_ID = edit_token.getText().toString();

        try {
            JSONObject json = new JSONObject();

            json.put("DeviceId", Utilities.getDeviceID(context));
            json.put("TokenNo", token_ID);
            json.put("UserName", user_Name);
            json.put("PlayerType", Constants.PLAYER_TYPE);

            new OkHttpUtil(context, Constants.CHECK_USER_LOGIN, json.toString(),
                    LoginActivity.this, false,
                    Constants.CHECK_USER_LOGIN_TAG).
                    callRequest();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleLoginResponse(String response) {
        try {
            String Response = new JSONArray(response).getJSONObject(0).getString("Response");

            if (Response.equals("1")) {

                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TOKEN_ID, edit_token.getText().toString());

                checkDeviceIdOnServer();
            } else {
                showDialogBox(false);
                AlertDialog.Builder builder = new AlertDialog.Builder(
                        LoginActivity.this);
                builder.setTitle("Invalid");
                builder.setMessage("Please enter a valid username and license code");
                builder.setPositiveButton("OK",
                        (dialog, which) -> dialog.dismiss());
                AlertDialog dialog = builder.create();
                dialog.show();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void checkDeviceIdOnServer() {

        JSONObject json = new JSONObject();
        try {
            json.put("DeviceId", Utilities.getDeviceID(context));

            new OkHttpUtil(context, Constants.CHECK_USER_RIGHTS, json.toString(),
                    LoginActivity.this, false,
                    Constants.CHECK_USER_RIGHTS_TAG).
                    callRequest();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void updateFirebaseId() {
        JSONObject json = new JSONObject();
        try {
            json.put("TokenId", SharedPreferenceUtil.
                    getStringPreference(LoginActivity.this.context, Constants.TOKEN_ID));
            json.put("fcmId", fbIdUpd);

            Log.e(TAG, Utilities.getDeviceID(context));

            new OkHttpUtil(context, Constants.UpdateFcm, json.toString(),
                    LoginActivity.this, false,
                    Constants.CHECK_USER_RIGHTS_TAG).
                    execute();

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onUserLeaveHint() {
        LoginActivity.this.finish();
    }

 @OptIn(markerClass = UnstableApi.class) private void handleCheckDeviceIdResponse(String response) {

        try {
            String Response = new JSONArray(response).getJSONObject(0).getString("Response");
            String Left_Days = new JSONArray(response).getJSONObject(0).getString("LeftDays");
            String TokenID = new JSONArray(response).getJSONObject(0).getString("TokenId");

            int left_days = Integer.parseInt(Left_Days);

            if (Response.equals("1")) {

                String Cityid = new JSONArray(response).getJSONObject(0).getString("Cityid");
                String CountryId = new JSONArray(response).getJSONObject(0).getString("CountryId");
                String StateId = new JSONArray(response).getJSONObject(0).getString("StateId");
                String dfClientId = new JSONArray(response).getJSONObject(0).getString("dfClientId");
                String Firebaseid = new JSONArray(response).getJSONObject(0).getString("FcmId");
                String isStopControl = new JSONArray(response).getJSONObject(0).getString("IsStopControl");
                String playAzan = new JSONArray(response).getJSONObject(0).getString("IsPlayPrayerFile");
                String urlAzaan = new JSONArray(response).getJSONObject(0).getString("PrayerFileUrl");
                String beforepry = new JSONArray(response).getJSONObject(0).getString("TurnOffBefore");
                String afterpry = new JSONArray(response).getJSONObject(0).getString("TurnOffFor");
                String Username = new JSONArray(response).getJSONObject(0).getString("PlayerName");

                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Username, Username);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.DEVICE_ID, Utilities.getDeviceID(context));
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.DFCLIENT_ID, dfClientId);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TOKEN_ID, TokenID);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.City_ID, Cityid);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Country_ID, CountryId);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.State_Id, StateId);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Is_Stop_Control, isStopControl);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.Is_PlayAzan, playAzan);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.AzanUrl, urlAzaan);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TurnoffBef, beforepry);
                SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TurnoffFor, afterpry);
                try {
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("Tokenid", SharedPreferenceUtil.
                            getStringPreference(LoginActivity.this.context, Constants.TOKEN_ID));

                    new OkHttpUtil(context, Constants.CHECK_TOKEN_PUBLISH, jsonObject.toString(),
                            LoginActivity.this, false,
                            Constants.CHECK_TOKEN_PUBLISH_TAG).
                            callRequest();


                } catch (Exception e) {
                    e.printStackTrace();
                }
                fbIdUpd = MyFirebaseMessagingService.readFromFile(getApplicationContext());
                if (!Firebaseid.equals(fbIdUpd)) {
                    updateFirebaseId();
                }
                /*if (left_days >= 2 && left_days <= 7) {

                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);

                    // set title
                    alertDialogBuilder.setTitle(getResources().getString(R.string.app_name));

                    // set dialog message
                    alertDialogBuilder
                            .setMessage(left_days + " days left to renewal of subscription.Pay immediately  to keep your Music Online.")
                            .setCancelable(false)
                            .setPositiveButton("OK",
                                    new DialogInterface.OnClickListener() {
                                        public void onClick(DialogInterface dialog,
                                                            int id) {

                                            new PlaylistManager(context, LoginActivity.this).getPlaylistsFromServer();
                                        }
                                    });

                    // create alert dialog
                    AlertDialog alertDialog = alertDialogBuilder.create();

                    // show it
                    alertDialog.show();
                } else*/
                if (left_days == 1) {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);

                    // set title
                    alertDialogBuilder.setTitle(getResources().getString(R.string.app_name));

                    // set dialog message
                    alertDialogBuilder
                            .setMessage(left_days + " day left to renewal of subscription.Pay immediately  to keep your Music Online.")
                            .setCancelable(false)
                            .setPositiveButton("OK",
                                    (dialog, id) -> new PlaylistManager(context, LoginActivity.this).getPlaylistsFromServer());

                    // create alert dialog
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                } else if (left_days == 0) {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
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
                    alertDialog.show();
                } else {

                    new PlaylistManager(context, LoginActivity.this).getPlaylistsFromServer();

                }
            } else if (Response.equals("0")) {
                if (left_days < 0) {
                    AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(
                            context);

                    // set title
                    alertDialogBuilder.setTitle(getResources().getString(R.string.app_name));

                    // set dialog message
                    alertDialogBuilder
                            .setMessage(" Music Player is Expired. Please connect your vendor !!. Your player id: " + TokenID)
                            .setCancelable(false)
                            .setPositiveButton("OK",
                                    (dialog, id) -> {
                                        dialog.dismiss();
                                        finish();
                                    });

                    // create alert dialog
                    AlertDialog alertDialog = alertDialogBuilder.create();
                    // show it
                    alertDialog.show();
                } else {
                    SharedPreferenceUtil.setStringPreference(context, AlenkaMediaPreferences.TOKEN_ID, "");
                    startActivity(new Intent(LoginActivity.this,
                            HomeActivity.class));
                    finish();
                }
            }

        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        showDialogBox(false);
    }

    @Override
    public void startedGettingPlaylist() {
        showDialogBox(true);
    }

    @OptIn(markerClass = UnstableApi.class) @Override
    public void finishedGettingPlaylist() {
        showDialogBox(false);
        startActivity(new Intent(LoginActivity.this, HomeActivity.class));
        finish();
    }

    @Override
    public void errorInGettingPlaylist(final Exception e) {
        Utilities.showToast(LoginActivity.this, e.getLocalizedMessage());
        showDialogBox(false);
    }

    @Override
    public void recordSaved(boolean isSaved) {

    }

    private void showDialogBox(final boolean shouldShow) {

        Handler mainHandler = new Handler(context.getMainLooper());

        Runnable myRunnable = () -> {
            if (shouldShow) {
                if (progressDialog == null) {
                    progressDialog = new ProgressDialog(LoginActivity.this);
                    progressDialog.setMessage("Syncing Songs...");
                    progressDialog.setCancelable(false);
                    progressDialog.show();
                } else {
                    progressDialog.show();
                }
            } else {

                if (progressDialog != null)
                    progressDialog.dismiss();
            }
        };
        mainHandler.post(myRunnable);
    }
}