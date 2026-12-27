package app.revanced.extension.chzzk.quickemoji;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.os.Bundle;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

/**
 * Separate PiP window in its own task, so the main activity stays usable next to the video.
 * Not ActivityOptions.makeLaunchIntoPip: that pulls the app to the front when PiP is closed with X.
 */
public final class PipActivity extends Activity implements SurfaceHolder.Callback {
    private boolean stopped;
    private final BroadcastReceiver playPause = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            PipPlayer.playPause();
        }
    };

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        // Restored after process death: there is no player to show any more.
        if (!PipPlayer.attach(this)) {
            finish();
            return;
        }
        registerReceiver(playPause, new IntentFilter(PipPlayer.ACTION_PLAY_PAUSE), Context.RECEIVER_NOT_EXPORTED);
        SurfaceView video = new SurfaceView(this);
        video.getHolder().addCallback(this);
        setContentView(video);
        if (!enterPictureInPictureMode(PipPlayer.launchParams())) finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        stopped = false;
    }

    @Override
    protected void onStop() {
        super.onStop();
        stopped = true;
    }

    @Override
    public void onPictureInPictureModeChanged(boolean inPip, Configuration config) {
        super.onPictureInPictureModeChanged(inPip, config);
        if (inPip) {
            PipPlayer.updatePlayPause();
            return;
        }
        // Closed with X: already stopped. Still started: the user expanded it, so show the app instead.
        if (!stopped) PipPlayer.showHost();
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            unregisterReceiver(playPause);
        } catch (IllegalArgumentException ignored) {
            // onCreate finished before registering.
        }
        PipPlayer.closed(this);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        PipPlayer.setPipSurface(this, holder.getSurface());
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        PipPlayer.setPipSurface(this, null);
    }
}
