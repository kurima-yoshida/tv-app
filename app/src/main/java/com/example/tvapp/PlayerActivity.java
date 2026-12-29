package com.example.tvapp;

import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.PlaybackException;
import com.google.android.exoplayer2.Player;
import com.google.android.exoplayer2.source.DefaultMediaSourceFactory;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.ui.PlayerView;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;

public class PlayerActivity extends AppCompatActivity {

    public static final String EXTRA_CHANNEL_IDS = "channel_ids";
    public static final String EXTRA_CHANNEL_NAMES = "channel_names";
    public static final String EXTRA_PROGRAM_NAMES = "program_names";
    public static final String EXTRA_START_INDEX = "start_index";

    private PlayerView playerView;
    private ProgressBar bufferingSpinner;
    private TextView errorText;
    private ExoPlayer player;

    private static final int[] STREAM_MODES = {0, 1, 2};

    private long[] channelIds;
    private String[] channelNames;
    private String[] programNames;
    private int currentIndex;
    private int currentModeIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        playerView = findViewById(R.id.player_view);
        bufferingSpinner = findViewById(R.id.buffering_spinner);
        errorText = findViewById(R.id.error_text);

        playerView.setResizeMode(com.google.android.exoplayer2.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT);
        playerView.setUseController(false);

        channelIds = getIntent().getLongArrayExtra(EXTRA_CHANNEL_IDS);
        channelNames = getIntent().getStringArrayExtra(EXTRA_CHANNEL_NAMES);
        programNames = getIntent().getStringArrayExtra(EXTRA_PROGRAM_NAMES);
        currentIndex = getIntent().getIntExtra(EXTRA_START_INDEX, 0);

        if (channelIds == null || channelIds.length == 0) {
            Toast.makeText(this, R.string.no_channels, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initializePlayer();
        playCurrentChannel();
        showChannelInfoToast();
    }

    private void initializePlayer() {
        String userAgent = getString(R.string.app_name) + "/" + BuildConfig.VERSION_NAME
                + " (Linux; Android " + android.os.Build.VERSION.RELEASE + ")";
        DefaultHttpDataSource.Factory dataSourceFactory = new DefaultHttpDataSource.Factory()
                .setUserAgent(userAgent)
                .setAllowCrossProtocolRedirects(true);

        MediaSource.Factory mediaSourceFactory = new DefaultMediaSourceFactory(dataSourceFactory);

        player = new ExoPlayer.Builder(this)
                .setMediaSourceFactory(mediaSourceFactory)
                .build();

        player.addListener(new Player.Listener() {
            @Override
            public void onPlaybackStateChanged(int playbackState) {
                if (playbackState == Player.STATE_BUFFERING) {
                    bufferingSpinner.setVisibility(View.VISIBLE);
                    errorText.setVisibility(View.GONE);
                } else if (playbackState == Player.STATE_READY) {
                    bufferingSpinner.setVisibility(View.GONE);
                    errorText.setVisibility(View.GONE);
                }
            }

            @Override
            public void onPlayerError(PlaybackException error) {
                if (currentModeIndex < STREAM_MODES.length - 1) {
                    currentModeIndex++;
                    playCurrentChannel();
                } else {
                    bufferingSpinner.setVisibility(View.GONE);
                    errorText.setVisibility(View.VISIBLE);
                    errorText.setText("再生エラー: " + error.getMessage());
                }
            }
        });

        playerView.setPlayer(player);
    }

    private void playCurrentChannel() {
        if (player == null || channelIds == null || currentIndex < 0 || currentIndex >= channelIds.length) {
            return;
        }

        long channelId = channelIds[currentIndex];
        int mode = STREAM_MODES[currentModeIndex];
        String baseUrl = getString(R.string.epgstation_base_url);
        String streamUrl = baseUrl + "/api/streams/live/" + channelId + "/m2ts?mode=" + mode;

        bufferingSpinner.setVisibility(View.VISIBLE);
        errorText.setVisibility(View.GONE);

        MediaItem mediaItem = MediaItem.fromUri(Uri.parse(streamUrl));
        player.setMediaItem(mediaItem);
        player.prepare();
        player.play();
    }

    private void nextChannel() {
        if (channelIds == null || channelIds.length <= 1) {
            return;
        }
        currentIndex = (currentIndex + 1) % channelIds.length;
        currentModeIndex = 0;
        playCurrentChannel();
        showChannelInfoToast();
    }

    private void previousChannel() {
        if (channelIds == null || channelIds.length <= 1) {
            return;
        }
        currentIndex = (currentIndex - 1 + channelIds.length) % channelIds.length;
        currentModeIndex = 0;
        playCurrentChannel();
        showChannelInfoToast();
    }

    private void showChannelInfoToast() {
        if (channelNames == null || currentIndex < 0 || currentIndex >= channelNames.length) {
            return;
        }
        String channelName = channelNames[currentIndex];
        String programName = (programNames != null && currentIndex < programNames.length)
                ? programNames[currentIndex]
                : "";
        String message;
        if (programName != null && !programName.isEmpty()) {
            message = channelName + "\n" + programName;
        } else {
            message = channelName;
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            int keyCode = event.getKeyCode();

            boolean metaPressed = event.isMetaPressed();

            switch (keyCode) {
                case KeyEvent.KEYCODE_ESCAPE:
                case KeyEvent.KEYCODE_HOME:
                case KeyEvent.KEYCODE_APP_SWITCH:
                    finish();
                    return true;
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                    if (metaPressed) {
                        finish();
                        return true;
                    }
                    break;
                case KeyEvent.KEYCODE_DPAD_RIGHT:
                case KeyEvent.KEYCODE_DPAD_DOWN:
                    nextChannel();
                    return true;
                case KeyEvent.KEYCODE_DPAD_LEFT:
                case KeyEvent.KEYCODE_DPAD_UP:
                    previousChannel();
                    return true;
            }
        }
        return super.dispatchKeyEvent(event);
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (player != null) {
            player.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (player != null) {
            player.play();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (player != null) {
            player.release();
            player = null;
        }
    }
}
