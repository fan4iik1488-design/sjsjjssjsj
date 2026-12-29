package com.multirium.mobile.gui.hud;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.view.*;
import android.widget.*;
import java.util.*;

/** Перемещение кнопок худа; позиции сохраняются в настройках приложения. */
public final class HudEditor {
    private static View root;

    static void attach(View hud) {
        root = hud;
        hud.addOnLayoutChangeListener((v, a, b, c, d, e, f, g, h) -> restore());
    }

    private static List<View> buttons(View v, List<View> out) {
        if (v.getId() != View.NO_ID && v.hasOnClickListeners() && v != root) out.add(v);
        else if (v instanceof ViewGroup)
            for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) buttons(((ViewGroup) v).getChildAt(i), out);
        return out;
    }

    private static SharedPreferences prefs() { return root.getContext().getSharedPreferences("hud_layout", 0); }
    private static String key(View v) { return v.getResources().getResourceEntryName(v.getId()); }

    private static void restore() {
        for (View v : buttons(root, new ArrayList<>())) {
            float[] d = figmaOffset(v);
            v.setTranslationX(prefs().getFloat(key(v) + "x", d[0]));
            v.setTranslationY(prefs().getFloat(key(v) + "y", d[1]));
        }
    }

    /** Смещение кнопки до места из макета (координаты макета 400x250). */
    private static float[] figmaOffset(View v) {
        float x, y;
        switch (key(v)) {
            case "shop_btn": x = 309; y = 14; break;
            case "phone_button": x = 335; y = 14; break;
            case "tablet_btn": x = 360; y = 14; break;
            case "menu_btn": x = 385; y = 14; break;
            case "quest_btn": x = 82; y = 34; break;
            case "inventory_btn": x = 82; y = 57; break;
            default: return new float[]{0, 0};
        }
        int[] r = new int[2], p = new int[2];
        root.getLocationOnScreen(r);
        v.getLocationOnScreen(p);
        return new float[]{
            root.getWidth() * x / 400f - (p[0] - v.getTranslationX() - r[0] + v.getWidth() / 2f),
            root.getHeight() * y / 250f - (p[1] - v.getTranslationY() - r[1] + v.getHeight() / 2f)};
    }

    public static void start(Activity a) {
        if (root == null) return;
        ViewGroup content = a.findViewById(android.R.id.content);
        FrameLayout layer = new FrameLayout(a);
        layer.setBackgroundColor(0x55000000);
        final View[] held = {null};
        final float[] last = new float[2];
        layer.setOnTouchListener((l, e) -> {
            if (e.getActionMasked() == MotionEvent.ACTION_DOWN) {
                held[0] = null;
                for (View v : buttons(root, new ArrayList<>())) {
                    Rect r = new Rect();
                    if (v.isShown() && v.getGlobalVisibleRect(r)) {
                        int[] p = new int[2];
                        v.getLocationOnScreen(p);
                        if (new Rect(p[0], p[1], p[0] + v.getWidth(), p[1] + v.getHeight())
                                .contains((int) e.getRawX(), (int) e.getRawY())) held[0] = v;
                    }
                }
            } else if (held[0] != null && e.getActionMasked() == MotionEvent.ACTION_MOVE) {
                held[0].setTranslationX(held[0].getTranslationX() + e.getRawX() - last[0]);
                held[0].setTranslationY(held[0].getTranslationY() + e.getRawY() - last[1]);
            } else if (held[0] != null && e.getActionMasked() == MotionEvent.ACTION_UP) {
                prefs().edit().putFloat(key(held[0]) + "x", held[0].getTranslationX())
                        .putFloat(key(held[0]) + "y", held[0].getTranslationY()).apply();
            }
            last[0] = e.getRawX();
            last[1] = e.getRawY();
            return true;
        });
        LinearLayout bar = new LinearLayout(a);
        Button done = new Button(a), reset = new Button(a);
        done.setText("Готово");
        reset.setText("Сбросить");
        done.setOnClickListener(v -> content.removeView(layer));
        reset.setOnClickListener(v -> { prefs().edit().clear().apply(); restore(); });
        bar.addView(done);
        bar.addView(reset);
        layer.addView(bar, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        content.addView(layer, new ViewGroup.LayoutParams(-1, -1));
    }
}
