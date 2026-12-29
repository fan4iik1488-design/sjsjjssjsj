package com.multirium.mobile.gui

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import com.multirium.mobile.GUIWrapper
import com.multirium.mobile.R
import com.multirium.mobile.launcher.LrScaledLayout
import com.multirium.mobile.databinding.GameLoadScreenBinding
import org.json.JSONObject

class LoadingScreen : GUIWrapper {
    private var binding: GameLoadScreenBinding? = null
    private var activity: Activity? = null
    private var root: ViewGroup? = null

    private var percent = 0
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    // Движок не сообщает реальный прогресс, поэтому проценты оценочные: растут до 99.
    private val tick = object : Runnable {
        override fun run() {
            if (percent < 99) show(percent + maxOf(1, (99 - percent) / 25))
            handler.postDelayed(this, 250)
        }
    }

    private fun show(value: Int) {
        percent = value.coerceIn(0, 100)
        binding?.loadingPercent?.text = "$percent%"
        binding?.loadingRing?.setProgress(percent)
    }

    override fun onShow(data: JSONObject?) {
        if (binding!!.root.parent == null) {
            root!!.addView(binding!!.root)
            show(0)
            handler.removeCallbacks(tick)
            handler.post(tick)
        }
    }

    override fun onClose() {
        handler.removeCallbacks(tick)
        if (binding!!.root.parent != null) {
            binding!!.loadingRing.setProgress(0)
            root!!.removeView(binding!!.root)
        }
    }

    override fun receiveUIpacket(data: JSONObject?) {
        val str = data?.optString("loading", "Загрузка игры...") ?: "Загрузка игры..."
        if (data?.has("progress") == true) show(data.optInt("progress"))
        binding!!.gameStatus.text = if (str.isBlank() || str.startsWith("ИДЁТ ЗАГРУЗКА", ignoreCase = true)) "Загрузка игры..." else str
    }

    companion object {
        @JvmStatic
        fun newInstance(activity: Activity?, root: ViewGroup?): LoadingScreen {
            val screen = LoadingScreen()
            screen.activity = activity
            screen.root = root
            screen.binding =
                GameLoadScreenBinding.inflate(LayoutInflater.from(activity), root, false)
            return screen
        }
    }
}