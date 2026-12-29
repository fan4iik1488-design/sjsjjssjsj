package com.multirium.mobile.gui.util;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;

/** Кольцо загрузки из launch.fig. progress < 0 - бесконечное вращение. */
public class RingProgressView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private int progress = 0;

    public RingProgressView(Context c, AttributeSet a) {
        super(c, a);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setProgress(int value) {
        progress = Math.min(value, 100);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float stroke = getWidth() * 0.05f;
        paint.setStrokeWidth(stroke);
        oval.set(stroke, stroke, getWidth() - stroke, getHeight() - stroke);
        paint.setColor(0x33FFFFFF);
        canvas.drawOval(oval, paint);
        paint.setColor(0xFFB8B8B8);
        if (progress < 0) {
            float start = (android.os.SystemClock.uptimeMillis() % 1200L) * 0.3f;
            canvas.drawArc(oval, start, 100, false, paint);
            postInvalidateOnAnimation();
        } else {
            canvas.drawArc(oval, -90, progress * 3.6f, false, paint);
        }
    }
}
