package com.alenka_smartmusicplayer.utils;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.util.Log;

import androidx.annotation.OptIn;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;

import com.alenka_smartmusicplayer.activities.HomeActivity;
import com.devbrackets.android.exomedia.ui.widget.VideoView;


/**
 * Created by love on 28/2/18.
 */

public class MediaPlayerUtils {

    public final static long CROSSFADE_DURATION = 5000;
    private static final String TAG = MediaPlayerUtils.class.getSimpleName();

    public static void fadeIn(final VideoView videoView, final ExoPlayer exoPlayer, final Context context) {

        final float deviceVolume = 1.0f;

        final Handler h = new Handler();

        h.postDelayed(new Runnable() {

            private float time = 0.0f;
            private float volume = 0.0f;

            @OptIn(markerClass = UnstableApi.class) @Override
            public void run() {

                boolean isPlayerMuted = false;

                if (context instanceof HomeActivity) {

                    HomeActivity homeActivity = (HomeActivity) context;
                    isPlayerMuted = homeActivity.btnVolume.isSelected();
                }

                if (isPlayerMuted) {

                    if (videoView != null)
                        videoView.setVolume(0f);

                    if (exoPlayer != null)
                        exoPlayer.setVolume(0f);


                } else {

                    time += 50;
                    volume = (deviceVolume * time) / CROSSFADE_DURATION;

                    if (videoView != null)
                        videoView.setVolume(volume);

                    if (exoPlayer != null)
                        exoPlayer.setVolume(volume);

                }

                if (time < CROSSFADE_DURATION)
                    h.postDelayed(this, 100);
            }
        }, 100);
    }

    public static void fadeOutForVideoPlayer(final VideoView videoView, final ExoPlayer exoPlayer, final Context context) {
        {

            final float deviceVolume = 1.0f;

            final Handler h = new Handler();

            h.postDelayed(new Runnable() {
                private float time = CROSSFADE_DURATION;
                private float volume = 0.0f;

                @OptIn(markerClass = UnstableApi.class) @Override
                public void run() {

                    boolean isPlayerMuted = false;

                    if (context instanceof HomeActivity) {

                        HomeActivity homeActivity = (HomeActivity) context;
                        isPlayerMuted = homeActivity.btnVolume.isSelected();
                    }

                    if (isPlayerMuted) {

                        if (videoView != null)
                            videoView.setVolume(0f);

                        if (exoPlayer != null)
                            exoPlayer.setVolume(0f);
                    } else {

                        time -= 150;
                        volume = (deviceVolume * time) / CROSSFADE_DURATION;

                        //Log.e(TAG,"Setting volume for fade out ->" + volume);

                        if (videoView != null)
                            videoView.setVolume(volume);

                        if (exoPlayer != null)
                            exoPlayer.setVolume(volume);
                    }

                    if (time > 0)
                        h.postDelayed(this, 100);  // 1 second delay (takes millis)
                }
            }, 100);

        }
    }

    public static void fadeOut(final VideoView videoView, final ExoPlayer exoPlayer, final Context context) {
        {

            final float deviceVolume = getDeviceVolume(context);

            final Handler h = new Handler();

            h.postDelayed(new Runnable() {
                private float time = CROSSFADE_DURATION;
                private float volume = 0.0f;

                @OptIn(markerClass = UnstableApi.class) @Override
                public void run() {

                    boolean isPlayerMuted = false;

                    if (context instanceof HomeActivity) {

                        HomeActivity homeActivity = (HomeActivity) context;
                        isPlayerMuted = homeActivity.btnVolume.isSelected();
                    }

                    if (isPlayerMuted) {

                        if (videoView != null)
                            videoView.setVolume(0f);

                        if (exoPlayer != null)
                            exoPlayer.setVolume(0f);
                    } else {

                        time -= 100;
                        volume = (deviceVolume * time) / CROSSFADE_DURATION;

                        Log.e(TAG, "Setting volume for fade out ->" + volume);

                        if (videoView != null)
                            videoView.setVolume(volume);

                        if (exoPlayer != null)
                            exoPlayer.setVolume(volume);
                    }

                    if (time > 0)
                        h.postDelayed(this, 100);  // 1 second delay (takes millis)
                }
            }, 100);

        }
    }

    public static float getDeviceVolume(Context context) {


        if (true) {

            AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

            int volumeLevel = audio.getStreamVolume(AudioManager.STREAM_MUSIC);

            return (float) volumeLevel;
        }

        AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        int volumeLevel = audio.getStreamVolume(AudioManager.STREAM_MUSIC);
        int maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        return (float) volumeLevel / maxVolume;
    }
}
