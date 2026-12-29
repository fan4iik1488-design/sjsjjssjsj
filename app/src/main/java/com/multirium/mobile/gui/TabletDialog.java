package com.multirium.mobile.gui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.Window;
import android.widget.Button;
import android.widget.GridLayout;
import com.nvidia.devtech.NvEventQueueActivity;
import java.nio.charset.StandardCharsets;

/** Планшет: плитки, которые отправляют серверные команды. */
public final class TabletDialog {
    private static final String[][] APPS = {
        {"Меню", "/mm"}, {"Инвентарь", "/inv"}, {"Телефон", "/phone"}, {"Навигатор", "/gps"},
        {"Банк", "/bank"}, {"Статистика", "/stats"}, {"Донат", "/donate"}, {"Репорт", "/report"}};

    public static void show(Context c) {
        float dp = c.getResources().getDisplayMetrics().density;
        int w = (int) (c.getResources().getDisplayMetrics().widthPixels * 0.7f);
        Dialog d = new Dialog(c);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        GridLayout grid = new GridLayout(c);
        grid.setColumnCount(4);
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
                d.dismiss();
                NvEventQueueActivity.getInstance().sendCommand(app[1].getBytes(StandardCharsets.US_ASCII));
            });
            GridLayout.LayoutParams p = new GridLayout.LayoutParams();
            p.width = (w - 2 * pad) / 4 - 2 * gap;
            p.height = (int) (84 * dp);
            p.setMargins(gap, gap, gap, gap);
            grid.addView(b, p);
        }
        d.setContentView(grid);
        d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        d.getWindow().setGravity(Gravity.CENTER);
        d.show();
        d.getWindow().setLayout(w, -2);
    }

    private static GradientDrawable box(int color, float radius, float dp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radius);
        g.setStroke((int) dp, 0x40FFFFFF);
        return g;
    }
}
