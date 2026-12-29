package com.multirium.mobile.gui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.Button;
import android.widget.GridLayout;
import com.nvidia.devtech.NvEventQueueActivity;
import java.nio.charset.StandardCharsets;

/** Планшет: плитки, которые отправляют серверные команды. */
public final class TabletDialog {
    private static final String[][] APPS = {
        {"Звонки", "#p0"}, {"Контакты", "#p1"}, {"Сообщения", "#p4"}, {"Связь", "#p3"}, {"Магазин", "#a5"},
        {"Навигатор", "#a4"}, {"Транспорт", "#a16"}, {"Гараж", "#a6"}, {"Музыка", "#music"}, {"Меню", "/mm"},
        {"Инвентарь", "/inv"}, {"Банк", "/bank"}, {"Статистика", "/stats"}, {"Донат", "/donate"}, {"Репорт", "/report"},
        {"Кнопки худа", "#hud"}};

    private static android.view.View open;

    public static void show(Context ignored) {
        NvEventQueueActivity a = NvEventQueueActivity.getInstance();
        if (a == null) return;
        a.runOnUiThread(() -> {
            try { build(a); } catch (RuntimeException e) { android.util.Log.e("Tablet", "open failed", e); }
        });
    }

    private static void close() {
        if (open != null) ((android.view.ViewGroup) open.getParent()).removeView(open);
        open = null;
    }

    private static void build(NvEventQueueActivity c) {
        close();
        float dp = c.getResources().getDisplayMetrics().density;
        int w = (int) (c.getResources().getDisplayMetrics().widthPixels * 0.8f);
        GridLayout grid = new GridLayout(c);
        grid.setColumnCount(5);
        int pad = (int) (14 * dp), gap = (int) (6 * dp);
        grid.setPadding(pad, pad, pad, pad);
        grid.setBackground(box(0xF2101010, 22 * dp, dp));
        for (String[] app : APPS) {
            Button b = new Button(c);
            b.setText(app[0]);
            b.setTextColor(Color.WHITE);
            b.setAllCaps(false);
            b.setBackground(box(0xFF222222, 14 * dp, dp));
            b.setOnClickListener(v -> {
                close();
                if (app[1].equals("#hud")) { com.multirium.mobile.gui.hud.HudEditor.start(c); return; }
                if (app[1].startsWith("#")) { com.multirium.mobile.gui.network.PhoneGui.launch(c, app[1]); return; }
                NvEventQueueActivity.getInstance().sendCommand(app[1].getBytes(StandardCharsets.US_ASCII));
            });
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = (w - 2 * pad) / 5 - 2 * gap;
            p.height = (int) (62 * dp);
            p.setMargins(gap, gap, gap, gap);
            grid.addView(b, p);
        }
        android.widget.FrameLayout layer = new android.widget.FrameLayout(c);
        layer.setBackgroundColor(0x88000000);
        layer.setOnClickListener(v -> close());
        grid.setClickable(true);
        layer.addView(grid, new android.widget.FrameLayout.LayoutParams(w, -2, Gravity.CENTER));
        android.view.ViewGroup content = c.findViewById(android.R.id.content);
        content.addView(layer, new android.view.ViewGroup.LayoutParams(-1, -1));
        open = layer;
    }

    private static GradientDrawable box(int color, float radius, float dp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        g.setStroke((int) dp, 0x40FFFFFF);
        return g;
    }
}
