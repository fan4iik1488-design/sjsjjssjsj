package com.multirium.mobile.launcher;

import android.content.Context;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Адрес по умолчанию задаётся здесь (IP или домен).
 * Запасной способ: файл Android/data/com.M3moryDev.tg/files/server.txt
 * со строкой "адрес:порт" или просто "адрес" перекрывает его без пересборки.
 */
public final class ServerConfig {
    public static final String NAME = "CRIMSON";
    public static final String IP = "188.127.241.74"; // <- твой IP или домен
    public static final int PORT = 2772;              // <- твой порт

    public final String host;
    public final int port;

    private ServerConfig(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public static ServerConfig resolve(Context context) {
        ServerConfig fallback = new ServerConfig(IP, PORT);
        File dir = context.getExternalFilesDir(null);
        if (dir == null) return fallback;
        File file = new File(dir, "server.txt");
        if (!file.isFile()) return fallback;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line = in.readLine();
            if (line == null) return fallback;
            line = line.replace("\uFEFF", "").trim();
            int colon = line.indexOf(':');
            String host = colon < 0 ? line : line.substring(0, colon).trim();
            int port = colon < 0 ? PORT : Integer.parseInt(line.substring(colon + 1).trim());
            if (!host.matches("[A-Za-z0-9.-]{1,253}") || port < 1 || port > 65535) return fallback;
            return new ServerConfig(host, port);
        } catch (Exception e) {
            android.util.Log.w("ServerConfig", "server.txt не прочитан", e);
            return fallback;
        }
    }
}
