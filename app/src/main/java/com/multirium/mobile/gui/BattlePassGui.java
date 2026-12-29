package com.multirium.mobile.gui;

import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.multirium.mobile.R;
import com.multirium.mobile.core.Samp;
import com.multirium.mobile.gui.network.ServerGuiManager;

import org.json.JSONObject;

/** Боевой пропуск с исходным визуальным макетом и серверным обменом. */
public final class BattlePassGui implements ServerGuiManager.Screen {
    private static final float W = 1568f, H = 689f;
    private final Samp activity;
    private final ServerGuiManager manager;
    private Dialog dialog;
    private ImageView art;
    private boolean all;
    private JSONObject state = new JSONObject();

    public BattlePassGui(Samp activity, FrameLayout root, ServerGuiManager manager) {
        this.activity = activity;
        this.manager = manager;
    }

    public void request() {
        if (dialog != null && dialog.isShowing()) { closeRequested(); return; }
        send(-2, 0, 0);
    }

    private void send(int action, int level, int track) {
        try {
            JSONObject data = new JSONObject();
            data.put("action", action);
            data.put("level", level);
            data.put("track", track);
            manager.send(ServerGuiManager.BATTLE_PASS, data);
        } catch (Exception ignored) { }
    }

    @Override public void show(JSONObject data) {
        state = data == null ? new JSONObject() : data;
        activity.runOnUiThread(() -> {
            if (dialog != null && dialog.isShowing()) { updateArtwork(); return; }
            dialog = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            FrameLayout root = new FrameLayout(activity);
            root.setBackgroundColor(0xFF323232);
            art = new ImageView(activity);
            art.setImageResource(R.drawable.cr_bp_main);
            art.setScaleType(ImageView.ScaleType.FIT_CENTER);
            root.addView(art, -1, -1);
            all = false;
            art.setOnTouchListener((v, e) -> {
                if (e.getAction() != MotionEvent.ACTION_UP) return true;
                float s = Math.min(v.getWidth() / W, v.getHeight() / H);
                if (s <= 0f) return true;
                float x = (e.getX() - (v.getWidth() - W * s) / 2f) / s;
                float y = (e.getY() - (v.getHeight() - H * s) / 2f) / s;
                if (x > 1440 && y < 120) closeRequested();
                else if (x > 580 && x < 780 && y < 110) {
                    closeLocal();
                    Samp.getInstance().requestDonate();
                } else if (all ? y > 560 : (x > 645 && x < 925 && y > 560 && y < 640)) {
                    all = !all;
                    updateArtwork();
                }
                return true;
            });
            if (dialog.getWindow() != null) dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            dialog.setContentView(root);
            dialog.setOnDismissListener(d -> { art = null; dialog = null; });
            dialog.show();
        });
    }

    private void updateArtwork() {
        if (art != null) art.setImageResource(all ? R.drawable.cr_bp_all : R.drawable.cr_bp_main);
    }

    @Override public void update(JSONObject data) { state = data == null ? new JSONObject() : data; }
    @Override public void close(JSONObject data) { closeLocal(); }
    @Override public void reset() { closeLocal(); }

    public void closeRequested() {
        if (dialog == null || !dialog.isShowing()) return;
        send(-1, 0, 0);
        closeLocal();
    }

    private void closeLocal() {
        Dialog current = dialog;
        dialog = null;
        art = null;
        if (current != null && current.isShowing()) current.dismiss();
    }

    public boolean back() {
        if (dialog == null || !dialog.isShowing()) return false;
        closeRequested();
        return true;
    }
}
