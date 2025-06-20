package com.alenka_smartmusicplayer.api_manager;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.koushikdutta.ion.Ion;
import com.orhanobut.logger.Logger;

import java.io.IOException;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Created by ADD on 23-04-2016.
 */
public class OkHttpUtil extends AsyncTask<Void, Void, Void> {

    public static final MediaType JSON
            = MediaType.parse("application/json; charset=utf-8");
    private final String json;
    private final String url;
    private final int tag;
    private final String TAG = "OkHttpUtil";
    private final OkHttpResponse listener;
    boolean isProgress = true;
    OkHttpClient client = new OkHttpClient();
    Context cntxt;
    private String response;

    public OkHttpUtil(Context cntxt, String url, String json, OkHttpResponse listener, boolean isProgress, int tag) {
        this.cntxt = cntxt;
        this.url = url;
        this.json = json;
        this.isProgress = isProgress;
        this.listener = listener;
        this.tag = tag;

        Log.e(TAG, url + "\n" + json);
    }

    @Override
    protected Void doInBackground(Void... params) {
        if (json == null) {
            try {
                response = run(url);
            } catch (Exception e) {
                Log.e(TAG, "EXCEPTION OCCURRED");
                e.printStackTrace();
                listener.onError(e, this.tag);
            }
        } else {
            try {
                response = post(url, json);

            } catch (IOException e) {

                Log.e(TAG, "EXCEPTION OCCURRED");
                e.printStackTrace();
                listener.onError(e, this.tag);
            }
        }
        return null;
    }

    public void callRequest() {

        Ion.with(this.cntxt)
                .load(this.url)
                .setHeader("Content-Type", "application/json")
                .setStringBody(OkHttpUtil.this.json)
                .asString()
                .setCallback((e, result) -> {
                    if (e != null) {
                        Log.e(TAG, "Call error " + OkHttpUtil.this.url + " " + OkHttpUtil.this.json);
                        e.printStackTrace();
                        listener.onError(e, OkHttpUtil.this.tag);
                        return;
                    }

                    if (result != null) {

                        Logger.v("Call success for " + OkHttpUtil.this.url);
                        Logger.json(OkHttpUtil.this.json);
                        Logger.json(result);

                        response = result;
                            listener.onResponse(result, OkHttpUtil.this.tag);
                    }
                });
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
    }

    @Override
    protected void onPostExecute(Void aVoid) {
        super.onPostExecute(aVoid);

        if (response != null) {

            Logger.v("Call success for " + OkHttpUtil.this.url);
            Logger.json(OkHttpUtil.this.json);
            Logger.json(response);
        }
        listener.onResponse(response, this.tag);
    }

    String run(String url) throws IOException {
        Request request = new Request.Builder()
                .url(url)
                .build();

        Response response = client.newCall(request).execute();
        return response.body().string();
    }

    String post(String url, String json) throws IOException {
        RequestBody body = RequestBody.create(JSON, json);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .build();
        Response response = client.newCall(request).execute();
        return response.body().string();
    }

    public interface OkHttpResponse {

        void onResponse(String response, int tag);

        void onError(Exception e, int tag);
    }

}
