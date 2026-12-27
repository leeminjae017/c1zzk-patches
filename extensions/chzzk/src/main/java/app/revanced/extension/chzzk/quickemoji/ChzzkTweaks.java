package app.revanced.extension.chzzk.quickemoji;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/**
 * Runtime feature flags and helpers for CHZZK Morphe tweaks.
 */
public final class ChzzkTweaks {
    static final String PREFS_NAME = "quick_emoji_v1";
    private static final String WEB_CHEESE_CHARGE_URL = "https://m.game.naver.com/profile#cash";
    private static volatile SharedPreferences cachedPrefs;

    static SharedPreferences prefs() {
        SharedPreferences p = cachedPrefs;
        if (p != null) return p;
        try {
            Application app = (Application) Class.forName("android.app.ActivityThread")
                .getMethod("currentApplication")
                .invoke(null);
            if (app != null) {
                p = app.getSharedPreferences(PREFS_NAME, 0);
                cachedPrefs = p;
                return p;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    static SharedPreferences prefs(Context c) {
        if (c != null) {
            SharedPreferences p = c.getApplicationContext().getSharedPreferences(PREFS_NAME, 0);
            cachedPrefs = p;
            return p;
        }
        return prefs();
    }

    private static boolean flag(String key, boolean def) {
        SharedPreferences p = prefs();
        return p == null ? def : p.getBoolean(key, def);
    }

    public static boolean disableAds() {
        return flag("tweak_disable_ads", true);
    }

    public static boolean unlockCheatKey() {
        return flag("tweak_unlock_cheat_key", true);
    }

    public static boolean hideHomeBanners() {
        return flag("tweak_hide_home_banners", true);
    }

    public static boolean disableP2p() {
        return flag("tweak_disable_p2p", true);
    }

    public static boolean autoClaimTongPow() {
        return flag("tweak_auto_tongpow", true);
    }

    public static boolean cheeseWebCharge() {
        return flag("tweak_cheese_web_charge", true);
    }

    public static boolean allowHomeBanner(boolean isBanner) {
        return !hideHomeBanners() && isBanner;
    }

    public static boolean applyUnlockCheatKey(boolean original) {
        return unlockCheatKey() || original;
    }

    public static boolean applyHideHomeBannerBool(boolean original) {
        return !hideHomeBanners() && original;
    }

    public static Object applyHideHomeBannerObj(Object original) {
        return hideHomeBanners() ? null : original;
    }

    public static boolean applyDisableP2p(boolean original) {
        return !disableP2p() && original;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    public static boolean addCardIfAllowed(ArrayList list, Object card) {
        if (disableAds()) return false;
        return list.add(card);
    }

    public static boolean isTabVisible(String name) {
        if (name == null) return true;
        return flag("tab_" + name.toLowerCase(java.util.Locale.ROOT), true);
    }

    public static int visibleTabCount() {
        int count = 0;
        if (isTabVisible("home")) count++;
        if (isTabVisible("following")) count++;
        if (isTabVisible("clip")) count++;
        if (isTabVisible("explore")) count++;
        return count;
    }

    public static boolean shouldHideBottomBar() {
        return flag("tweak_hide_bottom_bar_single", true) && visibleTabCount() <= 1;
    }

    public static List<?> filterBottomTabs(List<?> original) {
        if (original == null || original.isEmpty()) return original;
        List<Object> filtered = new ArrayList<>(original.size());
        for (Object item : original) {
            try {
                Object tabEnum = item.getClass().getMethod("f").invoke(item);
                String name = tabEnum instanceof Enum ? ((Enum<?>) tabEnum).name() : null;
                if (isTabVisible(name)) filtered.add(item);
            } catch (Throwable ignored) {
                filtered.add(item);
            }
        }
        if (filtered.isEmpty()) filtered.add(original.get(0));
        return filtered;
    }

    public static String resolveStartRoute(String original) {
        if (isTabVisible("home")) return original;
        try {
            ClassLoader cl = ChzzkTweaks.class.getClassLoader();
            String destClass = isTabVisible("following") ? "dc6"
                : isTabVisible("clip") ? "zb6"
                : isTabVisible("explore") ? "bc6"
                : null;
            if (destClass == null) return original;
            Object destObj = Class.forName(destClass, false, cl).getField("b").get(null);
            Class<?> l76Cls = Class.forName("l76", false, cl);
            String route = (String) Class.forName("n76", false, cl).getMethod("b", l76Cls).invoke(null, destObj);
            if (route != null && !route.isEmpty()) return route;
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "resolveStartRoute", ex);
        }
        return original;
    }

    public static Object redirectHiddenTab(Object dest) {
        if (dest == null) return null;
        String cls = dest.getClass().getName();
        boolean hidden =
            ("ec6".equals(cls) && !isTabVisible("home")) ||
            ("cc6".equals(cls) && !isTabVisible("following")) ||
            ("yb6".equals(cls) && !isTabVisible("clip")) ||
            ("ac6".equals(cls) && !isTabVisible("explore"));
        if (!hidden) return dest;
        try {
            ClassLoader cl = dest.getClass().getClassLoader();
            if (isTabVisible("home")) {
                return Class.forName("ec6", false, cl)
                    .getConstructor(Class.forName("i0a", false, cl), String.class)
                    .newInstance(null, null);
            }
            if (isTabVisible("following")) {
                return Class.forName("cc6", false, cl)
                    .getConstructor(Class.forName("ep3", false, cl))
                    .newInstance((Object) null);
            }
            if (isTabVisible("clip")) {
                return Class.forName("yb6", false, cl)
                    .getConstructor(Class.forName("y71", false, cl), Class.forName("q41", false, cl))
                    .newInstance(null, null);
            }
            if (isTabVisible("explore")) {
                return Class.forName("ac6", false, cl)
                    .getConstructor(
                        Class.forName("vj9", false, cl),
                        String.class,
                        Class.forName("ml9", false, cl),
                        Class.forName("z89", false, cl)
                    )
                    .newInstance(null, null, null, null);
            }
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "redirectHiddenTab", ex);
        }
        return dest;
    }

    public static Object wrapCheeseCharge(Object originalFn0, Object composer) {
        if (originalFn0 == null) return null;
        try {
            ClassLoader cl = originalFn0.getClass().getClassLoader();
            Class<?> fn0Cls = Class.forName("kotlin.jvm.functions.Function0", false, cl);
            Object unitInstance = Class.forName("kotlin.Unit", false, cl).getField("a").get(null);
            Context ctx = null;
            if (composer != null) {
                try {
                    Class<?> localsCls = Class.forName("androidx.compose.ui.platform.AndroidCompositionLocals_androidKt", false, cl);
                    Object localCtx = localsCls.getField("b").get(null);
                    Class<?> compLocalCls = Class.forName("androidx.compose.runtime.CompositionLocal", false, cl);
                    ctx = (Context) composer.getClass().getMethod("n", compLocalCls).invoke(composer, localCtx);
                } catch (Throwable ignored) {
                }
            }
            final Context finalCtx = ctx;
            return Proxy.newProxyInstance(cl, new Class<?>[]{fn0Cls}, (proxy, method, args) -> {
                if ("invoke".equals(method.getName())) {
                    if (cheeseWebCharge()) {
                        openWebCheeseCharge(finalCtx);
                        return unitInstance;
                    }
                    return fn0Cls.getMethod("invoke").invoke(originalFn0);
                }
                String name = method.getName();
                if ("toString".equals(name)) return "CheeseWebChargeProxy";
                if ("hashCode".equals(name)) return System.identityHashCode(proxy);
                if ("equals".equals(name)) return proxy == (args != null && args.length > 0 ? args[0] : null);
                return null;
            });
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "wrapCheeseCharge", ex);
            return originalFn0;
        }
    }

    private static void openWebCheeseCharge(Context ctx) {
        try {
            Context c = ctx;
            if (c == null) {
                c = (Application) Class.forName("android.app.ActivityThread")
                    .getMethod("currentApplication")
                    .invoke(null);
            }
            if (c == null) return;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(WEB_CHEESE_CHARGE_URL));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            c.startActivity(intent);
        } catch (Throwable ex) {
            android.util.Log.w("QuickEmoji", "openWebCheeseCharge", ex);
        }
    }
}
