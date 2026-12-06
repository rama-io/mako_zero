package com.rama.mako_zero.managers;

import android.content.Context;
import android.graphics.Typeface;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import java.text.Normalizer;

public class FontManager {
    private static Typeface jersey25;
    private static final String ALLOWED_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789 " + "!\"#$%&'()*+,-./:;<=>?@[\\]^_`{|}~¡¿«»€·";

    // AE ae OE oe O o D d Th th ss SS L l D d N n H h I i
    private static final String SPECIAL_CHARS = "\u00C6\u00E6\u0152\u0153\u00D8\u00F8\u00D0\u00F0\u00DE\u00FE\u00DF\u1E9E\u0141\u0142\u0110\u0111\u014A\u014B\u0126\u0127\u0130\u0131";
    private static final String[] SPECIAL_REPLACEMENTS = {"AE", "ae", "OE", "oe", "O", "o", "D", "d", "Th", "th", "ss", "SS", "L", "l", "D", "d", "N", "n", "H", "h", "I", "i"};

    public static Typeface getJersey25(Context context) {
        if (jersey25 == null) {
            try {
                jersey25 = Typeface.createFromAsset(context.getApplicationContext().getAssets(), "fonts/jersey25_regular.otf");
            } catch (Exception e) {
                jersey25 = Typeface.DEFAULT;
            }
        }
        return jersey25;
    }

    public static void apply(View view, Typeface typeface) {
        if (view instanceof TextView) {
            ((TextView) view).setTypeface(typeface);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                apply(group.getChildAt(i), typeface);
            }
        }
    }

    public static String sanitizeForFont(String text) {
        if (text == null) return null;
        return sanitize(text);
    }

    static String sanitize(String text) {
        StringBuilder mapped = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            int special = SPECIAL_CHARS.indexOf(c);
            if (special >= 0) {
                mapped.append(SPECIAL_REPLACEMENTS[special]);
            } else {
                mapped.append(c);
            }
        }
        String withoutMarks = mapped.toString();
        withoutMarks = Normalizer.normalize(withoutMarks, Normalizer.Form.NFD).replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        StringBuilder result = new StringBuilder(withoutMarks.length());
        for (int i = 0; i < withoutMarks.length(); i++) {
            char c = withoutMarks.charAt(i);
            result.append(ALLOWED_CHARS.indexOf(c) >= 0 ? c : '?');
        }
        return result.toString();
    }
}
