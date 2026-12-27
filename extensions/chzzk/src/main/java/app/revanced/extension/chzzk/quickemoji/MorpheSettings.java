package app.revanced.extension.chzzk.quickemoji;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * CHZZK Profile Drawer "Morphe 설정" entry and Laboratory-matched dark tweak settings screen.
 */
public final class MorpheSettings {
    private static final int DRAWABLE_SETTING_ICON = 0x7f0804cf; // R.drawable.ds_ico_setting
    private static final int FONT_CHZZK_DISPLAY = 0x7f090006;    // R.font.sdnemony2_ttf_dbasicbd
    private static final int COLOR_BG = 0xFF141517;
    private static final int COLOR_SURFACE = 0xFF1C1E22;
    private static final int COLOR_DRAG = 0xFF262A30;
    private static final int COLOR_DIVIDER = 0x12FFFFFF;
    private static final int COLOR_MINT = 0xFF00FFA3;
    private static final int COLOR_TEXT = 0xFFF3F5F6;
    private static final int COLOR_SUBTEXT = 0xFF8E959E;
    private static final int COLOR_HANDLE = 0xFF6E757E;
    private static final int COLOR_DANGER = 0xFFFF6B6B;
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    public static void addHomeTopBarButton(Object composer) {
        if (composer == null) return;
        try {
            ClassLoader cl = composer.getClass().getClassLoader();
            Class<?> composerCls = Class.forName("androidx.compose.runtime.Composer", false, cl);
            Class<?> compLocalCls = Class.forName("androidx.compose.runtime.CompositionLocal", false, cl);
            Class<?> localsCls = Class.forName("androidx.compose.ui.platform.AndroidCompositionLocals_androidKt", false, cl);
            Class<?> pm8Cls = Class.forName("pm8", false, cl);
            Class<?> stateCls = Class.forName("androidx.compose.runtime.State", false, cl);
            Class<?> painterResCls = Class.forName("androidx.compose.ui.res.PainterResources_androidKt", false, cl);
            Class<?> painterCls = Class.forName("androidx.compose.ui.graphics.painter.Painter", false, cl);
            Class<?> colorCls = Class.forName("androidx.compose.ui.graphics.Color", false, cl);
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0", false, cl);
            Class<?> modifierCls = Class.forName("androidx.compose.ui.Modifier", false, cl);
            Class<?> modifierCompCls = Class.forName("androidx.compose.ui.Modifier$Companion", false, cl);
            Class<?> wd5Cls = Class.forName("wd5", false, cl);
            Class<?> clipKtCls = Class.forName("androidx.compose.ui.draw.ClipKt", false, cl);
            Class<?> shapeCls = Class.forName("androidx.compose.ui.graphics.Shape", false, cl);
            Class<?> roundedCls = Class.forName("androidx.compose.foundation.shape.RoundedCornerShapeKt", false, cl);
            Class<?> sizeKtCls = Class.forName("androidx.compose.foundation.layout.SizeKt", false, cl);
            Class<?> padValuesCls = Class.forName("androidx.compose.foundation.layout.PaddingValues", false, cl);
            Class<?> padImplCls = Class.forName("androidx.compose.foundation.layout.PaddingValuesImpl", false, cl);
            Class<?> alignCls = Class.forName("androidx.compose.ui.Alignment", false, cl);
            Class<?> contentScaleCls = Class.forName("androidx.compose.ui.layout.ContentScale", false, cl);
            Class<?> contentScaleCompCls = Class.forName("androidx.compose.ui.layout.ContentScale$Companion", false, cl);
            Class<?> xl8Cls = Class.forName("xl8", false, cl);
            Object unitInstance = Class.forName("kotlin.Unit", false, cl).getField("a").get(null);

            Method composeLocalRead = composerCls.getMethod("n", compLocalCls);
            Context context = (Context) composeLocalRead.invoke(composer, localsCls.getField("b").get(null));
            Object themeState = composeLocalRead.invoke(composer, pm8Cls.getField("a").get(null));
            Object theme = stateCls.getMethod("getValue").invoke(themeState);
            long iconColorLong = ((Long) theme.getClass().getMethod("i").invoke(theme)).longValue();
            Object colorObj = colorCls.getConstructor(long.class).newInstance(iconColorLong);

            Object painter = painterResCls.getMethod("a", int.class, int.class, composerCls)
                .invoke(null, DRAWABLE_SETTING_ICON, 0, composer);

            Object mod = modifierCompCls.getField("V").get(null);
            mod = wd5Cls.getMethod("j", modifierCls, float.class, float.class, int.class)
                .invoke(null, mod, 5.0f, 0f, 2);
            mod = clipKtCls.getMethod("a", modifierCls, shapeCls)
                .invoke(null, mod, roundedCls.getField("a").get(null));
            mod = sizeKtCls.getMethod("r", modifierCls, float.class)
                .invoke(null, mod, 34.0f);

            Object pad = padImplCls.getConstructor(float.class, float.class, float.class, float.class)
                .newInstance(3.0f, 3.0f, 3.0f, 3.0f);
            Object insideScale = contentScaleCompCls.getField("e").get(null);

            Object onClick = Proxy.newProxyInstance(cl, new Class<?>[]{fn0Cls}, (proxy, method, args) -> {
                if ("invoke".equals(method.getName())) {
                    MAIN.post(() -> open(context, Quick.focusedQuick));
                    return unitInstance;
                }
                return handleObjectMethod(proxy, method, args);
            });

            xl8Cls.getMethod(
                "c",
                painterCls, String.class, colorCls, fn0Cls, modifierCls,
                boolean.class, boolean.class, padValuesCls, float.class,
                colorCls, shapeCls, alignCls, contentScaleCls,
                composerCls, int.class, int.class, int.class
            ).invoke(
                null,
                painter, "Morphe 설정", colorObj, onClick, mod,
                Boolean.TRUE, Boolean.FALSE, pad, 0f,
                null, null, null, insideScale,
                composer, 12582920, 384, 3904
            );
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "addHomeTopBarButton", ex);
        }
    }

    public static void addDrawerItem(Object lazyListScope, Context context) {
        try {
            ClassLoader cl = lazyListScope.getClass().getClassLoader();
            Class<?> fn3Cls = Class.forName("kotlin.jvm.functions.Function3", false, cl);
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0", false, cl);
            Class<?> fn2Cls = Class.forName("kotlin.jvm.functions.Function2", false, cl);
            Class<?> composerCls = Class.forName("androidx.compose.runtime.Composer", false, cl);
            Class<?> modifierCls = Class.forName("androidx.compose.ui.Modifier", false, cl);
            Class<?> modifierCompanionCls = Class.forName("androidx.compose.ui.Modifier$Companion", false, cl);
            Class<?> wd5Cls = Class.forName("wd5", false, cl);
            Class<?> ldCls = Class.forName("ld", false, cl);
            Class<?> lambdaCls = Class.forName("androidx.compose.runtime.internal.ComposableLambdaImpl", false, cl);
            Class<?> scopeCls = Class.forName("androidx.compose.foundation.lazy.LazyListScope", false, cl);
            Object unitInstance = Class.forName("kotlin.Unit", false, cl).getField("a").get(null);

            Object companionModifier = modifierCompanionCls.getField("V").get(null);
            Method wd5Padding = wd5Cls.getMethod("j", modifierCls, float.class, float.class, int.class);
            Method ldMenuRow = ldCls.getMethod(
                "d",
                modifierCls,
                int.class,
                String.class,
                boolean.class,
                fn2Cls,
                fn0Cls,
                composerCls,
                int.class,
                int.class
            );
            Method composerShouldExecute = composerCls.getMethod("s", int.class, boolean.class);
            Method composerSkip = composerCls.getMethod("M");

            Object onClick = Proxy.newProxyInstance(cl, new Class<?>[]{fn0Cls}, (proxy, method, args) -> {
                if ("invoke".equals(method.getName())) {
                    MAIN.post(() -> open(context, Quick.focusedQuick));
                    return unitInstance;
                }
                return handleObjectMethod(proxy, method, args);
            });

            Object itemContent = Proxy.newProxyInstance(cl, new Class<?>[]{fn3Cls}, (proxy, method, args) -> {
                if ("invoke".equals(method.getName()) && args != null && args.length == 3) {
                    Object composer = args[1];
                    int changed = ((Integer) args[2]).intValue();
                    boolean exec = (Boolean) composerShouldExecute.invoke(composer, changed & 1, (changed & 17) != 16);
                    if (exec) {
                        Object mod = wd5Padding.invoke(null, companionModifier, 0f, 8.0f, 1);
                        ldMenuRow.invoke(null, mod, DRAWABLE_SETTING_ICON, "Morphe 설정", Boolean.FALSE, null, onClick, composer, 0, 56);
                    } else {
                        composerSkip.invoke(composer);
                    }
                    return unitInstance;
                }
                return handleObjectMethod(proxy, method, args);
            });

            Object composableLambda = lambdaCls
                .getConstructor(int.class, Object.class, boolean.class)
                .newInstance(0x5A3E912B, itemContent, Boolean.TRUE);
            scopeCls.getMethod("b", scopeCls, Object.class, fn3Cls, int.class)
                .invoke(null, lazyListScope, "AppDrawer_CHZZK_MorpheSettings", composableLambda, 2);
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "addDrawerItem", ex);
        }
    }

    private static Object handleObjectMethod(Object proxy, Method method, Object[] args) {
        String name = method.getName();
        if ("toString".equals(name)) return "MorpheSettingsProxy";
        if ("hashCode".equals(name)) return System.identityHashCode(proxy);
        if ("equals".equals(name)) return proxy == (args != null && args.length > 0 ? args[0] : null);
        return null;
    }

    private static Typeface loadDisplayFont(Context c) {
        try {
            return c.getResources().getFont(FONT_CHZZK_DISPLAY);
        } catch (Throwable ignored) {
            return Typeface.DEFAULT_BOLD;
        }
    }

    private static int statusBarHeightFallback(Context c) {
        int id = c.getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? c.getResources().getDimensionPixelSize(id) : dp(c, 28);
    }

    public static void open(Context context, Quick activeQuick) {
        if (context == null) return;
        final SharedPreferences prefs = context.getSharedPreferences("quick_emoji_v1", 0);
        final Dialog dialog = new Dialog(context, android.R.style.Theme_DeviceDefault_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(0, statusBarHeightFallback(context), 0, 0);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int top = insets.getSystemWindowInsetTop();
            int bottom = insets.getSystemWindowInsetBottom();
            v.setPadding(0, top > 0 ? top : statusBarHeightFallback(context), 0, bottom);
            return insets.consumeSystemWindowInsets();
        });

        // Top App Bar — matches CHZZK 실험실 header (centered CHZZK display font, clean back arrow)
        FrameLayout header = new FrameLayout(context);
        header.setBackgroundColor(COLOR_BG);

        ImageView backBtn = new ImageView(context);
        backBtn.setImageDrawable(Icons.of(Icons.Kind.CHEVRON_LEFT, COLOR_TEXT, dp(context, 22)));
        backBtn.setScaleType(ImageView.ScaleType.CENTER);
        backBtn.setContentDescription("뒤로");
        backBtn.setOnClickListener(v -> dialog.dismiss());
        FrameLayout.LayoutParams backLp = new FrameLayout.LayoutParams(dp(context, 48), dp(context, 48));
        backLp.gravity = Gravity.START | Gravity.CENTER_VERTICAL;
        backLp.leftMargin = dp(context, 4);
        header.addView(backBtn, backLp);

        TextView title = new TextView(context);
        title.setText("Morphe 설정");
        title.setTextSize(19);
        title.setTypeface(loadDisplayFont(context));
        title.setTextColor(COLOR_TEXT);
        FrameLayout.LayoutParams titleLp = new FrameLayout.LayoutParams(-2, -2);
        titleLp.gravity = Gravity.CENTER;
        header.addView(title, titleLp);

        root.addView(header, new LinearLayout.LayoutParams(-1, dp(context, 56)));

        ScrollView scroll = new ScrollView(context);
        LinearLayout body = new LinearLayout(context);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(0, 0, 0, dp(context, 36));
        scroll.addView(body, new ViewGroup.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        Runnable[] rebuildRef = new Runnable[1];
        rebuildRef[0] = () -> {
            body.removeAllViews();

            // Intro text — matches 실험실 intro
            TextView intro = new TextView(context);
            intro.setText("치지직 Morphe 트윅 기능을 설정할 수 있어요. 일부 항목은 앱 재시작 후 완전히 반영돼요.");
            intro.setTextSize(13);
            intro.setTextColor(0xFF9DA5B0);
            intro.setPadding(dp(context, 16), dp(context, 14), dp(context, 16), dp(context, 14));
            body.addView(intro);

            // Section 0: Core CHZZK Tweaks
            body.addView(sectionHeader(context, "치지직 트윅"));
            LinearLayout tweakBlock = surfaceBlock(context);
            tweakBlock.addView(switchRow(
                context,
                "광고 제거",
                "라이브 프리롤·미드롤·포스트롤 광고와 클립 피드 광고를 차단해요.",
                prefs.getBoolean("tweak_disable_ads", true),
                on -> prefs.edit().putBoolean("tweak_disable_ads", on).apply()
            ));
            tweakBlock.addView(hairline(context));
            tweakBlock.addView(switchRow(
                context,
                "치트키 혜택 해제",
                "구독 없이 치트키 혜택을 활성화해요.",
                prefs.getBoolean("tweak_unlock_cheat_key", true),
                on -> prefs.edit().putBoolean("tweak_unlock_cheat_key", on).apply()
            ));
            tweakBlock.addView(hairline(context));
            tweakBlock.addView(switchRow(
                context,
                "홈 배너 숨기기",
                "홈 추천 탭의 상단 배너와 피드 내 이벤트·이미지 배너를 숨겨요.",
                prefs.getBoolean("tweak_hide_home_banners", true),
                on -> prefs.edit().putBoolean("tweak_hide_home_banners", on).apply()
            ));
            tweakBlock.addView(hairline(context));
            tweakBlock.addView(switchRow(
                context,
                "P2P(그리드) 스트리밍 끄기",
                "P2P 그리드를 비활성화하고 CDN 재생을 강제해요.",
                prefs.getBoolean("tweak_disable_p2p", true),
                on -> prefs.edit().putBoolean("tweak_disable_p2p", on).apply()
            ));
            tweakBlock.addView(hairline(context));
            tweakBlock.addView(switchRow(
                context,
                "통나무 파워 자동 수령",
                "방송 시청 중 통나무 파워 보상이 열리면 자동으로 수령해요.",
                prefs.getBoolean("tweak_auto_tongpow", true),
                on -> prefs.edit().putBoolean("tweak_auto_tongpow", on).apply()
            ));
            tweakBlock.addView(hairline(context));
            tweakBlock.addView(switchRow(
                context,
                "내 치즈 웹 충전 연결",
                "내 치즈의 충전하기 버튼을 누르면 치지직 웹 충전 화면으로 이동해요.",
                prefs.getBoolean("tweak_cheese_web_charge", true),
                on -> prefs.edit().putBoolean("tweak_cheese_web_charge", on).apply()
            ));
            body.addView(tweakBlock);

            // Section: Bottom Navigation Tabs
            body.addView(sectionHeader(context, "하단 탭 표시"));
            LinearLayout tabBlock = surfaceBlock(context);
            String[][] tabs = {
                {"tab_home", "홈 탭", "하단바에 홈 탭을 표시해요."},
                {"tab_following", "팔로잉 탭", "하단바에 팔로잉 탭을 표시해요."},
                {"tab_clip", "클립 탭", "하단바에 클립 탭을 표시해요."},
                {"tab_explore", "탐색 탭", "하단바에 탐색 탭을 표시해요."},
            };
            for (int ti = 0; ti < tabs.length; ti++) {
                if (ti > 0) tabBlock.addView(hairline(context));
                final String tKey = tabs[ti][0];
                tabBlock.addView(switchRow(
                    context,
                    tabs[ti][1],
                    tabs[ti][2],
                    prefs.getBoolean(tKey, true),
                    on -> {
                        if (!on && ChzzkTweaks.visibleTabCount() <= 1) {
                            toast(context, "최소 1개의 탭은 켜져 있어야 합니다");
                            rebuildRef[0].run();
                            return;
                        }
                        prefs.edit().putBoolean(tKey, on).apply();
                    }
                ));
            }
            tabBlock.addView(hairline(context));
            tabBlock.addView(switchRow(
                context,
                "1개만 남으면 하단바 숨기기",
                "하단 탭을 3개 꺼서 1개만 남으면 하단바 전체를 숨겨요.",
                prefs.getBoolean("tweak_hide_bottom_bar_single", true),
                on -> prefs.edit().putBoolean("tweak_hide_bottom_bar_single", on).apply()
            ));
            body.addView(tabBlock);

            // Section 1: Quick Emoji Tweaks (full-width flat block matching 실험실)
            body.addView(sectionHeader(context, "이모티콘 고정바 (Quick Emoji)"));
            LinearLayout block1 = surfaceBlock(context);
            block1.addView(switchRow(
                context,
                "이모티콘 고정바 표시",
                "라이브 채팅 입력창 위에 즐겨찾기 바를 표시해요.",
                prefs.getBoolean("enabled", true),
                on -> {
                    prefs.edit().putBoolean("enabled", on).apply();
                    notifyQuick(activeQuick);
                }
            ));
            block1.addView(hairline(context));
            block1.addView(switchRow(
                context,
                "스페이스로 자동완성 확정",
                "키워드 입력 후 스페이스바를 누르면 이모티콘으로 변환돼요.",
                prefs.getBoolean("space", true),
                on -> {
                    prefs.edit().putBoolean("space", on).apply();
                    notifyQuick(activeQuick);
                }
            ));
            block1.addView(hairline(context));
            block1.addView(switchRow(
                context,
                "엔터로 자동완성 확정",
                "키워드 입력 후 전송/엔터를 누르면 이모티콘으로 변환돼요.",
                prefs.getBoolean("enter", true),
                on -> {
                    prefs.edit().putBoolean("enter", on).apply();
                    notifyQuick(activeQuick);
                }
            ));
            block1.addView(hairline(context));
            block1.addView(stepperRow(
                context,
                "채팅 영역 분리 여백",
                "마지막 채팅 줄과 고정바 사이 간격을 조정해요.",
                prefs.getInt("inset_offset", 6),
                0,
                16,
                val -> {
                    prefs.edit().putInt("inset_offset", val).apply();
                    notifyQuick(activeQuick);
                }
            ));
            body.addView(block1);

            // Section 2: Pinned Emojis with Drag-Handle Reordering
            LinkedHashMap<String, String> pins = readPins(prefs);
            Map<String, String> urls = readUrls(prefs);
            body.addView(sectionHeader(context, "고정된 이모티콘 (" + pins.size() + "개) · 핸들을 끌어 순서 변경"));
            LinearLayout pinContainer = surfaceBlock(context);
            pinContainer.setClipChildren(false);
            if (pins.isEmpty()) {
                TextView empty = new TextView(context);
                empty.setText("고정된 이모티콘이 없어요. 채팅창 고정바의 ＋ 버튼으로 추가해 보세요.");
                empty.setTextSize(13);
                empty.setTextColor(COLOR_SUBTEXT);
                empty.setPadding(dp(context, 16), dp(context, 18), dp(context, 16), dp(context, 18));
                pinContainer.addView(empty);
            } else {
                final List<Map.Entry<String, String>> entries = new ArrayList<>(pins.entrySet());
                for (int i = 0; i < entries.size(); i++) {
                    final String key = entries.get(i).getKey();
                    final String id = entries.get(i).getValue();
                    View rowView = pinRow(
                        context,
                        scroll,
                        pinContainer,
                        entries,
                        prefs,
                        activeQuick,
                        urls.get(id),
                        key,
                        id,
                        () -> editPinDialog(context, prefs, activeQuick, key, id, rebuildRef[0]),
                        rebuildRef[0]
                    );
                    pinContainer.addView(rowView, new LinearLayout.LayoutParams(-1, -2));
                }
            }
            body.addView(pinContainer);

            // Section 3: Backup & Restore
            body.addView(sectionHeader(context, "백업 및 복원"));
            LinearLayout block3 = surfaceBlock(context);
            block3.addView(actionRow(
                context,
                "설정 내보내기",
                "고정 이모티콘과 순서를 JSON으로 클립보드에 복사해요.",
                "클립보드 복사 >",
                COLOR_MINT,
                () -> exportToClipboard(context, prefs, activeQuick)
            ));
            block3.addView(hairline(context));
            block3.addView(actionRow(
                context,
                "설정 불러오기",
                "복사한 JSON을 붙여넣어 고정 이모티콘과 옵션을 복원해요.",
                "JSON 불러오기 >",
                COLOR_MINT,
                () -> importFromDialog(context, prefs, activeQuick, rebuildRef[0])
            ));
            block3.addView(hairline(context));
            block3.addView(actionRow(
                context,
                "기본값으로 초기화",
                "저장된 모든 고정 이모티콘과 설정을 초기 상태로 되돌려요.",
                "초기화 >",
                COLOR_DANGER,
                () -> new AlertDialog.Builder(context)
                    .setTitle("기본값으로 초기화")
                    .setMessage("저장된 모든 고정 이모티콘과 설정을 초기화할까요?")
                    .setNegativeButton("취소", null)
                    .setPositiveButton("초기화", (d, i) -> {
                        prefs.edit().clear().apply();
                        notifyQuick(activeQuick);
                        rebuildRef[0].run();
                        toast(context, "설정을 초기화했습니다");
                    })
                    .show()
            ));
            body.addView(block3);

            // Footer notice — matches 실험실 bottom notice
            TextView notice = new TextView(context);
            notice.setText("ⓘ Morphe 설정은 이 기기에만 저장되며, 내보내기 기능으로 언제든 백업할 수 있어요.");
            notice.setTextSize(12);
            notice.setTextColor(0xFF7C828B);
            notice.setLineSpacing(dp(context, 2), 1f);
            notice.setPadding(dp(context, 16), dp(context, 16), dp(context, 16), dp(context, 12));
            body.addView(notice);
        };
        rebuildRef[0].run();

        dialog.setContentView(root);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setStatusBarColor(COLOR_BG);
            w.setNavigationBarColor(COLOR_BG);
        }
        dialog.show();
    }

    private static void saveReorderedEntries(SharedPreferences prefs, Quick activeQuick, List<Map.Entry<String, String>> entries) {
        LinkedHashMap<String, String> reordered = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : entries) reordered.put(e.getKey(), e.getValue());
        savePinsAndUrls(prefs, reordered, readUrls(prefs));
        notifyQuick(activeQuick);
    }

    private static void notifyQuick(Quick q) {
        Quick target = q != null ? q : Quick.focusedQuick;
        if (target != null) {
            target.loadPrefs();
            target.refresh();
            Quick.syncInset(target, target.lastShown && target.prefs.getBoolean("enabled", true));
        }
    }

    private static LinkedHashMap<String, String> readPins(SharedPreferences prefs) {
        LinkedHashMap<String, String> map = new LinkedHashMap<>();
        try {
            JSONArray a = new JSONArray(prefs.getString("pins", Quick.DEFAULT_PINS));
            for (int i = 0; i < a.length(); i++) {
                JSONArray item = a.getJSONArray(i);
                map.put(item.getString(0), item.getString(1));
            }
        } catch (JSONException ignored) {
        }
        return map;
    }

    private static Map<String, String> readUrls(SharedPreferences prefs) {
        Map<String, String> map = new HashMap<>();
        try {
            JSONObject u = new JSONObject(prefs.getString("urls", "{}"));
            Iterator<String> it = u.keys();
            while (it.hasNext()) {
                String k = it.next();
                String v = u.optString(k, "");
                if (!v.isEmpty()) map.put(k, v);
            }
        } catch (JSONException ignored) {
        }
        return map;
    }

    private static void savePinsAndUrls(SharedPreferences prefs, LinkedHashMap<String, String> pins, Map<String, String> urls) {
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
    }

    private static String describePinValue(String value) {
        List<String> parts = Words.split(value);
        if (parts.isEmpty()) return "";
        if (parts.size() == 1) {
            String p = parts.get(0);
            return p.startsWith("u:") ? "유니코드 이모지" : "치지직 이모티콘 · " + p.substring(2);
        }
        if (Words.allSame(parts)) {
            String p = parts.get(0);
            return (p.startsWith("u:") ? "유니코드 이모지" : "치지직 이모티콘") + " ×" + parts.size() + " 반복";
        }
        return "이모티콘 " + parts.size() + "개 조합";
    }

    private static Drawable loadCachedDrawable(Context c, Quick activeQuick, String id, String url) {
        if (activeQuick != null) {
            Drawable.ConstantState st = activeQuick.icons.get(id);
            if (st != null) return st.newDrawable(c.getResources()).mutate();
        }
        if (id != null && id.startsWith("c:") && url != null && !url.isEmpty()) {
            File file = new File(
                new File(c.getApplicationContext().getCacheDir(), "quick_emoji_icons"),
                Integer.toHexString(id.hashCode()) + "_" + Math.abs(url.hashCode()) + ".img"
            );
            if (file.isFile() && file.length() > 0) {
                Bitmap bmp = BitmapFactory.decodeFile(file.getAbsolutePath());
                if (bmp != null) return new BitmapDrawable(c.getResources(), bmp);
            }
        }
        return null;
    }

    private static void editPinDialog(
        Context c,
        SharedPreferences prefs,
        Quick activeQuick,
        String oldKey,
        String id,
        Runnable onUpdated
    ) {
        LinkedHashMap<String, String> pins = readPins(prefs);
        Map<String, String> urls = readUrls(prefs);
        final List<String> items = new ArrayList<>(Words.split(id));
        if (items.isEmpty()) return;

        LinearLayout container = new LinearLayout(c);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(dp(c, 20), dp(c, 12), dp(c, 20), dp(c, 4));

        TextView countInfo = new TextView(c);
        countInfo.setTextSize(12);
        countInfo.setTextColor(COLOR_SUBTEXT);
        countInfo.setPadding(0, 0, 0, dp(c, 8));
        Runnable updateInfo = () -> countInfo.setText(describePinValue(Words.join(items)));
        updateInfo.run();
        container.addView(countInfo);

        LinearLayout actions = new LinearLayout(c);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, 0, 0, dp(c, 8));
        Button dupBtn = new Button(c, null, android.R.attr.buttonStyleSmall);
        dupBtn.setText("+ 반복");
        dupBtn.setOnClickListener(v -> {
            if (items.size() >= 10) {
                toast(c, "최대 10개까지 등록할 수 있습니다");
                return;
            }
            items.add(items.get(items.size() - 1));
            updateInfo.run();
        });
        actions.addView(dupBtn);
        Button popBtn = new Button(c, null, android.R.attr.buttonStyleSmall);
        popBtn.setText("← 지우기");
        popBtn.setOnClickListener(v -> {
            if (items.size() > 1) {
                items.remove(items.size() - 1);
                updateInfo.run();
            }
        });
        actions.addView(popBtn);
        container.addView(actions);

        EditText box = new EditText(c);
        box.setSingleLine();
        box.setText(oldKey);
        box.selectAll();
        container.addView(box, new LinearLayout.LayoutParams(-1, -2));

        AlertDialog dialog = new AlertDialog.Builder(c)
            .setTitle("이모티콘 편집")
            .setView(container)
            .setNegativeButton("취소", null)
            .setNeutralButton("삭제", (d, i) -> {
                pins.remove(oldKey);
                savePinsAndUrls(prefs, pins, urls);
                notifyQuick(activeQuick);
                onUpdated.run();
            })
            .setPositiveButton("저장", null)
            .show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nextKey = box.getText().toString().trim();
            if (!Words.valid(nextKey) || (!nextKey.equals(oldKey) && pins.containsKey(nextKey))) {
                box.setError("중복과 공백 없이 1~24자로 입력하세요");
                return;
            }
            String nextVal = Words.join(items);
            LinkedHashMap<String, String> rebuilt = new LinkedHashMap<>();
            for (Map.Entry<String, String> e : pins.entrySet()) {
                if (e.getKey().equals(oldKey)) rebuilt.put(nextKey, nextVal);
                else rebuilt.put(e.getKey(), e.getValue());
            }
            savePinsAndUrls(prefs, rebuilt, urls);
            notifyQuick(activeQuick);
            onUpdated.run();
            dialog.dismiss();
        });
    }

    static void exportToClipboard(Context c, SharedPreferences prefs, Quick activeQuick) {
        try {
            LinkedHashMap<String, String> pins = readPins(prefs);
            Map<String, String> urls = readUrls(prefs);
            JSONObject rootObj = new JSONObject();
            rootObj.put("version", 1);
            rootObj.put("enabled", prefs.getBoolean("enabled", true));
            rootObj.put("space", prefs.getBoolean("space", true));
            rootObj.put("enter", prefs.getBoolean("enter", true));
            rootObj.put("inset_offset", prefs.getInt("inset_offset", 6));
            String[] extraBoolKeys = {
                "tweak_disable_ads", "tweak_unlock_cheat_key", "tweak_hide_home_banners",
                "tweak_disable_p2p", "tweak_auto_tongpow", "tweak_cheese_web_charge",
                "tab_home", "tab_following", "tab_clip", "tab_explore", "tweak_hide_bottom_bar_single"
            };
            for (String k : extraBoolKeys) rootObj.put(k, prefs.getBoolean(k, true));
            JSONArray arr = new JSONArray();
            JSONObject urlObj = new JSONObject();
            for (Map.Entry<String, String> p : pins.entrySet()) {
                String val = p.getValue();
                JSONArray item = new JSONArray().put(p.getKey()).put(val);
                List<String> parts = Words.split(val);
                if (parts.size() == 1) {
                    String single = parts.get(0);
                    String u = urls.get(single);
                    if ((u == null || u.isEmpty()) && activeQuick != null) u = activeQuick.resolveUrl(single);
                    if (u != null && !u.isEmpty()) {
                        item.put(u);
                        urlObj.put(single, u);
                    }
                } else {
                    for (String part : parts) {
                        String u = urls.get(part);
                        if ((u == null || u.isEmpty()) && activeQuick != null) u = activeQuick.resolveUrl(part);
                        if (u != null && !u.isEmpty()) urlObj.put(part, u);
                    }
                }
                arr.put(item);
            }
            rootObj.put("pins", arr);
            if (urlObj.length() > 0) rootObj.put("urls", urlObj);
            ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("CHZZK Quick Emoji", rootObj.toString(2)));
                toast(c, "설정을 클립보드에 복사했습니다 (" + pins.size() + "개)");
            } else {
                toast(c, "클립보드에 접근할 수 없습니다");
            }
        } catch (Exception ex) {
            toast(c, "내보내기 실패: " + ex.getMessage());
        }
    }

    static void importFromDialog(Context c, SharedPreferences prefs, Quick activeQuick, Runnable onUpdated) {
        EditText box = new EditText(c);
        box.setHint("내보낸 JSON을 붙여넣으세요");
        box.setMinLines(4);
        box.setMaxLines(8);
        box.setTextSize(12);
        ClipboardManager cm = (ClipboardManager) c.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip()) {
            ClipData clip = cm.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence txt = clip.getItemAt(0).coerceToText(c);
                if (txt != null) {
                    String s = txt.toString().trim();
                    if (s.startsWith("{") || s.startsWith("[")) box.setText(s);
                }
            }
        }
        AlertDialog dialog = new AlertDialog.Builder(c)
            .setTitle("설정 불러오기")
            .setView(box)
            .setNegativeButton("취소", null)
            .setPositiveButton("적용", null)
            .show();
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener(v -> {
            String raw = box.getText().toString().trim();
            try {
                LinkedHashMap<String, String> nextPins = new LinkedHashMap<>();
                Map<String, String> nextUrls = readUrls(prefs);
                SharedPreferences.Editor ed = prefs.edit();
                JSONArray arr;
                if (raw.startsWith("{")) {
                    JSONObject obj = new JSONObject(raw);
                    arr = obj.getJSONArray("pins");
                    if (obj.has("enabled")) ed.putBoolean("enabled", obj.getBoolean("enabled"));
                    if (obj.has("space")) ed.putBoolean("space", obj.getBoolean("space"));
                    if (obj.has("enter")) ed.putBoolean("enter", obj.getBoolean("enter"));
                    if (obj.has("inset_offset")) {
                        int off = Math.max(0, Math.min(16, obj.getInt("inset_offset")));
                        ed.putInt("inset_offset", off);
                    }
                    String[] extraBoolKeys = {
                        "tweak_disable_ads", "tweak_unlock_cheat_key", "tweak_hide_home_banners",
                        "tweak_disable_p2p", "tweak_auto_tongpow", "tweak_cheese_web_charge",
                        "tab_home", "tab_following", "tab_clip", "tab_explore", "tweak_hide_bottom_bar_single"
                    };
                    for (String k : extraBoolKeys) {
                        if (obj.has(k)) ed.putBoolean(k, obj.getBoolean(k));
                    }
                    JSONObject uObj = obj.optJSONObject("urls");
                    if (uObj != null) {
                        Iterator<String> uIt = uObj.keys();
                        while (uIt.hasNext()) {
                            String uk = uIt.next();
                            String uv = uObj.optString(uk, "").trim();
                            if (!uv.isEmpty()) nextUrls.put(uk, uv);
                        }
                    }
                } else {
                    arr = new JSONArray(raw);
                }
                for (int i = 0; i < arr.length(); i++) {
                    JSONArray item = arr.getJSONArray(i);
                    String key = item.getString(0).trim();
                    String id = item.getString(1).trim();
                    if (!Words.valid(key) || !Words.validValue(id)) continue;
                    nextPins.put(key, id);
                    if (item.length() >= 3) {
                        String u = item.optString(2, "").trim();
                        if (!u.isEmpty()) nextUrls.put(id, u);
                    }
                }
                if (nextPins.isEmpty()) {
                    box.setError("유효한 이모티콘 항목이 없습니다");
                    return;
                }
                ed.apply();
                savePinsAndUrls(prefs, nextPins, nextUrls);
                notifyQuick(activeQuick);
                if (onUpdated != null) onUpdated.run();
                toast(c, nextPins.size() + "개 이모티콘을 불러왔습니다");
                dialog.dismiss();
            } catch (Exception ex) {
                box.setError("올바른 JSON 형식이 아닙니다");
            }
        });
    }

    private static TextView sectionHeader(Context c, String text) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextSize(13);
        tv.setTextColor(0xFF9DA5B0);
        tv.setPadding(dp(c, 16), dp(c, 20), dp(c, 16), dp(c, 10));
        return tv;
    }

    private static LinearLayout surfaceBlock(Context c) {
        LinearLayout ll = new LinearLayout(c);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setBackgroundColor(COLOR_SURFACE);
        return ll;
    }

    private static View hairline(Context c) {
        View v = new View(c);
        v.setBackgroundColor(COLOR_DIVIDER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Math.max(1, dp(c, 1)));
        lp.setMargins(dp(c, 16), 0, dp(c, 16), 0);
        v.setLayoutParams(lp);
        return v;
    }

    private static LinearLayout switchRow(Context c, String title, String desc, boolean checked, java.util.function.Consumer<Boolean> onToggle) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c, 16), dp(c, 18), dp(c, 16), dp(c, 18));

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(c);
        t.setText(title);
        t.setTextSize(16);
        t.setTextColor(COLOR_TEXT);
        texts.addView(t);
        TextView d = new TextView(c);
        d.setText(desc);
        d.setTextSize(13);
        d.setTextColor(COLOR_SUBTEXT);
        d.setPadding(0, dp(c, 4), dp(c, 12), 0);
        texts.addView(d);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        Switch sw = new Switch(c);
        sw.setChecked(checked);
        sw.setThumbTintList(ColorStateList.valueOf(0xFFFFFFFF));
        sw.setTrackTintList(new ColorStateList(
            new int[][]{new int[]{android.R.attr.state_checked}, new int[]{}},
            new int[]{COLOR_MINT, 0xFF484C52}
        ));
        sw.setOnCheckedChangeListener((btn, isChecked) -> onToggle.accept(isChecked));
        row.setOnClickListener(v -> sw.toggle());
        row.addView(sw, new LinearLayout.LayoutParams(-2, -2));
        return row;
    }

    private static LinearLayout stepperRow(
        Context c,
        String title,
        String desc,
        int initial,
        int min,
        int max,
        java.util.function.IntConsumer onChange
    ) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c, 16), dp(c, 18), dp(c, 16), dp(c, 18));

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(c);
        t.setText(title);
        t.setTextSize(16);
        t.setTextColor(COLOR_TEXT);
        texts.addView(t);
        TextView d = new TextView(c);
        d.setText(desc);
        d.setTextSize(13);
        d.setTextColor(COLOR_SUBTEXT);
        d.setPadding(0, dp(c, 4), dp(c, 12), 0);
        texts.addView(d);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));

        final int[] val = {Math.max(min, Math.min(max, initial))};
        LinearLayout ctrl = new LinearLayout(c);
        ctrl.setOrientation(LinearLayout.HORIZONTAL);
        ctrl.setGravity(Gravity.CENTER_VERTICAL);

        TextView valueView = new TextView(c);
        valueView.setText("+" + val[0] + "dp");
        valueView.setTextSize(13);
        valueView.setTypeface(null, Typeface.BOLD);
        valueView.setTextColor(COLOR_MINT);
        valueView.setGravity(Gravity.CENTER);
        valueView.setMinWidth(dp(c, 46));

        TextView minus = miniButton(c, "−", () -> {
            if (val[0] > min) {
                val[0] = Math.max(min, val[0] - 2);
                valueView.setText("+" + val[0] + "dp");
                onChange.accept(val[0]);
            }
        });
        TextView plus = miniButton(c, "+", () -> {
            if (val[0] < max) {
                val[0] = Math.min(max, val[0] + 2);
                valueView.setText("+" + val[0] + "dp");
                onChange.accept(val[0]);
            }
        });

        ctrl.addView(minus, new LinearLayout.LayoutParams(dp(c, 30), dp(c, 30)));
        ctrl.addView(valueView);
        ctrl.addView(plus, new LinearLayout.LayoutParams(dp(c, 30), dp(c, 30)));
        row.addView(ctrl, new LinearLayout.LayoutParams(-2, -2));
        return row;
    }

    private static TextView miniButton(Context c, String label, Runnable action) {
        TextView tv = new TextView(c);
        tv.setText(label);
        tv.setTextSize(16);
        tv.setTextColor(COLOR_TEXT);
        tv.setGravity(Gravity.CENTER);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0x18FFFFFF);
        bg.setCornerRadius(dp(c, 8));
        tv.setBackground(bg);
        tv.setOnClickListener(v -> action.run());
        return tv;
    }

    private static LinearLayout pinRow(
        Context c,
        ScrollView scroll,
        LinearLayout container,
        List<Map.Entry<String, String>> entries,
        SharedPreferences prefs,
        Quick activeQuick,
        String url,
        String key,
        String id,
        Runnable onEdit,
        Runnable onReordered
    ) {
        LinearLayout wrapper = new LinearLayout(c);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setBackgroundColor(COLOR_SURFACE);

        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(c, 16), dp(c, 12), dp(c, 8), dp(c, 12));

        LinearLayout info = new LinearLayout(c);
        info.setOrientation(LinearLayout.HORIZONTAL);
        info.setGravity(Gravity.CENTER_VERTICAL);
        info.setOnClickListener(v -> onEdit.run());

        List<String> parts = Words.split(id);
        String firstId = parts.isEmpty() ? id : parts.get(0);
        String firstUrl = parts.size() == 1 ? url : readUrls(c.getSharedPreferences("quick_emoji_v1", 0)).get(firstId);
        Drawable iconDrawable = loadCachedDrawable(c, activeQuick, firstId, firstUrl);
        if (iconDrawable != null) {
            ImageView iv = new ImageView(c);
            iv.setImageDrawable(iconDrawable);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            info.addView(iv, new LinearLayout.LayoutParams(dp(c, 30), dp(c, 30)));
        } else {
            TextView badge = new TextView(c);
            badge.setText(firstId.startsWith("u:") ? firstId.substring(2) : "★");
            badge.setTextSize(firstId.startsWith("u:") ? 20 : 15);
            badge.setTextColor(COLOR_MINT);
            badge.setGravity(Gravity.CENTER);
            info.addView(badge, new LinearLayout.LayoutParams(dp(c, 30), dp(c, 30)));
        }

        LinearLayout texts = new LinearLayout(c);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(c, 12), 0, dp(c, 8), 0);
        TextView t = new TextView(c);
        t.setText(key);
        t.setTextSize(15);
        t.setTextColor(COLOR_TEXT);
        texts.addView(t);
        TextView d = new TextView(c);
        d.setText(describePinValue(id));
        d.setTextSize(12);
        d.setTextColor(COLOR_SUBTEXT);
        texts.addView(d);
        info.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(info, new LinearLayout.LayoutParams(0, -2, 1f));

        // Drag handle (Lucide grip-vertical) — translation-only during MOVE so view is never detached mid-drag
        ImageView handle = new ImageView(c);
        handle.setImageDrawable(Icons.of(Icons.Kind.GRIP_VERTICAL, COLOR_HANDLE, dp(c, 20)));
        handle.setScaleType(ImageView.ScaleType.CENTER);
        handle.setContentDescription("순서 변경 핸들");
        final float[] startRawY = {0f};
        final int[] startIdx = {-1};
        final int[] targetIdx = {-1};
        final int[] rowH = {0};
        handle.setOnTouchListener((v, ev) -> {
            switch (ev.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    scroll.requestDisallowInterceptTouchEvent(true);
                    startRawY[0] = ev.getRawY();
                    startIdx[0] = container.indexOfChild(wrapper);
                    targetIdx[0] = startIdx[0];
                    rowH[0] = Math.max(dp(c, 48), wrapper.getHeight());
                    wrapper.setBackgroundColor(COLOR_DRAG);
                    wrapper.setElevation(dp(c, 8));
                    wrapper.setZ(dp(c, 8));
                    wrapper.animate().scaleX(1.015f).scaleY(1.015f).setDuration(100).start();
                    return true;
                case MotionEvent.ACTION_MOVE: {
                    if (startIdx[0] < 0) return true;
                    int count = container.getChildCount();
                    float dy = ev.getRawY() - startRawY[0];
                    float minDy = -startIdx[0] * rowH[0];
                    float maxDy = (count - 1 - startIdx[0]) * rowH[0];
                    float clampedDy = Math.max(minDy, Math.min(maxDy, dy));
                    wrapper.setTranslationY(clampedDy);

                    int nextTarget = Math.max(0, Math.min(count - 1, startIdx[0] + Math.round(clampedDy / rowH[0])));
                    if (nextTarget != targetIdx[0]) {
                        targetIdx[0] = nextTarget;
                        for (int i = 0; i < count; i++) {
                            View child = container.getChildAt(i);
                            if (child == wrapper) continue;
                            float shift = 0f;
                            if (startIdx[0] < nextTarget && i > startIdx[0] && i <= nextTarget) {
                                shift = -rowH[0];
                            } else if (startIdx[0] > nextTarget && i >= nextTarget && i < startIdx[0]) {
                                shift = rowH[0];
                            }
                            child.animate().translationY(shift).setDuration(120).start();
                        }
                    }
                    return true;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL: {
                    scroll.requestDisallowInterceptTouchEvent(false);
                    int from = startIdx[0];
                    int to = targetIdx[0];
                    startIdx[0] = -1;
                    targetIdx[0] = -1;
                    for (int i = 0; i < container.getChildCount(); i++) {
                        View child = container.getChildAt(i);
                        child.animate().cancel();
                        child.setTranslationY(0f);
                    }
                    wrapper.setScaleX(1f);
                    wrapper.setScaleY(1f);
                    wrapper.setElevation(0f);
                    wrapper.setZ(0f);
                    wrapper.setBackgroundColor(COLOR_SURFACE);
                    if (from >= 0 && to >= 0 && from != to && from < entries.size() && to < entries.size()) {
                        Map.Entry<String, String> item = entries.remove(from);
                        entries.add(to, item);
                        saveReorderedEntries(prefs, activeQuick, entries);
                        if (onReordered != null) onReordered.run();
                    }
                    return true;
                }
            }
            return false;
        });
        row.addView(handle, new LinearLayout.LayoutParams(dp(c, 44), dp(c, 44)));

        wrapper.addView(row, new LinearLayout.LayoutParams(-1, -2));
        wrapper.addView(hairline(c));
        return wrapper;
    }

    private static LinearLayout actionRow(
        Context c,
        String title,
        String desc,
        String linkText,
        int linkColor,
        Runnable action
    ) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(c, 16), dp(c, 16), dp(c, 16), dp(c, 16));
        row.setOnClickListener(v -> action.run());

        TextView t = new TextView(c);
        t.setText(title);
        t.setTextSize(16);
        t.setTextColor(COLOR_TEXT);
        row.addView(t);

        TextView d = new TextView(c);
        d.setText(desc);
        d.setTextSize(13);
        d.setTextColor(COLOR_SUBTEXT);
        d.setPadding(0, dp(c, 4), 0, 0);
        row.addView(d);

        TextView link = new TextView(c);
        link.setText(linkText);
        link.setTextSize(13);
        link.setTypeface(null, Typeface.BOLD);
        link.setTextColor(linkColor);
        link.setPadding(0, dp(c, 10), 0, 0);
        row.addView(link);

        return row;
    }

    private static int dp(Context c, int n) {
        return Math.round(c.getResources().getDisplayMetrics().density * n);
    }

    private static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }
}
