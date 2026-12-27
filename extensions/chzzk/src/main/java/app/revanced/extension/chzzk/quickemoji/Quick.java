package app.revanced.extension.chzzk.quickemoji;

import android.app.AlertDialog;
import android.content.ClipboardManager;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.*;
import android.text.*;
import android.text.style.DynamicDrawableSpan;
import android.view.*;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.io.*;
import java.lang.ref.WeakReference;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;
import org.json.*;

// CHZZK 3.19.0 only. Keep app objects within their original screen lifetime.
public final class Quick implements TextWatcher, View.OnAttachStateChangeListener {
    static final String KEY = "Key_TextField_LiveEnd";
    static final String KEY_STREAMING = "Key_TextField_StreamingLiveEnd";
    static final String DEFAULT_PINS = "[[\"웃음\",\"u:😆\"],[\"하트\",\"u:❤️\"],[\"눈물\",\"u:😭\"],[\"안녕\",\"u:👋\"]]";
    static final int BAR_HEIGHT_DP = 44;
    static final int COLOR_BG = 0xFF141517;
    static final int COLOR_DIVIDER = 0x1EFFFFFF;
    static final int COLOR_MINT = 0xFF00FFA3;
    static final int COLOR_ICON = 0xFFB0B6BE;
    static final int COLOR_ICON_MUTED = 0xFF8E959E;
    static final int COLOR_TEXT = 0xFFF3F5F6;

    static final Handler MAIN = new Handler(Looper.getMainLooper());
    static final ExecutorService IO = Executors.newSingleThreadExecutor();
    static final WeakHashMap<View, WeakReference<Quick>> active = new WeakHashMap<>();
    static WeakReference<Object> colors = new WeakReference<>(null);
    static volatile WeakReference<Object> insetState = new WeakReference<>(null);
    static volatile float baseInsetDp = 56f;
    static volatile float lastExtraDp = 0f;
    static volatile Quick focusedQuick = null;
    static volatile Object collapsedComposeState = null;
    static volatile Object kbPinnedComposeState = null;
    static volatile Object bookmarkPainter = null;
    static volatile Object bookmarkOffPainter = null;
    static volatile Object pinPainter = null;
    static volatile Object pinOffPainter = null;
    static volatile Object squarePlusPainter = null;

    final EditText input;
    final FrameLayout root;
    final Object model;
    final SharedPreferences prefs;
    final LinearLayout dock;
    final HorizontalScrollView strip;
    final LinearLayout row;
    final LinkedHashMap<String, String> pins = new LinkedHashMap<>();
    final Map<String, String> urls = new HashMap<>();
    final Map<String, Drawable.ConstantState> icons = new HashMap<>();
    final Set<String> loading = Collections.synchronizedSet(new HashSet<>());
    final Rect visible = new Rect();
    final int[] pos = new int[2];
    final ViewTreeObserver.OnPreDrawListener layout = this::position;
    final ViewTreeObserver.OnWindowFocusChangeListener winFocus = hasFocus -> position();
    Object palette;
    String last;
    String lastUrl;
    boolean editing, collapsed, lastShown;
    int prevTextLen = 0;
    long lastSendMs = 0L;
    final Runnable redraw = this::render;

    static Object field(Object o, String name) throws Exception {
        return o.getClass().getField(name).get(o);
    }

    static EditText chat(Object m) throws Exception {
        Map<?, ?> map = (Map<?, ?>) field(m, "l0");
        EditText e = (EditText) map.get(KEY_STREAMING);
        return e != null ? e : (EditText) map.get(KEY);
    }

    static Quick get(View v) {
        WeakReference<Quick> r = active.get(v);
        return r == null ? null : r.get();
    }

    public static void theme(Object state) {
        colors = new WeakReference<>(state);
    }

    public static float inset(Object state, float baseDp) {
        insetState = new WeakReference<>(state);
        baseInsetDp = baseDp;
        Quick q = focusedQuick;
        float extra = (q != null && q.lastShown && !q.collapsed && q.isBarEnabled()) ? q.insetExtraDp() : 0f;
        lastExtraDp = extra;
        return baseDp + extra;
    }

    static void syncInset(Quick q, boolean shown) {
        float extra = (shown && !q.collapsed && q.isBarEnabled()) ? q.insetExtraDp() : 0f;
        if (extra == lastExtraDp) return;
        lastExtraDp = extra;
        Object state = insetState.get();
        if (state == null) return;
        float total = baseInsetDp + extra;
        MAIN.post(() -> {
            try {
                Object dpObj = Class.forName("androidx.compose.ui.unit.Dp").getConstructor(float.class).newInstance(total);
                state.getClass().getMethod("setValue", Object.class).invoke(state, dpObj);
            } catch (Exception ex) {
                android.util.Log.w("QuickEmoji", "syncInset", ex);
            }
        });
    }

    static Object getComposePainter(ClassLoader cl, Icons.Kind kind) throws Exception {
        if (kind == Icons.Kind.BOOKMARK && bookmarkPainter != null) return bookmarkPainter;
        if (kind == Icons.Kind.BOOKMARK_OFF && bookmarkOffPainter != null) return bookmarkOffPainter;
        if (kind == Icons.Kind.PIN && pinPainter != null) return pinPainter;
        if (kind == Icons.Kind.PIN_OFF && pinOffPainter != null) return pinOffPainter;
        if (kind == Icons.Kind.SQUARE_PLUS && squarePlusPainter != null) return squarePlusPainter;
        Class<?> bitmapPainterCls = Class.forName("androidx.compose.ui.graphics.painter.BitmapPainter", false, cl);
        Class<?> imageBitmapCls = Class.forName("androidx.compose.ui.graphics.ImageBitmap", false, cl);
        Class<?> androidImageBitmapCls = Class.forName("androidx.compose.ui.graphics.AndroidImageBitmap", false, cl);
        int sz = 72;
        long intSize = (((long) sz) << 32) | (sz & 0xFFFFFFFFL);
        Object img = androidImageBitmapCls.getConstructor(Bitmap.class).newInstance(Icons.toBitmap(kind, 0xFFFFFFFF, sz));
        Object painter = bitmapPainterCls.getConstructor(imageBitmapCls, long.class).newInstance(img, intSize);
        if (kind == Icons.Kind.BOOKMARK) bookmarkPainter = painter;
        else if (kind == Icons.Kind.BOOKMARK_OFF) bookmarkOffPainter = painter;
        else if (kind == Icons.Kind.PIN) pinPainter = painter;
        else if (kind == Icons.Kind.PIN_OFF) pinOffPainter = painter;
        else if (kind == Icons.Kind.SQUARE_PLUS) squarePlusPainter = painter;
        return painter;
    }

    public static void addChatBarButtons(Object composer) {
        if (composer == null) return;
        try {
            Quick activeQuick = focusedQuick;
            if (activeQuick != null && !activeQuick.isBarEnabled()) return;

            ClassLoader cl = composer.getClass().getClassLoader();
            Class<?> composerCls = Class.forName("androidx.compose.runtime.Composer", false, cl);
            Class<?> compLocalCls = Class.forName("androidx.compose.runtime.CompositionLocal", false, cl);
            Class<?> pm8Cls = Class.forName("pm8", false, cl);
            Class<?> stateCls = Class.forName("androidx.compose.runtime.State", false, cl);
            Class<?> snapshotKtCls = Class.forName("androidx.compose.runtime.SnapshotStateKt__SnapshotStateKt", false, cl);
            Class<?> painterCls = Class.forName("androidx.compose.ui.graphics.painter.Painter", false, cl);
            Class<?> colorCls = Class.forName("androidx.compose.ui.graphics.Color", false, cl);
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0", false, cl);
            Class<?> modifierCls = Class.forName("androidx.compose.ui.Modifier", false, cl);
            Class<?> modifierCompCls = Class.forName("androidx.compose.ui.Modifier$Companion", false, cl);
            Class<?> wd5Cls = Class.forName("wd5", false, cl);
            Class<?> sizeKtCls = Class.forName("androidx.compose.foundation.layout.SizeKt", false, cl);
            Class<?> padValuesCls = Class.forName("androidx.compose.foundation.layout.PaddingValues", false, cl);
            Class<?> alignCls = Class.forName("androidx.compose.ui.Alignment", false, cl);
            Class<?> contentScaleCls = Class.forName("androidx.compose.ui.layout.ContentScale", false, cl);
            Class<?> xl8Cls = Class.forName("xl8", false, cl);
            Object unitInstance = Class.forName("kotlin.Unit", false, cl).getField("a").get(null);

            if (collapsedComposeState == null) {
                boolean initCollapsed = activeQuick != null && activeQuick.collapsed;
                collapsedComposeState = snapshotKtCls.getMethod("e", Object.class)
                    .invoke(null, Boolean.valueOf(initCollapsed));
            }
            if (kbPinnedComposeState == null) {
                boolean initPinned = activeQuick != null && activeQuick.isKeyboardPinned();
                kbPinnedComposeState = snapshotKtCls.getMethod("e", Object.class)
                    .invoke(null, Boolean.valueOf(initPinned));
            }
            boolean isCollapsed = Boolean.TRUE.equals(
                stateCls.getMethod("getValue").invoke(collapsedComposeState)
            );
            boolean isKbPinned = Boolean.TRUE.equals(
                stateCls.getMethod("getValue").invoke(kbPinnedComposeState)
            );

            Object pinBtnPainter = getComposePainter(cl, isKbPinned ? Icons.Kind.PIN : Icons.Kind.PIN_OFF);
            Object bookmarkBtnPainter = getComposePainter(cl, isCollapsed ? Icons.Kind.BOOKMARK : Icons.Kind.BOOKMARK_OFF);
            java.lang.reflect.Method composeLocalRead = composerCls.getMethod("n", compLocalCls);
            Object themeState = composeLocalRead.invoke(composer, pm8Cls.getField("a").get(null));
            Object theme = stateCls.getMethod("getValue").invoke(themeState);
            long mutedColorLong = ((Long) theme.getClass().getMethod("u").invoke(theme)).longValue();
            Object iconColor = colorCls.getConstructor(long.class).newInstance(mutedColorLong);

            // Place PIN/PIN_OFF and BOOKMARK/BOOKMARK_OFF to the left of native emoji button in jc9.a:
            // bottom = kc9.k (5dp), size = kc9.j (24dp), no horizontal padding (mask 7 = start/top/end omitted)
            Object baseMod = modifierCompCls.getField("V").get(null);
            Object mod = wd5Cls.getMethod("l", modifierCls, float.class, float.class, float.class, float.class, int.class)
                .invoke(null, baseMod, 0f, 0f, 0f, 5f, 7);
            mod = sizeKtCls.getMethod("r", modifierCls, float.class).invoke(null, mod, 24f);

            Object onPinToggle = java.lang.reflect.Proxy.newProxyInstance(cl, new Class<?>[]{fn0Cls}, (proxy, m, args) -> {
                if ("invoke".equals(m.getName())) {
                    MAIN.post(Quick::toggleKeyboardPin);
                    return unitInstance;
                }
                if ("hashCode".equals(m.getName())) return System.identityHashCode(proxy);
                if ("equals".equals(m.getName())) return proxy == (args != null && args.length > 0 ? args[0] : null);
                if ("toString".equals(m.getName())) return "QuickToggleKbPin";
                return null;
            });

            Object onToggle = java.lang.reflect.Proxy.newProxyInstance(cl, new Class<?>[]{fn0Cls}, (proxy, m, args) -> {
                if ("invoke".equals(m.getName())) {
                    MAIN.post(Quick::toggleFocusedBar);
                    return unitInstance;
                }
                if ("hashCode".equals(m.getName())) return System.identityHashCode(proxy);
                if ("equals".equals(m.getName())) return proxy == (args != null && args.length > 0 ? args[0] : null);
                if ("toString".equals(m.getName())) return "QuickToggleBar";
                return null;
            });

            java.lang.reflect.Method xl8c = xl8Cls.getMethod(
                "c",
                painterCls, String.class, colorCls, fn0Cls, modifierCls,
                boolean.class, boolean.class, padValuesCls, float.class,
                colorCls, Class.forName("androidx.compose.ui.graphics.Shape", false, cl),
                alignCls, contentScaleCls, composerCls, int.class, int.class, int.class
            );

            xl8c.invoke(
                null,
                pinBtnPainter, "키보드 고정", iconColor, onPinToggle, mod,
                Boolean.FALSE, Boolean.TRUE, null, 0f,
                null, null, null, null,
                composer, 0x00180008, 0, 8096
            );

            xl8c.invoke(
                null,
                bookmarkBtnPainter, "고정바 접기/펼치기", iconColor, onToggle, mod,
                Boolean.FALSE, Boolean.TRUE, null, 0f,
                null, null, null, null,
                composer, 0x00180008, 0, 8096
            );
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "addChatBarButtons", ex);
        }
    }

    public static Object renderEmojiTrayHeader(Object gp2Obj, Object themeStateObj, Object composer, Object changedObj) {
        if (gp2Obj == null || themeStateObj == null || composer == null) return null;
        try {
            Quick activeQuick = focusedQuick;
            if (activeQuick != null && !activeQuick.isBarEnabled()) return null;

            ClassLoader cl = composer.getClass().getClassLoader();
            Class<?> composerCls = Class.forName("androidx.compose.runtime.Composer", false, cl);
            Class<?> stateCls = Class.forName("androidx.compose.runtime.State", false, cl);
            Class<?> modifierCls = Class.forName("androidx.compose.ui.Modifier", false, cl);
            Class<?> modifierCompCls = Class.forName("androidx.compose.ui.Modifier$Companion", false, cl);
            Class<?> sizeKtCls = Class.forName("androidx.compose.foundation.layout.SizeKt", false, cl);
            Class<?> paddingKtCls = Class.forName("androidx.compose.foundation.layout.PaddingKt", false, cl);
            Class<?> rowKtCls = Class.forName("androidx.compose.foundation.layout.RowKt", false, cl);
            Class<?> arrCls = Class.forName("androidx.compose.foundation.layout.Arrangement", false, cl);
            Class<?> arrHorizCls = Class.forName("androidx.compose.foundation.layout.Arrangement$Horizontal", false, cl);
            Class<?> alignCompCls = Class.forName("androidx.compose.ui.Alignment$Companion", false, cl);
            Class<?> alignVertCls = Class.forName("androidx.compose.ui.Alignment$Vertical", false, cl);
            Class<?> rowScopeInstCls = Class.forName("androidx.compose.foundation.layout.RowScopeInstance", false, cl);
            Class<?> composedModCls = Class.forName("androidx.compose.ui.ComposedModifierKt", false, cl);
            Class<?> uiNodeCompCls = Class.forName("androidx.compose.ui.node.ComposeUiNode$Companion", false, cl);
            Class<?> updaterCls = Class.forName("androidx.compose.runtime.Updater", false, cl);
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0", false, cl);
            Class<?> fn1Cls = Class.forName("kotlin.jvm.functions.Function1", false, cl);
            Class<?> fn2Cls = Class.forName("kotlin.jvm.functions.Function2", false, cl);
            Class<?> painterCls = Class.forName("androidx.compose.ui.graphics.painter.Painter", false, cl);
            Class<?> colorCls = Class.forName("androidx.compose.ui.graphics.Color", false, cl);
            Class<?> padValuesCls = Class.forName("androidx.compose.foundation.layout.PaddingValues", false, cl);
            Class<?> alignCls = Class.forName("androidx.compose.ui.Alignment", false, cl);
            Class<?> contentScaleCls = Class.forName("androidx.compose.ui.layout.ContentScale", false, cl);
            Class<?> xl8Cls = Class.forName("xl8", false, cl);
            Class<?> olaCls = Class.forName("ola", false, cl);
            Class<?> fontWeightCls = Class.forName("androidx.compose.ui.text.font.FontWeight", false, cl);
            Object unitInstance = Class.forName("kotlin.Unit", false, cl).getField("a").get(null);

            int changed = ((Integer) changedObj).intValue();
            boolean shouldExec = Boolean.TRUE.equals(
                composerCls.getMethod("s", int.class, boolean.class).invoke(composer, changed & 1, (changed & 17) != 16)
            );
            if (!shouldExec) {
                composerCls.getMethod("M").invoke(composer);
                return unitInstance;
            }

            Object companion = modifierCompCls.getField("V").get(null);
            Object fillW = sizeKtCls.getMethod("f", modifierCls, float.class).invoke(null, companion, 1.0f);
            Object rowMod = paddingKtCls.getMethod("j", modifierCls, float.class, float.class, float.class, float.class, int.class)
                .invoke(null, fillW, 0f, 15f, 0f, 9f, 5);

            Object startArr = arrCls.getField("a").get(null);
            Object centerVert = alignCompCls.getField("k").get(null);
            Object rowPolicy = rowKtCls.getMethod("a", arrHorizCls, alignVertCls, composerCls, int.class)
                .invoke(null, startArr, centerVert, composer, 48);
            long hashLong = ((Long) composerCls.getMethod("o").invoke(composer)).longValue();
            int hash = Long.hashCode(hashLong);
            Object localMap = composerCls.getMethod("q").invoke(composer);
            Object materialized = composedModCls.getMethod("c", composerCls, modifierCls).invoke(null, composer, rowMod);

            composerCls.getMethod("J").invoke(composer);
            boolean inserting = Boolean.TRUE.equals(composerCls.getMethod("g").invoke(composer));
            if (inserting) {
                composerCls.getMethod("L", fn0Cls).invoke(composer, uiNodeCompCls.getField("b").get(null));
            } else {
                composerCls.getMethod("r").invoke(composer);
            }
            java.lang.reflect.Method updaterSet = updaterCls.getMethod("d", composerCls, Object.class, fn2Cls);
            updaterSet.invoke(null, composer, rowPolicy, uiNodeCompCls.getField("f").get(null));
            updaterSet.invoke(null, composer, localMap, uiNodeCompCls.getField("e").get(null));
            updaterSet.invoke(null, composer, Integer.valueOf(hash), uiNodeCompCls.getField("g").get(null));
            updaterCls.getMethod("c", composerCls, fn1Cls).invoke(null, composer, uiNodeCompCls.getField("h").get(null));
            updaterSet.invoke(null, composer, materialized, uiNodeCompCls.getField("d").get(null));

            // Left: original pack title with weight(1f)
            String title = (String) gp2Obj.getClass().getField("b").get(gp2Obj);
            Object theme = stateCls.getMethod("getValue").invoke(themeStateObj);
            long titleColorLong = ((Long) theme.getClass().getMethod("l").invoke(theme)).longValue();
            Object rowScope = rowScopeInstCls.getField("a").get(null);
            Object titleMod = rowScopeInstCls.getMethod("a", modifierCls, float.class, boolean.class)
                .invoke(rowScope, companion, 1.0f, Boolean.TRUE);
            Object fontWeightZ = fontWeightCls.getField("Z").get(null);

            java.lang.reflect.Method olaB = null;
            for (java.lang.reflect.Method m : olaCls.getMethods()) {
                if ("b".equals(m.getName()) && m.getParameterTypes().length == 22) {
                    olaB = m;
                    break;
                }
            }
            if (olaB != null) {
                olaB.invoke(
                    null,
                    title, titleMod, Long.valueOf(titleColorLong), Float.valueOf(12.0f),
                    null, fontWeightZ, Integer.valueOf(0), null, Float.valueOf(0f),
                    null, null, Float.valueOf(0f), Integer.valueOf(0), Boolean.FALSE,
                    Integer.valueOf(0), Integer.valueOf(0), null, null,
                    composer, Integer.valueOf(199680), Integer.valueOf(0), Integer.valueOf(262096)
                );
            }

            // Right: square-plus button to pin emoji(s)
            Object painter = getComposePainter(cl, Icons.Kind.SQUARE_PLUS);
            Object plusColor = colorCls.getConstructor(long.class).newInstance(titleColorLong);
            Object btnMod = sizeKtCls.getMethod("r", modifierCls, float.class).invoke(null, companion, 20.0f);
            Object onAdd = java.lang.reflect.Proxy.newProxyInstance(cl, new Class<?>[]{fn0Cls}, (proxy, m, args) -> {
                if ("invoke".equals(m.getName())) {
                    MAIN.post(() -> {
                        Quick q = focusedQuick;
                        if (q != null) q.openAddDialog();
                    });
                    return unitInstance;
                }
                if ("hashCode".equals(m.getName())) return System.identityHashCode(proxy);
                if ("equals".equals(m.getName())) return proxy == (args != null && args.length > 0 ? args[0] : null);
                if ("toString".equals(m.getName())) return "QuickTrayAddEmoji";
                return null;
            });

            xl8Cls.getMethod(
                "c",
                painterCls, String.class, colorCls, fn0Cls, modifierCls,
                boolean.class, boolean.class, padValuesCls, float.class,
                colorCls, Class.forName("androidx.compose.ui.graphics.Shape", false, cl),
                alignCls, contentScaleCls, composerCls, int.class, int.class, int.class
            ).invoke(
                null,
                painter, "이모티콘 고정", plusColor, onAdd, btnMod,
                Boolean.FALSE, Boolean.TRUE, null, 0f,
                null, null, null, null,
                composer, 0x00180008, 0, 8096
            );

            composerCls.getMethod("w").invoke(composer);
            return unitInstance;
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "renderEmojiTrayHeader", ex);
            return null;
        }
    }

    public static Object renderSubEmojiTrayHeader(Object wu1Obj, Object composer, Object changedObj) {
        if (wu1Obj == null || composer == null) return null;
        try {
            Quick activeQuick = focusedQuick;
            if (activeQuick != null && !activeQuick.isBarEnabled()) return null;

            ClassLoader cl = composer.getClass().getClassLoader();
            Class<?> composerCls = Class.forName("androidx.compose.runtime.Composer", false, cl);
            Class<?> compLocalCls = Class.forName("androidx.compose.runtime.CompositionLocal", false, cl);
            Class<?> pm8Cls = Class.forName("pm8", false, cl);
            Class<?> stateCls = Class.forName("androidx.compose.runtime.State", false, cl);
            Class<?> modifierCls = Class.forName("androidx.compose.ui.Modifier", false, cl);
            Class<?> modifierCompCls = Class.forName("androidx.compose.ui.Modifier$Companion", false, cl);
            Class<?> sizeKtCls = Class.forName("androidx.compose.foundation.layout.SizeKt", false, cl);
            Class<?> paddingKtCls = Class.forName("androidx.compose.foundation.layout.PaddingKt", false, cl);
            Class<?> rowKtCls = Class.forName("androidx.compose.foundation.layout.RowKt", false, cl);
            Class<?> arrCls = Class.forName("androidx.compose.foundation.layout.Arrangement", false, cl);
            Class<?> arrHorizCls = Class.forName("androidx.compose.foundation.layout.Arrangement$Horizontal", false, cl);
            Class<?> alignCompCls = Class.forName("androidx.compose.ui.Alignment$Companion", false, cl);
            Class<?> alignVertCls = Class.forName("androidx.compose.ui.Alignment$Vertical", false, cl);
            Class<?> rowScopeInstCls = Class.forName("androidx.compose.foundation.layout.RowScopeInstance", false, cl);
            Class<?> composedModCls = Class.forName("androidx.compose.ui.ComposedModifierKt", false, cl);
            Class<?> uiNodeCompCls = Class.forName("androidx.compose.ui.node.ComposeUiNode$Companion", false, cl);
            Class<?> updaterCls = Class.forName("androidx.compose.runtime.Updater", false, cl);
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0", false, cl);
            Class<?> fn1Cls = Class.forName("kotlin.jvm.functions.Function1", false, cl);
            Class<?> fn2Cls = Class.forName("kotlin.jvm.functions.Function2", false, cl);
            Class<?> painterCls = Class.forName("androidx.compose.ui.graphics.painter.Painter", false, cl);
            Class<?> colorCls = Class.forName("androidx.compose.ui.graphics.Color", false, cl);
            Class<?> padValuesCls = Class.forName("androidx.compose.foundation.layout.PaddingValues", false, cl);
            Class<?> alignCls = Class.forName("androidx.compose.ui.Alignment", false, cl);
            Class<?> contentScaleCls = Class.forName("androidx.compose.ui.layout.ContentScale", false, cl);
            Class<?> xl8Cls = Class.forName("xl8", false, cl);
            Class<?> rv1Cls = Class.forName("rv1", false, cl);
            Object unitInstance = Class.forName("kotlin.Unit", false, cl).getField("a").get(null);

            int changed = ((Integer) changedObj).intValue();
            boolean shouldExec = Boolean.TRUE.equals(
                composerCls.getMethod("s", int.class, boolean.class).invoke(composer, changed & 1, (changed & 17) != 16)
            );
            if (!shouldExec) {
                composerCls.getMethod("M").invoke(composer);
                return unitInstance;
            }

            int mode = wu1Obj.getClass().getField("V").getInt(wu1Obj);
            Object gp2Obj = wu1Obj.getClass().getField("W").get(wu1Obj);
            String str = (String) gp2Obj.getClass().getField("b").get(gp2Obj);
            String str2 = (String) gp2Obj.getClass().getField(mode == 0 ? "i" : "h").get(gp2Obj);
            if (str2 == null) str2 = "";

            Object companion = modifierCompCls.getField("V").get(null);
            Object fillW = sizeKtCls.getMethod("f", modifierCls, float.class).invoke(null, companion, 1.0f);
            float bottomDp = mode == 0 ? 9.0f : 10.0f;
            Object rowMod = paddingKtCls.getMethod("j", modifierCls, float.class, float.class, float.class, float.class, int.class)
                .invoke(null, fillW, 0f, 15f, 0f, bottomDp, 5);

            Object startArr = arrCls.getField("a").get(null);
            Object centerVert = alignCompCls.getField("k").get(null);
            Object rowPolicy = rowKtCls.getMethod("a", arrHorizCls, alignVertCls, composerCls, int.class)
                .invoke(null, startArr, centerVert, composer, 48);
            long hashLong = ((Long) composerCls.getMethod("o").invoke(composer)).longValue();
            int hash = Long.hashCode(hashLong);
            Object localMap = composerCls.getMethod("q").invoke(composer);
            Object materialized = composedModCls.getMethod("c", composerCls, modifierCls).invoke(null, composer, rowMod);

            composerCls.getMethod("J").invoke(composer);
            boolean inserting = Boolean.TRUE.equals(composerCls.getMethod("g").invoke(composer));
            if (inserting) {
                composerCls.getMethod("L", fn0Cls).invoke(composer, uiNodeCompCls.getField("b").get(null));
            } else {
                composerCls.getMethod("r").invoke(composer);
            }
            java.lang.reflect.Method updaterSet = updaterCls.getMethod("d", composerCls, Object.class, fn2Cls);
            updaterSet.invoke(null, composer, rowPolicy, uiNodeCompCls.getField("f").get(null));
            updaterSet.invoke(null, composer, localMap, uiNodeCompCls.getField("e").get(null));
            updaterSet.invoke(null, composer, Integer.valueOf(hash), uiNodeCompCls.getField("g").get(null));
            updaterCls.getMethod("c", composerCls, fn1Cls).invoke(null, composer, uiNodeCompCls.getField("h").get(null));
            updaterSet.invoke(null, composer, materialized, uiNodeCompCls.getField("d").get(null));

            // Left: original subscription pack header via rv1.d(...)
            Object rowScope = rowScopeInstCls.getField("a").get(null);
            Object titleMod = rowScopeInstCls.getMethod("a", modifierCls, float.class, boolean.class)
                .invoke(rowScope, companion, 1.0f, Boolean.TRUE);
            rv1Cls.getMethod("d", int.class, composerCls, modifierCls, String.class, String.class)
                .invoke(null, Integer.valueOf(0), composer, titleMod, str, str2);

            // Right: square-plus button
            Object themeState = composerCls.getMethod("n", compLocalCls).invoke(composer, pm8Cls.getField("a").get(null));
            Object theme = stateCls.getMethod("getValue").invoke(themeState);
            long titleColorLong = ((Long) theme.getClass().getMethod("l").invoke(theme)).longValue();
            Object painter = getComposePainter(cl, Icons.Kind.SQUARE_PLUS);
            Object plusColor = colorCls.getConstructor(long.class).newInstance(titleColorLong);
            Object btnMod = sizeKtCls.getMethod("r", modifierCls, float.class).invoke(null, companion, 20.0f);
            Object onAdd = java.lang.reflect.Proxy.newProxyInstance(cl, new Class<?>[]{fn0Cls}, (proxy, m, args) -> {
                if ("invoke".equals(m.getName())) {
                    MAIN.post(() -> {
                        Quick q = focusedQuick;
                        if (q != null) q.openAddDialog();
                    });
                    return unitInstance;
                }
                if ("hashCode".equals(m.getName())) return System.identityHashCode(proxy);
                if ("equals".equals(m.getName())) return proxy == (args != null && args.length > 0 ? args[0] : null);
                if ("toString".equals(m.getName())) return "QuickSubTrayAddEmoji";
                return null;
            });

            xl8Cls.getMethod(
                "c",
                painterCls, String.class, colorCls, fn0Cls, modifierCls,
                boolean.class, boolean.class, padValuesCls, float.class,
                colorCls, Class.forName("androidx.compose.ui.graphics.Shape", false, cl),
                alignCls, contentScaleCls, composerCls, int.class, int.class, int.class
            ).invoke(
                null,
                painter, "이모티콘 고정", plusColor, onAdd, btnMod,
                Boolean.FALSE, Boolean.TRUE, null, 0f,
                null, null, null, null,
                composer, 0x00180008, 0, 8096
            );

            composerCls.getMethod("w").invoke(composer);
            return unitInstance;
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "renderSubEmojiTrayHeader", ex);
            return null;
        }
    }

    static void toggleFocusedBar() {
        Quick q = focusedQuick;
        if (q == null) return;
        q.collapsed = !q.collapsed;
        syncCollapsedState(q.collapsed);
        syncInset(q, q.lastShown);
        q.refresh();
    }

    static void syncCollapsedState(boolean value) {
        Object st = collapsedComposeState;
        if (st == null) return;
        try {
            st.getClass().getMethod("setValue", Object.class).invoke(st, Boolean.valueOf(value));
        } catch (Exception ignored) {
        }
    }

    static void syncKbPinnedState(boolean value) {
        Object st = kbPinnedComposeState;
        if (st == null) return;
        try {
            st.getClass().getMethod("setValue", Object.class).invoke(st, Boolean.valueOf(value));
        } catch (Exception ignored) {
        }
    }

    static void toggleKeyboardPin() {
        Quick q = focusedQuick;
        if (q == null) return;
        boolean next = !q.isKeyboardPinned();
        q.prefs.edit().putBoolean("kb_pinned", next).apply();
        syncKbPinnedState(next);
        if (next) q.showKeyboard();
    }

    public static boolean shouldSuppressKeyboardHide(Object v34Obj) {
        Quick q = focusedQuick;
        if (q == null || q.model != v34Obj || !q.isKeyboardPinned()) return false;
        if (hasActiveOverlay() || !q.input.hasWindowFocus()) return false;
        return (SystemClock.uptimeMillis() - q.lastSendMs) < 600L;
    }

    boolean isKeyboardPinned() {
        return prefs.getBoolean("kb_pinned", false);
    }

    void showKeyboard() {
        if (!input.isAttachedToWindow() || !input.isShown() || !input.isEnabled() || !input.hasWindowFocus() || hasActiveOverlay()) return;
        input.requestFocus();
        InputMethodManager imm = (InputMethodManager) input.getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
    }

    void openAddDialog() {
        List<String> fromInput = extractInputEmojis();
        if (!fromInput.isEmpty()) {
            edit(null, Words.join(fromInput));
        } else if (last != null) {
            edit(null, last);
        } else {
            toast("기본 이모티콘 창에서 이모티콘을 하나 이상 선택하세요");
        }
    }

    public static void bind(Object m) {
        if (m == null) return;
        bind(m, 0);
    }

    private static void bind(Object m, int attempt) {
        MAIN.postDelayed(() -> {
            try {
                String cls = m.getClass().getName();
                if (!cls.equals("ll9") && !cls.equals("dw1")) return;
                EditText e = chat(m);
                if (e == null || !e.isAttachedToWindow()) {
                    if (attempt < 15) bind(m, attempt + 1);
                    return;
                }
                Quick q = get(e);
                if (q == null) {
                    View root = e.getRootView().findViewById(android.R.id.content);
                    if (!(root instanceof FrameLayout)) return;
                    q = new Quick(m, e, (FrameLayout) root);
                    active.put(e, new WeakReference<>(q));
                }
                focusedQuick = q;
                Object state = colors.get();
                if (state != null) q.palette = Class.forName("androidx.compose.runtime.State").getMethod("getValue").invoke(state);
            } catch (Exception ex) {
                android.util.Log.w("QuickEmoji", "bind", ex);
            }
        }, attempt == 0 ? 0L : 100L);
    }

    public static void learn(Object m, Object emoji, Object theme) {
        try {
            Quick q = get(chat(m));
            if (q == null || q.editing || q.model != m) return;
            String type = emoji.getClass().getName();
            if (!type.equals("wua") && !type.equals("ota")) return;
            q.palette = theme;
            String id = (type.equals("ota") ? "u:" : "c:") + emoji.getClass().getMethod("getId").invoke(emoji);
            q.last = id;
            q.lastUrl = null;
            if (type.equals("wua")) {
                Object u = emoji.getClass().getMethod("a").invoke(emoji);
                if (u instanceof String && !((String) u).isEmpty()) {
                    q.lastUrl = (String) u;
                    q.urls.put(id, q.lastUrl);
                    q.loadIcon(id, q.lastUrl);
                }
            }
            q.refresh();
        } catch (Exception ex) {
            android.util.Log.w("QuickEmoji", "learn", ex);
        }
    }

    public static boolean confirm(View v, int code, KeyEvent event) {
        Quick q = get(v);
        if (q == null || q.editing || !v.hasFocus()) return false;
        boolean isSendTrigger = (event != null && event.getAction() == KeyEvent.ACTION_DOWN && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && !event.isShiftPressed())
            || (event == null && (code == 4 || code == 6 || code == 0));
        if (!isSendTrigger) return false;
        if (q.prefs.getBoolean("enter", true) && q.complete(q.input.getSelectionEnd(), false)) {
            return true;
        }
        if (q.isKeyboardPinned()) {
            q.lastSendMs = SystemClock.uptimeMillis();
            MAIN.postDelayed(q::showKeyboard, 80L);
        }
        return false;
    }

    Quick(Object m, EditText e, FrameLayout r) {
        model = m;
        input = e;
        root = r;
        Context c = e.getContext();
        prefs = c.getSharedPreferences("quick_emoji_v1", 0);
        loadPrefs();

        dock = new LinearLayout(c);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER_VERTICAL);
        dock.setElevation(dp(2));

        strip = new HorizontalScrollView(c);
        strip.setHorizontalScrollBarEnabled(false);
        row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        strip.addView(row, new ViewGroup.LayoutParams(-2, -1));

        root.addView(dock, new FrameLayout.LayoutParams(-1, dp(BAR_HEIGHT_DP)));
        e.addOnAttachStateChangeListener(this);
        e.addTextChangedListener(this);
        e.getViewTreeObserver().addOnPreDrawListener(layout);
        e.getViewTreeObserver().addOnWindowFocusChangeListener(winFocus);
        syncKbPinnedState(isKeyboardPinned());
        if (isKeyboardPinned()) {
            MAIN.postDelayed(this::showKeyboard, 350L);
        }
        render();
    }

    void loadPrefs() {
        pins.clear();
        urls.clear();
        try {
            JSONArray a = new JSONArray(prefs.getString("pins", DEFAULT_PINS));
            for (int i = 0; i < a.length(); i++) {
                JSONArray item = a.getJSONArray(i);
                pins.put(item.getString(0), item.getString(1));
            }
        } catch (JSONException ignored) {
        }
        try {
            JSONObject u = new JSONObject(prefs.getString("urls", "{}"));
            Iterator<String> it = u.keys();
            while (it.hasNext()) {
                String k = it.next();
                String v = u.optString(k, "");
                if (!v.isEmpty()) urls.put(k, v);
            }
        } catch (JSONException ignored) {
        }
    }

    int dp(int n) {
        return Math.round(input.getResources().getDisplayMetrics().density * n);
    }

    Drawable dockBackground() {
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(COLOR_BG);
        GradientDrawable line = new GradientDrawable();
        line.setColor(COLOR_DIVIDER);
        LayerDrawable ld = new LayerDrawable(new Drawable[]{line, fill});
        ld.setLayerInset(1, 0, Math.max(1, dp(1)), 0, 0);
        return ld;
    }

    Drawable collapsedBackground() {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE61E2024);
        bg.setCornerRadius(dp(18));
        bg.setStroke(Math.max(1, dp(1)), 0x2EFFFFFF);
        return bg;
    }

    Drawable chipBackground(boolean hit) {
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(dp(10));
        bg.setColor(hit ? 0x3800FFA3 : 0x0DFFFFFF);
        return bg;
    }

    boolean isBarEnabled() {
        return prefs.getBoolean("enabled", true);
    }

    int insetOffsetDp() {
        return Math.max(0, Math.min(16, prefs.getInt("inset_offset", 6)));
    }

    float insetExtraDp() {
        return BAR_HEIGHT_DP + insetOffsetDp();
    }

    static boolean hasActiveOverlay() {
        try {
            Class<?> ra7Cls = Class.forName("ra7");
            Object mapObj = ra7Cls.getField("k").get(null);
            if (mapObj instanceof Map && !((Map<?, ?>) mapObj).isEmpty()) return true;
        } catch (Throwable ignored) {
        }
        return false;
    }

    boolean position() {
        boolean show = isBarEnabled()
            && !hasActiveOverlay()
            && input.hasWindowFocus()
            && input.isShown()
            && input.isEnabled()
            && input.getGlobalVisibleRect(visible)
            && visible.height() >= dp(10);
        boolean dockVisible = show && !collapsed;
        int visibility = dockVisible ? View.VISIBLE : View.INVISIBLE;
        if (dock.getVisibility() != visibility) dock.setVisibility(visibility);
        if (show != lastShown) {
            lastShown = show;
            if (show) {
                focusedQuick = this;
                syncCollapsedState(collapsed);
            }
            syncInset(this, show);
        }
        if (dockVisible) {
            root.getLocationOnScreen(pos);
            int rx = pos[0], ry = pos[1];
            input.getLocationOnScreen(pos);
            float inputCenterY = (pos[1] - ry) + input.getHeight() / 2f;
            int halfInputBar = dp(Math.max(20, Math.round(baseInsetDp / 2f) - insetOffsetDp()));
            float inputBarTop = inputCenterY - halfInputBar;
            float top = Math.max(0, inputBarTop - dp(BAR_HEIGHT_DP));
            if (dock.getX() != 0f) dock.setX(0f);
            if (dock.getY() != top) dock.setY(top);
        }
        return true;
    }

    public void onViewAttachedToWindow(View v) {
    }

    public void onViewDetachedFromWindow(View v) {
        v.getViewTreeObserver().removeOnPreDrawListener(layout);
        v.getViewTreeObserver().removeOnWindowFocusChangeListener(winFocus);
        input.removeTextChangedListener(this);
        v.removeOnAttachStateChangeListener(this);
        MAIN.removeCallbacks(redraw);
        active.remove(v);
        lastShown = false;
        if (focusedQuick == this) {
            focusedQuick = null;
            syncInset(this, false);
        }
        dock.setVisibility(View.GONE);
        MAIN.post(() -> root.removeView(dock));
    }

    void refresh() {
        MAIN.removeCallbacks(redraw);
        MAIN.post(redraw);
    }

    void toast(String s) {
        Toast.makeText(input.getContext(), s, Toast.LENGTH_SHORT).show();
    }

    void save() {
        JSONArray a = new JSONArray();
        for (Map.Entry<String, String> p : pins.entrySet()) {
            a.put(new JSONArray().put(p.getKey()).put(p.getValue()));
        }
        JSONObject u = new JSONObject();
        for (Map.Entry<String, String> e : urls.entrySet()) {
            try {
                u.put(e.getKey(), e.getValue());
            } catch (JSONException ignored) {
            }
        }
        prefs.edit().putString("pins", a.toString()).putString("urls", u.toString()).apply();
        refresh();
    }

    ImageView iconButton(Icons.Kind kind, int color, int widthDp, String desc, Runnable action) {
        ImageView iv = new ImageView(input.getContext());
        iv.setImageDrawable(Icons.of(kind, color, dp(19)));
        iv.setScaleType(ImageView.ScaleType.CENTER);
        iv.setContentDescription(desc);
        iv.setOnClickListener(v -> action.run());
        return iv;
    }

    void render() {
        if (!input.isAttachedToWindow()) return;
        dock.removeAllViews();
        row.removeAllViews();

        FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) dock.getLayoutParams();
        if (collapsed) {
            dock.setVisibility(View.INVISIBLE);
            return;
        }

        lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        lp.height = dp(BAR_HEIGHT_DP);
        dock.setLayoutParams(lp);
        dock.setBackground(dockBackground());
        dock.setPadding(dp(4), dp(1), dp(2), 0);

        LinearLayout.LayoutParams stripLp = new LinearLayout.LayoutParams(0, -1, 1f);
        dock.addView(strip, stripLp);

        String prefix = Words.token(input.getText(), input.getSelectionEnd());
        for (int pass = 0; pass < 2; pass++) {
            for (Map.Entry<String, String> item : pins.entrySet()) {
                String key = item.getKey(), id = item.getValue();
                boolean hit = !prefix.isEmpty() && key.startsWith(prefix);
                if (hit != (pass == 0)) continue;
                addEmojiChip(key, id, hit);
            }
        }

        View divider = new View(input.getContext());
        divider.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams divLp = new LinearLayout.LayoutParams(Math.max(1, dp(1)), dp(18));
        divLp.setMargins(dp(2), 0, dp(2), 0);
        dock.addView(divider, divLp);

        ImageView gear = iconButton(Icons.Kind.SETTINGS, COLOR_ICON, 34, "자동완성 설정", this::settings);
        dock.addView(gear, new LinearLayout.LayoutParams(dp(34), -1));

        strip.scrollTo(0, 0);
    }

    void addEmojiChip(String key, String value, boolean hit) {
        Context c = input.getContext();
        LinearLayout chip = new LinearLayout(c);
        chip.setOrientation(LinearLayout.HORIZONTAL);
        chip.setGravity(Gravity.CENTER);
        chip.setBackground(chipBackground(hit));
        chip.setContentDescription(key);
        chip.setMinimumWidth(dp(34));
        List<String> items = Words.split(value);
        if (items.isEmpty()) return;
        int padH = (hit && items.size() > 1) ? dp(6) : dp(4);
        chip.setPadding(padH, 0, padH, 0);
        for (String item : items) {
            if (icons.get(item) == null && item.startsWith("c:")) {
                String url = resolveUrl(item);
                if (url != null) loadIcon(item, url);
            }
        }

        if (items.size() == 1) {
            addChipItemView(chip, key, items.get(0), false, 24);
        } else if (Words.allSame(items)) {
            addChipItemView(chip, key, items.get(0), false, 22);
            TextView count = new TextView(c);
            count.setText("×" + items.size());
            count.setTextSize(10);
            count.setTypeface(Typeface.DEFAULT_BOLD);
            count.setTextColor(COLOR_MINT);
            count.setPadding(dp(2), 0, 0, 0);
            chip.addView(count);
            if (hit) addHitLabel(chip, key);
        } else {
            int shown = Math.min(3, items.size());
            for (int i = 0; i < shown; i++) {
                View v = addChipItemView(chip, key, items.get(i), false, 20);
                if (i > 0 && v.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                    ((LinearLayout.LayoutParams) v.getLayoutParams()).leftMargin = dp(1);
                }
            }
            if (items.size() > shown) {
                TextView more = new TextView(c);
                more.setText("+" + (items.size() - shown));
                more.setTextSize(10);
                more.setTypeface(Typeface.DEFAULT_BOLD);
                more.setTextColor(COLOR_MINT);
                more.setPadding(dp(2), 0, 0, 0);
                chip.addView(more);
            }
            if (hit) addHitLabel(chip, key);
        }

        chip.setOnClickListener(v -> {
            int end = input.getSelectionEnd();
            String token = Words.token(input.getText(), end);
            insert(value, key.startsWith(token) ? token.length() : 0);
        });
        chip.setOnLongClickListener(v -> {
            edit(key, value);
            return true;
        });

        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, dp(32));
        clp.setMargins(dp(2), 0, dp(2), 0);
        row.addView(chip, clp);
    }

    View addChipItemView(LinearLayout chip, String key, String id, boolean hitInline, int iconDp) {
        Context c = input.getContext();
        Drawable.ConstantState icon = icons.get(id);
        if (icon != null) {
            ImageView iv = new ImageView(c);
            Drawable d = icon.newDrawable(input.getResources()).mutate();
            iv.setImageDrawable(d);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            chip.addView(iv, new LinearLayout.LayoutParams(dp(iconDp), dp(iconDp)));
            return iv;
        } else if (id.startsWith("u:")) {
            TextView tv = new TextView(c);
            tv.setText(hitInline ? id.substring(2) + " " + key : id.substring(2));
            tv.setTextSize(hitInline ? 14 : (iconDp <= 22 ? 15 : 18));
            tv.setTextColor(hitInline ? COLOR_MINT : COLOR_TEXT);
            tv.setGravity(Gravity.CENTER);
            chip.addView(tv);
            return tv;
        } else {
            TextView tv = new TextView(c);
            tv.setText(hitInline ? key : "★");
            tv.setTextSize(12);
            tv.setTextColor(hitInline ? COLOR_MINT : COLOR_ICON);
            tv.setGravity(Gravity.CENTER);
            chip.addView(tv);
            return tv;
        }
    }

    void addHitLabel(LinearLayout chip, String key) {
        TextView tv = new TextView(input.getContext());
        tv.setText(key);
        tv.setTextSize(12);
        tv.setTextColor(COLOR_MINT);
        tv.setPadding(dp(5), 0, 0, 0);
        chip.addView(tv);
    }

    List<String> extractInputEmojis() {
        List<String> result = new ArrayList<>();
        Editable s = input.getText();
        if (s == null || s.length() == 0) return result;
        DynamicDrawableSpan[] all = s.getSpans(0, s.length(), DynamicDrawableSpan.class);
        List<DynamicDrawableSpan> spans = new ArrayList<>();
        for (DynamicDrawableSpan sp : all) {
            if ("vp2".equals(sp.getClass().getName())) spans.add(sp);
        }
        Collections.sort(spans, (a, b) -> Integer.compare(s.getSpanStart(a), s.getSpanStart(b)));
        int cursor = 0;
        for (DynamicDrawableSpan sp : spans) {
            int st = s.getSpanStart(sp);
            int en = s.getSpanEnd(sp);
            if (st < cursor) continue;
            extractUnicodeEmojis(s, cursor, st, result);
            try {
                Object rawId = field(sp, "X");
                if (rawId != null) {
                    String cid = "c:" + rawId;
                    result.add(cid);
                    Drawable.ConstantState dcs = sp.getDrawable().getConstantState();
                    if (dcs != null && icons.size() < 80) icons.put(cid, dcs);
                }
            } catch (Exception ignored) {
            }
            cursor = Math.max(cursor, en);
        }
        extractUnicodeEmojis(s, cursor, s.length(), result);
        return result;
    }

    static void extractUnicodeEmojis(CharSequence s, int start, int end, List<String> out) {
        int i = start;
        while (i < end) {
            int cp = Character.codePointAt(s, i);
            int len = Character.charCount(cp);
            if (isEmojiCodePoint(cp)) {
                int j = i + len;
                while (j < end) {
                    int next = Character.codePointAt(s, j);
                    int nlen = Character.charCount(next);
                    if (next == 0xFE0F || next == 0x20E3 || (next >= 0x1F3FB && next <= 0x1F3FF)) {
                        j += nlen;
                    } else if (next == 0x200D && j + nlen < end) {
                        int after = Character.codePointAt(s, j + nlen);
                        j += nlen + Character.charCount(after);
                    } else {
                        break;
                    }
                }
                out.add("u:" + s.subSequence(i, j));
                i = j;
            } else {
                i += len;
            }
        }
    }

    static boolean isEmojiCodePoint(int cp) {
        return cp >= 0x1F000
            || (cp >= 0x2600 && cp <= 0x27BF)
            || (cp >= 0x2300 && cp <= 0x23FF)
            || cp == 0x2B50 || cp == 0x2B55 || cp == 0x203C || cp == 0x2049;
    }

    String resolveUrl(String id) {
        String cached = urls.get(id);
        if (cached != null && !cached.isEmpty()) return cached;
        if (!id.startsWith("c:")) return null;
        try {
            Object emoji = available(id.substring(2));
            if (emoji != null) {
                Object u = emoji.getClass().getMethod("a").invoke(emoji);
                if (u instanceof String && !((String) u).isEmpty()) {
                    urls.put(id, (String) u);
                    return (String) u;
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    void loadIcon(String id, String url) {
        if (icons.containsKey(id) || url == null || url.isEmpty() || !loading.add(id)) return;
        final Context appCtx = input.getContext().getApplicationContext();
        IO.execute(() -> {
            try {
                File dir = new File(appCtx.getCacheDir(), "quick_emoji_icons");
                if (!dir.exists()) dir.mkdirs();
                File file = new File(dir, Integer.toHexString(id.hashCode()) + "_" + Math.abs(url.hashCode()) + ".img");
                byte[] bytes = null;
                if (file.isFile() && file.length() > 0) {
                    bytes = readAll(new FileInputStream(file));
                } else {
                    HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
                    conn.setConnectTimeout(5000);
                    conn.setReadTimeout(5000);
                    try (InputStream in = conn.getInputStream()) {
                        bytes = readAll(in);
                    } finally {
                        conn.disconnect();
                    }
                    if (bytes != null && bytes.length > 0) {
                        try (FileOutputStream out = new FileOutputStream(file)) {
                            out.write(bytes);
                        } catch (IOException ignored) {
                        }
                    }
                }
                if (bytes != null && bytes.length > 0) {
                    Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                    if (bmp != null) {
                        Drawable.ConstantState st = new BitmapDrawable(appCtx.getResources(), bmp).getConstantState();
                        if (st != null) {
                            MAIN.post(() -> {
                                icons.put(id, st);
                                refresh();
                            });
                        }
                    }
                }
            } catch (Exception ignored) {
            } finally {
                loading.remove(id);
            }
        });
    }

    static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int n;
        while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
        return out.toByteArray();
    }

    void settings() {
        MorpheSettings.open(input.getContext(), this);
    }

    void edit(String old, String initialValue) {
        Context c = input.getContext();
        final List<String> items = new ArrayList<>(Words.split(initialValue));
        if (items.isEmpty()) return;

        LinearLayout container = new LinearLayout(c);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(20), dp(12), dp(20), dp(4));

        HorizontalScrollView previewScroll = new HorizontalScrollView(c);
        previewScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout previewRow = new LinearLayout(c);
        previewRow.setOrientation(LinearLayout.HORIZONTAL);
        previewRow.setGravity(Gravity.CENTER_VERTICAL);
        previewScroll.addView(previewRow, new ViewGroup.LayoutParams(-2, dp(36)));
        container.addView(previewScroll, new LinearLayout.LayoutParams(-1, dp(38)));

        TextView countInfo = new TextView(c);
        countInfo.setTextSize(12);
        countInfo.setTextColor(0xFF8E959E);
        countInfo.setPadding(0, dp(4), 0, dp(8));
        container.addView(countInfo);

        Runnable renderPreview = () -> {
            previewRow.removeAllViews();
            for (int i = 0; i < items.size(); i++) {
                String it = items.get(i);
                if (icons.get(it) == null && it.startsWith("c:")) {
                    String u = resolveUrl(it);
                    if (u != null) loadIcon(it, u);
                }
                Drawable.ConstantState st = icons.get(it);
                View v;
                if (st != null) {
                    ImageView iv = new ImageView(c);
                    iv.setImageDrawable(st.newDrawable(input.getResources()).mutate());
                    iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
                    v = iv;
                    previewRow.addView(iv, new LinearLayout.LayoutParams(dp(28), dp(28)));
                } else {
                    TextView tv = new TextView(c);
                    tv.setText(it.startsWith("u:") ? it.substring(2) : "★");
                    tv.setTextSize(it.startsWith("u:") ? 20 : 14);
                    tv.setGravity(Gravity.CENTER);
                    v = tv;
                    previewRow.addView(tv, new LinearLayout.LayoutParams(dp(28), dp(28)));
                }
                if (i > 0 && v.getLayoutParams() instanceof LinearLayout.LayoutParams) {
                    ((LinearLayout.LayoutParams) v.getLayoutParams()).leftMargin = dp(4);
                }
            }
            countInfo.setText("이모티콘 " + items.size() + "개 (최대 10개)");
        };
        renderPreview.run();

        LinearLayout actions = new LinearLayout(c);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, 0, 0, dp(10));

        Button dupBtn = new Button(c, null, android.R.attr.buttonStyleSmall);
        dupBtn.setText("+ 반복");
        dupBtn.setOnClickListener(v -> {
            if (items.size() >= 10) {
                toast("최대 10개까지 등록할 수 있습니다");
                return;
            }
            items.add(items.get(items.size() - 1));
            renderPreview.run();
        });
        actions.addView(dupBtn);

        if (last != null) {
            Button addLastBtn = new Button(c, null, android.R.attr.buttonStyleSmall);
            addLastBtn.setText("+ 최근 선택");
            addLastBtn.setOnClickListener(v -> {
                if (items.size() >= 10) {
                    toast("최대 10개까지 등록할 수 있습니다");
                    return;
                }
                items.add(last);
                if (lastUrl != null && !lastUrl.isEmpty()) urls.put(last, lastUrl);
                renderPreview.run();
            });
            actions.addView(addLastBtn);
        }

        Button popBtn = new Button(c, null, android.R.attr.buttonStyleSmall);
        popBtn.setText("← 지우기");
        popBtn.setOnClickListener(v -> {
            if (items.size() > 1) {
                items.remove(items.size() - 1);
                renderPreview.run();
            }
        });
        actions.addView(popBtn);
        container.addView(actions);

        EditText box = new EditText(c);
        box.setSingleLine();
        box.setHint("예) 포포하트 또는 ㅍㅎ");
        box.setText(old);
        box.selectAll();
        container.addView(box, new LinearLayout.LayoutParams(-1, -2));

        AlertDialog.Builder b = new AlertDialog.Builder(c)
            .setTitle(old == null ? "이모티콘 고정" : "이모티콘 편집")
            .setView(container)
            .setNegativeButton("취소", null)
            .setPositiveButton("저장", null);
        if (old != null) b.setNeutralButton("삭제", (d, i) -> {
            pins.remove(old);
            save();
        });
        AlertDialog dialog = b.show();
        dialog.getButton(-1).setOnClickListener(v -> {
            String key = box.getText().toString().trim();
            if (!Words.valid(key) || (!key.equals(old) && pins.containsKey(key))) {
                box.setError("중복과 공백 없이 1~24자로 입력하세요");
                return;
            }
            String joined = Words.join(items);
            for (String it : items) {
                if (it.startsWith("c:")) resolveUrl(it);
            }
            if (old != null) {
                LinkedHashMap<String, String> rebuilt = new LinkedHashMap<>();
                for (Map.Entry<String, String> e : pins.entrySet()) {
                    if (e.getKey().equals(old)) rebuilt.put(key, joined);
                    else rebuilt.put(e.getKey(), e.getValue());
                }
                pins.clear();
                pins.putAll(rebuilt);
            } else {
                pins.put(key, joined);
            }
            save();
            dialog.dismiss();
        });
    }

    // Mirror dw1.Z: only enabled packs, never replay a cached subscription object.
    Object available(String id) throws Exception {
        Object live = field(model, "y0");
        Object packs = live.getClass().getMethod("getValue").invoke(live);
        if (packs instanceof List) {
            for (Object pack : (List<?>) packs) {
                if (!Boolean.TRUE.equals(field(pack, "d"))) continue;
                for (Object item : (List<?>) field(pack, "n")) {
                    if (item.getClass().getName().equals("wua") && id.equals(item.getClass().getMethod("getId").invoke(item))) {
                        return item;
                    }
                }
            }
        }
        return null;
    }

    boolean insert(String value, int erase) {
        if (editing || !input.isEnabled() || !input.isShown()) return false;
        List<String> items = Words.split(value);
        if (items.isEmpty()) return false;
        int end = input.getSelectionEnd();
        if (end < erase || end != input.getSelectionStart()) return false;
        Editable text = input.getText();
        CharSequence original = new SpannableStringBuilder(text, end - erase, end);
        boolean changed = false;
        try {
            List<Object> resolved = new ArrayList<>(items.size());
            boolean hasChzzk = false;
            for (String item : items) {
                if (item.startsWith("u:")) {
                    resolved.add(item.substring(2));
                } else {
                    hasChzzk = true;
                    Object emoji = available(item.substring(2));
                    if (emoji == null || palette == null) {
                        toast("이 채널의 기본 이모티콘 창에서 사용 가능 여부를 확인하세요");
                        return false;
                    }
                    resolved.add(emoji);
                }
            }
            java.lang.reflect.Method method = null;
            if (hasChzzk) {
                if (!input.requestFocus() || model.getClass().getMethod("M").invoke(model) != input) return false;
                method = model.getClass().getMethod("R", Class.forName("np2"), Class.forName("ij8"));
            }

            editing = true;
            BaseInputConnection.removeComposingSpans(text);
            int startPos = end - erase;
            if (erase > 0) {
                text.delete(startPos, end);
                changed = true;
            }
            int beforeAll = text.length();
            for (Object obj : resolved) {
                if (obj instanceof String) {
                    int pos = Math.max(0, Math.min(input.getSelectionEnd(), text.length()));
                    text.insert(pos, (String) obj);
                } else {
                    method.invoke(model, obj, palette);
                }
            }
            if (text.length() <= beforeAll) return false;
            changed = false;
            return true;
        } catch (Exception ex) {
            android.util.Log.w("QuickEmoji", "insert", ex);
            return false;
        } finally {
            if (changed && end - erase <= text.length()) text.insert(end - erase, original);
            editing = false;
            refresh();
        }
    }

    boolean complete(int end, boolean space) {
        if (input.getSelectionStart() != end || input.getSelectionEnd() != end) return false;
        String key = Words.token(input.getText(), end - (space ? 1 : 0));
        String id = pins.get(key);
        if (id == null) return false;
        // Consume a matched Enter even if the emoji became unavailable.
        // Otherwise CHZZK could post the literal shortcut to live chat.
        boolean inserted = insert(id, key.length() + (space ? 1 : 0));
        return inserted || !space;
    }

    boolean space;

    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        prevTextLen = s == null ? 0 : s.length();
    }

    public void onTextChanged(CharSequence s, int start, int before, int count) {
        space = !editing && count == 1 && s.charAt(start) == ' ' && input.hasFocus() && prefs.getBoolean("space", true);
    }

    public void afterTextChanged(Editable s) {
        if (editing) return;
        if (prevTextLen > 0 && s.length() == 0 && input.hasFocus() && isKeyboardPinned()) {
            lastSendMs = SystemClock.uptimeMillis();
            MAIN.postDelayed(this::showKeyboard, 80L);
        }
        if (space) {
            space = false;
            int end = input.getSelectionEnd();
            if (end > 0 && s.charAt(end - 1) == ' ') complete(end, true);
        }
        for (DynamicDrawableSpan span : s.getSpans(0, s.length(), DynamicDrawableSpan.class)) {
            if (!span.getClass().getName().equals("vp2")) continue;
            try {
                Drawable.ConstantState state = span.getDrawable().getConstantState();
                if (state != null && icons.size() < 80) icons.put("c:" + field(span, "X"), state);
            } catch (Exception ignored) {
            }
        }
        refresh();
    }
}
