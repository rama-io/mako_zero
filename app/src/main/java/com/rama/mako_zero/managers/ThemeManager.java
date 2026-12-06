package com.rama.mako_zero.managers;

import static com.rama.mako_zero.objects.Themes.getColor;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.TextView;

import com.rama.mako_zero.R;
import com.rama.mako_zero.helpers.SystemBars;
import com.rama.mako_zero.objects.PrefTheme;
import com.rama.mako_zero.objects.Themes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class ThemeManager {
    private static final Random RANDOM = new Random();

    private ThemeManager() {
    }

    public static Themes.Palette currentPalette(Context context) {
        PrefsManager prefs = PrefsManager.getInstance(context);
        String accent = prefs.getAccent();
        if (PrefTheme.ACCENT_RANDOM.equals(accent)) {
            accent = prefs.getRolledAccent();
        }
        return Themes.palette(prefs.getFlavor(), accent);
    }

    public static void rollIfRandom(Context context) {
        PrefsManager prefs = PrefsManager.getInstance(context);
        if (Themes.hasAccents(prefs.getFlavor()) && PrefTheme.ACCENT_RANDOM.equals(prefs.getAccent())) {
            roll(context);
        }
    }

    public static void roll(Context context) {
        PrefsManager prefs = PrefsManager.getInstance(context);
        List<String> pool = Themes.accentIds();
        String previous = prefs.getRolledAccent();
        String next;
        do {
            next = pool.get(RANDOM.nextInt(pool.size()));
        } while (next.equals(previous) && pool.size() > 1);
        prefs.setRolledAccent(next);
    }

    public static void applyTheme(Context context, View root) {
        Themes.Palette palette = currentPalette(context);
        if (context instanceof Activity activity) {
            SystemBars.apply(activity, palette);
        }
        Map<Integer, Integer> colorMap = buildColorMap(context, palette);
        applyRecursively(root, palette, colorMap);
    }

    private static void applyRecursively(View view, Themes.Palette palette, Map<Integer, Integer> map) {
        applyToView(view, palette, map);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                applyRecursively(group.getChildAt(i), palette, map);
            }
        }
    }

    private static void applyToView(View view, Themes.Palette palette, Map<Integer, Integer> map) {
        Object tag = view.getTag();
        int themeColor = palette.text;
        if (tag instanceof String) {
            themeColor = getColor(palette, (String) tag);
        }
        if (view instanceof AbsListView) {
            ((AbsListView) view).setSelector(buildSelector(palette));
        }
        if (view instanceof TextView textView) {
            if (tag instanceof String) {
                textView.setTextColor(themeColor);
            } else {
                Integer mapped = map.get(textView.getCurrentTextColor());
                if (mapped != null) {
                    textView.setTextColor(mapped);
                }
            }
        }
        if (view instanceof ImageView) {
            ((ImageView) view).setColorFilter(themeColor, PorterDuff.Mode.SRC_IN);
        }
        Drawable background = view.getBackground();
        if (background instanceof ColorDrawable) {
            int color = ((ColorDrawable) background).getColor();
            Integer mapped = map.get(color);

            if (mapped != null) {
                view.setBackgroundColor(mapped);
            }
        } else if (background != null) {
            background.mutate().setColorFilter(themeColor, PorterDuff.Mode.SRC_IN);
        }
    }

    private static Drawable buildSelector(Themes.Palette palette) {
        int highlight = withAlpha(palette.accent, 110);
        StateListDrawable selector = new StateListDrawable();
        selector.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(highlight));
        selector.addState(new int[]{android.R.attr.state_focused}, new ColorDrawable(highlight));
        selector.addState(new int[]{}, new ColorDrawable(Color.TRANSPARENT));
        return selector;
    }

    private static int withAlpha(int color, int alpha) {
        return (color & 0x00FFFFFF) | (alpha << 24);
    }

    @SuppressWarnings("deprecation")
    private static Map<Integer, Integer> buildColorMap(Context context, Themes.Palette target) {
        Map<Integer, Integer> map = new HashMap<>();
        int[] to = Themes.colors(target);
        List<Themes.Palette> all = Themes.all();
        for (int i = 0; i < all.size(); i++) {
            int[] from = Themes.colors(all.get(i));
            for (int j = 0; j < to.length; j++) map.put(from[j], to[j]);
        }
        int[] defaults = {R.color.text, R.color.base, R.color.surface_0, R.color.surface_1, R.color.disabled,
                R.color.border, R.color.accent, R.color.success, R.color.warning, R.color.error};
        for (int i = 0; i < to.length; i++)
            map.put(context.getResources().getColor(defaults[i]), to[i]);
        return map;
    }
}
