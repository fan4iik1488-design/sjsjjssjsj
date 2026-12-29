package com.multirium.mobile.gui.speedometr;

import android.content.Context;
import android.graphics.*;
import android.view.View;

/** Спидометр по макету: топливо слева, скорость и пробег в центре, здоровье авто справа. */
public class FigmaGauge extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    int speed, fuel, hp;
    long mileage;

    FigmaGauge(Context c) { super(c); }

    private void ring(Canvas c, float x, float y, float r, float part, int color, String label) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(r * 0.16f);
        p.setColor(0x55FFFFFF);
        c.drawCircle(x, y, r, p);
        p.setColor(color);
        c.drawArc(new RectF(x - r, y - r, x + r, y + r), -90, 360 * Math.max(0, Math.min(1, part)), false, p);
        text(c, label, x, y + r * 0.2f, r * 0.55f, Color.WHITE);
    }

    private void text(Canvas c, String s, float x, float y, float size, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(Typeface.DEFAULT_BOLD);
        p.setTextSize(size);
        p.setColor(color);
        c.drawText(s, x, y, p);
    }

    @Override protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), r = h * 0.22f;
        text(c, "КМ/Ч", w / 2, h * 0.17f, h * 0.15f, Color.WHITE);
        text(c, String.format("%03d", speed), w / 2, h * 0.65f, h * 0.52f, speed == 0 ? 0x99FFFFFF : Color.WHITE);
        text(c, String.format("%06d", mileage), w / 2, h * 0.9f, h * 0.15f, 0x99FFFFFF);
        ring(c, w * 0.14f, h * 0.5f, r, fuel / 100f, 0xFFE0C95A, "F");
        ring(c, w * 0.86f, h * 0.5f, r, hp / 1000f, Color.WHITE, "HP");
    }
}
