package com.duy.ide.javaide.ai;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public final class AiApiClient {
    public static final String KEY_BASE_URL = "ai_base_url";
    public static final String KEY_API_KEY = "ai_api_key";
    public static final String KEY_MODEL = "ai_model";

    private AiApiClient() {
    }

    public static String chat(Context context, String question, String projectContext) throws Exception {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        String endpoint = prefs.getString(KEY_BASE_URL, "").trim();
        String apiKey = prefs.getString(KEY_API_KEY, "").trim();
        String model = prefs.getString(KEY_MODEL, "").trim();
        if (endpoint.length() == 0) throw new IOException("Set AI base URL in Settings first");
        if (apiKey.length() == 0) throw new IOException("Set AI API key in Settings first");

        JSONObject system = new JSONObject();
        system.put("role", "system");
        system.put("content", "You are a helpful Java/Android coding assistant. Project context:\n" + projectContext);
        JSONObject user = new JSONObject();
        user.put("role", "user");
        user.put("content", question);
        JSONArray messages = new JSONArray();
        messages.put(system);
        messages.put(user);

        JSONObject body = new JSONObject();
        if (model.length() > 0) body.put("model", model);
        body.put("messages", messages);
        body.put("temperature", 0.2);

        HttpURLConnection connection = (HttpURLConnection) new URL(endpoint).openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setRequestProperty("Authorization", "Bearer " + apiKey);
        connection.setDoOutput(true);
        connection.setConnectTimeout(15000);
        connection.setReadTimeout(30000);

        OutputStream out = connection.getOutputStream();
        try {
            out.write(body.toString().getBytes("UTF-8"));
        } finally {
            out.close();
        }

        int status = connection.getResponseCode();
        InputStream in = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
        String raw = readAll(in);
        connection.disconnect();
        if (status >= 400) throw new IOException("HTTP " + status + ": " + raw);

        JSONObject json = new JSONObject(raw);
        JSONArray choices = json.optJSONArray("choices");
        if (choices != null && choices.length() > 0) {
            JSONObject first = choices.optJSONObject(0);
            if (first != null) {
                JSONObject message = first.optJSONObject("message");
                if (message != null) return message.optString("content", raw);
                return first.optString("text", raw);
            }
        }
        return raw;
    }

    private static String readAll(InputStream in) throws IOException {
        if (in == null) return "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));
        StringBuilder result = new StringBuilder();
        String line;
        try {
            while ((line = reader.readLine()) != null) result.append(line).append('\n');
        } finally {
            reader.close();
        }
        return result.toString().trim();
    }
}
