package com.alenka_smartmusicplayer.exomediaplayer;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;

import androidx.media3.common.MediaItem;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.datasource.DataSource;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.source.MediaSource;
import androidx.media3.exoplayer.source.ProgressiveMediaSource;
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector;
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter;
import androidx.media3.extractor.DefaultExtractorsFactory;
import androidx.media3.extractor.ExtractorsFactory;

import com.alenka_smartmusicplayer.utils.MediaPlayerUtils;

import java.io.File;
import java.security.MessageDigest;
import java.util.Arrays;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
@UnstableApi public class FadingMediaPlayer {

    private static final String TAG = FadingMediaPlayer.class.getSimpleName();
    Context mContext;
    String mSongPath;
    ExoPlayer exoPlayer;
    MediaSource videoSource;
    FadingMediaPlayerListener fadingMediaPlayerListener;
    DefaultBandwidthMeter bandwidthMeter;
    DataSource.Factory dataSourceFactory;
    ExtractorsFactory extractorsFactory = new DefaultExtractorsFactory();

    Handler mHandler = new Handler();
    private int fadingMediaPlayerSeekCount = 0;

    public FadingMediaPlayer(Context context, FadingMediaPlayerListener fadingMediaPlayerListener) {
        this.mContext = context;
        this.fadingMediaPlayerListener = fadingMediaPlayerListener;
        init();
    }

    private void init() {

        bandwidthMeter = new DefaultBandwidthMeter.Builder(mContext).build();
        dataSourceFactory = new EncryptedFileDataSourceFactory(getDecipher(), getSecretSpec(), null, bandwidthMeter);
        try {

           /* RenderersFactory renderersFactory = new DefaultRenderersFactory(this.mContext,
                    null, DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF);

            exoPlayer = ExoPlayerFactory.newSimpleInstance(renderersFactory, new DefaultTrackSelector());*/

            DefaultRenderersFactory renderersFactory = new DefaultRenderersFactory(this.mContext)
                    .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF);

            // Create ExoPlayer instance with the updated RenderersFactory
            exoPlayer = new ExoPlayer.Builder(mContext)
                    .setRenderersFactory(renderersFactory)
                    .setTrackSelector(new DefaultTrackSelector(mContext))
                    .build();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private Cipher getDecipher() {

        Cipher decipher = null;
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
            decipher = Cipher.getInstance("AES");
            decipher.init(Cipher.DECRYPT_MODE, secretKeySpec);

        } catch (Exception e) {
            e.printStackTrace();
        }
        return decipher;
    }

    private SecretKeySpec getSecretSpec() {

        SecretKeySpec secretKeySpec = null;

        try {

            String username = "bob@google.org";
            String password = "Password1";
            String secretID = "BlahBlahBlah";
            String SALT2 = "deliciously salty";

            byte[] key = (SALT2 + username + password).getBytes("UTF-8");
            MessageDigest sha = MessageDigest.getInstance("SHA-1");
            key = sha.digest(key);
            key = Arrays.copyOf(key, 16); // use only first 128 bit

            secretKeySpec = new SecretKeySpec(key, "AES");

        } catch (Exception e) {
            e.printStackTrace();
        }
        return secretKeySpec;
    }

    public ExoPlayer load(String path) {
        this.mSongPath = path;
        try {
            Uri uri = Uri.fromFile(new File(mSongPath));

             videoSource = new ProgressiveMediaSource.Factory(dataSourceFactory)
                    .createMediaSource(MediaItem.fromUri(uri));

            // Set the MediaSource to the player
            exoPlayer.setMediaSource(videoSource);

            // Prepare and start playback
            exoPlayer.prepare();
            exoPlayer.play();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return exoPlayer;
    }

    public void play() {

        if (videoSource == null) {
            return;
        }

        exoPlayer.prepare(videoSource);
        exoPlayer.setPlayWhenReady(true);
        MediaPlayerUtils.fadeIn(null, exoPlayer, this.mContext);

        mHandler.postDelayed(mRunnable, 1000);
    }

    public boolean isFadingMediaPlaying() {

        if (exoPlayer == null) {
            return false;
        }

        return exoPlayer.getPlayWhenReady();
    }

    public void FadingStop() {

        if (exoPlayer == null) {
            return;
        }
        exoPlayer.stop();

    }

    public void pause() {

        if (exoPlayer == null) {
            return;
        }

        exoPlayer.setPlayWhenReady(false);
    }

    public void resume() {

        if (exoPlayer == null) {
            return;
        }
        exoPlayer.setPlayWhenReady(true);
    }

    Runnable mRunnable = new Runnable() {
        @Override
        public void run() {

            fadingMediaPlayerSeekCount++;

            if (fadingMediaPlayerSeekCount == (MediaPlayerUtils.CROSSFADE_DURATION / 1000) + 1) {

                fadingMediaPlayerSeekCount = 0;

                mHandler.removeCallbacks(mRunnable);

                if (fadingMediaPlayerListener != null) {

                    fadingMediaPlayerListener.fadingMediaPlayerCompleted(exoPlayer.getCurrentPosition());
                }
                exoPlayer.stop();
            } else {
                mHandler.postDelayed(mRunnable, 1000);
            }

        }
    };

    public interface FadingMediaPlayerListener {

        void fadingMediaPlayerCompleted(long currentPosition);
    }
}
