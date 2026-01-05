package com.tgpay.smslistener;

import android.util.Log;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

public class SmsSender {
    private static final String TAG = "SmsSender";
    private final String serverUrl;

    public interface Callback {
        void onSuccess();
        void onError(String error);
    }

    public SmsSender(String serverUrl) {
        this.serverUrl = serverUrl;
    }

    public void send(SmsData data, Callback callback) {
        new Thread(() -> {
            try {
                URL url = new URL(serverUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setDoOutput(true);

                JSONObject json = new JSONObject();
                json.put("amount", data.amount);
                json.put("from", data.from);
                json.put("provider", data.provider);
                json.put("timestamp", data.timestamp);

                String jsonString = json.toString();
                Log.d(TAG, "Envoi JSON: " + jsonString);

                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = jsonString.getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                    callback.onSuccess();
                } else {
                    callback.onError("Code HTTP: " + responseCode);
                }

                conn.disconnect();
            } catch (IOException e) {
                Log.e(TAG, "Erreur envoi HTTP", e);
                callback.onError(e.getMessage());
            } catch (Exception e) {
                Log.e(TAG, "Erreur générique", e);
                callback.onError(e.getMessage());
            }
        }).start();
    }
}

