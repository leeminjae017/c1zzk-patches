package app.revanced.extension.chzzk.quickemoji;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AppOpsManager;
import android.app.PendingIntent;
import android.app.PictureInPictureParams;
import android.app.RemoteAction;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.graphics.Rect;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.util.Log;
import android.util.Rational;
import android.view.Gravity;
import android.view.Surface;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

/** Moves the live/VOD picture into {@link PipActivity} while the player itself keeps running in the app. */
public final class PipPlayer {
    static final String ACTION_PLAY_PAUSE = "app.revanced.chzzk.pip.PLAY_PAUSE";
    private static final String TAG = "ChzzkPip";
    private static final int ICON_PIP = 0x7f0804ad;         // R.drawable.ds_ico_pip_on
    private static final int ICON_PAUSE = 0x7f0804a2;       // R.drawable.ds_ico_pause
    private static final int ICON_PLAY = 0x7f0804b0;        // R.drawable.ds_ico_play_fill
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    /** Surface each in-app RenderView last asked for, to hand back when PiP closes. */
    private static final Map<Object, Surface> inAppSurfaces = new WeakHashMap<>();

    // All non-null only while PiP is active. Main thread only.
    private static ViewGroup renderView;
    private static Activity host;
    private static View placeholder;
    private static PictureInPictureParams launchParams;
    private static PipActivity pip;
    private static Surface pipSurface;

    public static boolean isActive() {
        return renderView != null;
    }

    // region Hooks

    /** Draws the button inside the clip button's composable, which puts it on the clip button's left. */
    public static void addButton(Object composer) {
        try {
            ClassLoader cl = composer.getClass().getClassLoader();
            Class<?> composerCls = Class.forName("androidx.compose.runtime.Composer", false, cl);
            Class<?> localCls = Class.forName("androidx.compose.runtime.CompositionLocal", false, cl);
            Class<?> painterCls = Class.forName("androidx.compose.ui.graphics.painter.Painter", false, cl);
            Class<?> colorCls = Class.forName("androidx.compose.ui.graphics.Color", false, cl);
            Class<?> shapeCls = Class.forName("androidx.compose.ui.graphics.Shape", false, cl);
            Class<?> modifierCls = Class.forName("androidx.compose.ui.Modifier", false, cl);
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0", false, cl);
            Class<?> padCls = Class.forName("androidx.compose.foundation.layout.PaddingValues", false, cl);
            Object unit = Class.forName("kotlin.Unit", false, cl).getField("a").get(null);

            Method readLocal = composerCls.getMethod("n", localCls);
            Context context = (Context) readLocal.invoke(composer, Class.forName(
                "androidx.compose.ui.platform.AndroidCompositionLocals_androidKt", false, cl).getField("b").get(null));
            Object themeState = readLocal.invoke(composer, Class.forName("pm8", false, cl).getField("a").get(null));
            Object theme = Class.forName("androidx.compose.runtime.State", false, cl)
                .getMethod("getValue").invoke(themeState);
            Object content = Class.forName("ij8", false, cl).getMethod("getContent").invoke(theme);
            Object color = colorCls.getConstructor(long.class)
                .newInstance(Class.forName("zj8", false, cl).getMethod("C").invoke(content));

            Object painter = Class.forName("androidx.compose.ui.res.PainterResources_androidKt", false, cl)
                .getMethod("a", int.class, int.class, composerCls).invoke(null, ICON_PIP, 0, composer);
            Object modifier = Class.forName("androidx.compose.ui.draw.ClipKt", false, cl)
                .getMethod("a", modifierCls, shapeCls).invoke(null,
                    Class.forName("androidx.compose.ui.Modifier$Companion", false, cl).getField("V").get(null),
                    Class.forName("androidx.compose.foundation.shape.RoundedCornerShapeKt", false, cl).getField("a").get(null));
            Object padding = Class.forName("androidx.compose.foundation.layout.PaddingValuesImpl", false, cl)
                .getConstructor(float.class, float.class, float.class, float.class).newInstance(5f, 5f, 5f, 5f);
            Object onClick = Proxy.newProxyInstance(cl, new Class<?>[]{fn0Cls}, (proxy, method, args) -> {
                if (method.getDeclaringClass() == Object.class) {
                    switch (method.getName()) {
                        case "equals": return proxy == args[0];
                        case "hashCode": return System.identityHashCode(proxy);
                        default: return "PipPlayer.onClick";
                    }
                }
                MAIN.post(() -> toggle(context));
                return unit;
            });

            // Same arguments and default mask as the clip button's own call.
            Class.forName("xl8", false, cl).getMethod("c",
                painterCls, String.class, colorCls, fn0Cls, modifierCls,
                boolean.class, boolean.class, padCls, float.class, colorCls, shapeCls,
                Class.forName("androidx.compose.ui.Alignment", false, cl),
                Class.forName("androidx.compose.ui.layout.ContentScale", false, cl),
                composerCls, int.class, int.class, int.class
            ).invoke(null, painter, "PiP로 보기", color, onClick, modifier, false, false, padding, 24f,
                null, null, null, null, composer, 113246216, 0, 7776);
        } catch (Throwable ex) {
            Log.w(TAG, "addButton", ex);
        }
    }

    /** RenderView.setPlayerSurface: true keeps the in-app surface away from the player while PiP owns it. */
    public static boolean holdSurface(Object view, Surface surface) {
        inAppSurfaces.put(view, surface);
        if (view != renderView) return false;
        // The app may have put a new player into the same view (next stream).
        if (surface != null) applyPipSurface();
        return true;
    }

    /** RenderView.onVideoSizeChanged */
    public static void videoSizeChanged(Object view, int width, int height) {
        if (view == renderView && pip != null) {
            pip.setPictureInPictureParams(
                new PictureInPictureParams.Builder().setAspectRatio(ratio(width, height)).build());
        }
    }

    /** RenderView.onStateChanged */
    public static void playerStateChanged(Object view) {
        if (view == renderView) updatePlayPause();
    }

    /** RenderView.k (detach player): the in-app player is gone unless another one is attached right after. */
    public static void playerDetached(Object view) {
        if (view != renderView) return;
        MAIN.postDelayed(() -> {
            if (view == renderView && player() == null) stop();
        }, 1000);
    }

    // endregion
    // region PipActivity callbacks

    static boolean attach(PipActivity activity) {
        if (!isActive()) return false;
        pip = activity;
        return true;
    }

    static PictureInPictureParams launchParams() {
        return launchParams;
    }

    /**
     * Without an action of our own the system fills the window with the media session's previous/next buttons.
     * One UI ignores actions that are already there when PiP starts, so this runs after entering.
     */
    static void updatePlayPause() {
        if (pip == null || !pip.isInPictureInPictureMode()) return;
        boolean playing = isPlaying();
        String title = playing ? "일시정지" : "재생";
        PendingIntent intent = PendingIntent.getBroadcast(host, 0,
            new Intent(ACTION_PLAY_PAUSE).setPackage(host.getPackageName()), PendingIntent.FLAG_IMMUTABLE);
        // Params the builder does not set keep their current value, so the aspect ratio stays.
        pip.setPictureInPictureParams(new PictureInPictureParams.Builder().setActions(Collections.singletonList(
            new RemoteAction(Icon.createWithResource(host, playing ? ICON_PAUSE : ICON_PLAY).setTint(0xFFFFFFFF),
                title, title, intent))).build());
    }

    static void playPause() {
        Object player = player();
        if (player == null) return;
        try {
            call(player, isPlaying() ? "pause" : "play");
        } catch (Throwable ex) {
            Log.w(TAG, "playPause", ex);
        }
    }

    static void showHost() {
        if (host == null) return;
        for (ActivityManager.AppTask task : host.getSystemService(ActivityManager.class).getAppTasks()) {
            if (task.getTaskInfo().id == host.getTaskId()) task.moveToFront();
        }
    }

    static void setPipSurface(PipActivity activity, Surface surface) {
        if (activity != pip) return;
        pipSurface = surface;
        applyPipSurface();
    }

    static void closed(PipActivity activity) {
        if (activity == pip) stop();
    }

    // endregion

    private static void toggle(Context context) {
        if (isActive()) {
            stop();
            return;
        }
        Activity activity = activityOf(context);
        if (activity == null) return;
        AppOpsManager ops = activity.getSystemService(AppOpsManager.class);
        if (ops.checkOpNoThrow(AppOpsManager.OPSTR_PICTURE_IN_PICTURE, Process.myUid(),
                activity.getPackageName()) != AppOpsManager.MODE_ALLOWED) {
            toast(activity, "앱 설정에서 PIP 모드를 허용해 주세요");
            return;
        }
        ViewGroup target = findPlayingRenderView(activity.getWindow().getDecorView());
        if (target == null) {
            toast(activity, "재생 중인 영상이 없어요");
            return;
        }
        try {
            Rect bounds = new Rect();
            target.getGlobalVisibleRect(bounds);
            // Active before the launch: the launch itself triggers onUserLeaveHint in the host.
            renderView = target;
            host = activity;
            Rational ratio = ratio((int) call(target, "getVideoWidth"), (int) call(target, "getVideoHeight"));
            launchParams = new PictureInPictureParams.Builder()
                .setAspectRatio(ratio).setSourceRectHint(bounds).build();
            refreshHostPip(host, renderView);
            activity.startActivity(new Intent(activity, PipActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_ANIMATION));
            placeholder = createPlaceholder(activity);
            ((ViewGroup) target.getParent()).addView(placeholder, new FrameLayout.LayoutParams(-1, -1));
        } catch (Throwable ex) {
            Log.w(TAG, "start", ex);
            stop();
            toast(activity, "PiP를 열지 못했어요");
        }
    }

    private static void stop() {
        if (!isActive()) return;
        ViewGroup view = renderView;
        Activity activity = host;
        PipActivity window = pip;
        if (placeholder != null) ((ViewGroup) placeholder.getParent()).removeView(placeholder);
        renderView = null;
        placeholder = null;
        pipSurface = null;
        pip = null;
        try {
            Method setSurface = view.getClass().getDeclaredMethod("setPlayerSurface", Surface.class);
            setSurface.setAccessible(true);
            setSurface.invoke(view, inAppSurfaces.get(view));
        } catch (Throwable ex) {
            Log.w(TAG, "restore surface", ex);
        }
        refreshHostPip(activity, view);
        host = null;
        if (window != null) window.finish();
        // Expanding PiP brings the host back a moment later; closing it with X does not.
        MAIN.postDelayed(() -> suspendIfInBackground(activity, view), 700);
    }

    /** The app's own suspend-on-stop was skipped while PiP was up, so do it now. It resumes by itself on return. */
    private static void suspendIfInBackground(Activity activity, View view) {
        if (isActive() || activity.isDestroyed()
            || activity.getWindow().getDecorView().getWindowVisibility() == View.VISIBLE) return;
        try {
            call(appPlayerView(view), "h0");
        } catch (Throwable ex) {
            Log.w(TAG, "suspend", ex);
        }
    }

    /** Re-applies the host's own auto-enter PiP state; the patched fs6.j forces it off while we are active. */
    private static void refreshHostPip(Activity activity, View view) {
        if (activity.isDestroyed()) return;
        try {
            ClassLoader cl = view.getClass().getClassLoader();
            Method getter = Class.forName("tu6", false, cl).getDeclaredMethod("getPipCompat");
            getter.setAccessible(true);
            Object compat = getter.invoke(appPlayerView(view));
            Class<?> cls = Class.forName("eh4", false, cl);
            if (compat != null) cls.getMethod("k", cls, boolean.class, int.class).invoke(null, compat, true, 0);
        } catch (Throwable ex) {
            Log.w(TAG, "refreshHostPip", ex);
        }
    }

    private static void applyPipSurface() {
        try {
            Object player = player();
            if (player != null) {
                Class.forName("com.naver.prismplayer.player.PrismPlayer", false, player.getClass().getClassLoader())
                    .getMethod("setSurface", Surface.class).invoke(player, pipSurface);
            }
        } catch (Throwable ex) {
            Log.w(TAG, "applyPipSurface", ex);
        }
    }

    private static Object player() {
        try {
            return call(renderView, "getPlayer$core_release");
        } catch (Throwable ex) {
            Log.w(TAG, "player", ex);
            return null;
        }
    }

    private static Object call(Object target, String method) throws ReflectiveOperationException {
        return target.getClass().getMethod(method).invoke(target);
    }

    /** gi4/tu6, the app's live and VOD player view around the RenderView. */
    private static Object appPlayerView(View view) throws ClassNotFoundException {
        Class<?> cls = Class.forName("tu6", false, view.getClass().getClassLoader());
        ViewParent parent = view.getParent();
        while (parent != null && !cls.isInstance(parent)) parent = parent.getParent();
        if (parent == null) throw new IllegalStateException("player view not found");
        return parent;
    }

    private static ViewGroup findPlayingRenderView(View view) {
        if (!view.isShown() || !(view instanceof ViewGroup)) return null;
        if (view.getClass().getName().equals("com.naver.prismplayer.video.RenderView")) {
            try {
                appPlayerView(view);
                return call(view, "getPlayer$core_release") != null ? (ViewGroup) view : null;
            } catch (Throwable ex) {
                return null;
            }
        }
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            ViewGroup found = findPlayingRenderView(group.getChildAt(i));
            if (found != null) return found;
        }
        return null;
    }

    private static boolean isPlaying() {
        Object player = player();
        try {
            if (player == null) return false;
            String state = ((Enum<?>) call(player, "getState")).name();
            return state.equals("PLAYING") || state.equals("BUFFERING");
        } catch (Throwable ex) {
            Log.w(TAG, "isPlaying", ex);
            return false;
        }
    }

    private static Rational ratio(int width, int height) {
        // Android rejects ratios outside 1:2.39 .. 2.39:1.
        float ratio = width > 0 && height > 0 ? (float) width / height : 16f / 9f;
        ratio = Math.max(0.42f, Math.min(2.38f, ratio));
        return new Rational(Math.round(ratio * 1000), 1000);
    }

    /** Covers the empty video area, like the app's radio-mode screen. */
    private static View createPlaceholder(Context context) {
        LinearLayout root = new LinearLayout(context);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(0xFF000000);

        ImageView icon = new ImageView(context);
        icon.setImageResource(ICON_PIP);
        icon.setColorFilter(0xFFFFFFFF);
        root.addView(icon, new LinearLayout.LayoutParams(dp(context, 19), dp(context, 19)));

        TextView label = new TextView(context);
        label.setText("화면 속 화면");
        label.setTextColor(0xFFFFFFFF);
        label.setTextSize(12);
        label.setSingleLine();
        label.setPadding(dp(context, 4), 0, 0, 0);
        root.addView(label);
        return root;
    }

    private static Activity activityOf(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    private static void toast(Context context, String text) {
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
    }

    private PipPlayer() {}
}
