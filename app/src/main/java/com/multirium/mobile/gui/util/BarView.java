package com.multirium.mobile.gui.util;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;

/** Горизонтальная полоска HP/брони/голода. Цвет задаётся через android:tag. */
public class BarView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float progress = 1f;

    public BarView(Context c, AttributeSet a) { super(c, a); }

    public void setProgress(float value) {
        progress = Math.max(0f, Math.min(1f, value));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight(), r = h / 4f;
        paint.setColor(0x99111111);
        canvas.drawRoundRect(0, 0, w, h, r, r, paint);
        paint.setColor(getTag() == null ? Color.WHITE : Color.parseColor(getTag().toString()));
        canvas.drawRoundRect(w * (1f - progress), 0, w, h, r, r, paint);
    }
}
