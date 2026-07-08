package com.example.tictactoeapplication.utils;

import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HttpUtils {
    private static final String TAG = "HttpUtils";
    private static final int TIMEOUT = 10000; // 10 seconds
    private static final ExecutorService executor = Executors.newCachedThreadPool();

    public interface HttpCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public static void post(String urlString, JSONObject jsonBody, HttpCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                
                // Setup connection
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");
                connection.setDoOutput(true);
                connection.setDoInput(true);
                connection.setConnectTimeout(TIMEOUT);
                connection.setReadTimeout(TIMEOUT);

                // Send JSON body
                if (jsonBody != null) {
                    try (OutputStream os = connection.getOutputStream()) {
                        byte[] input = jsonBody.toString().getBytes(StandardCharsets.UTF_8);
                        os.write(input, 0, input.length);
                    }
                }

                // Get response
                int responseCode = connection.getResponseCode();
                BufferedReader reader;
                
                if (responseCode >= 200 && responseCode < 300) {
                    reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                } else {
                    reader = new BufferedReader(new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                String responseString = response.toString();
                
                if (responseCode >= 200 && responseCode < 300) {
                    callback.onSuccess(responseString);
                } else {
                    callback.onError("HTTP Error " + responseCode + ": " + responseString);
                }

            } catch (IOException e) {
                callback.onError("Network error: " + e.getMessage());
            } catch (Exception e) {
                callback.onError("Unexpected error: " + e.getMessage());
            }
        });
    }

    public static void get(String urlString, HttpCallback callback) {
        executor.execute(() -> {
            try {
                URL url = new URL(urlString);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                
                // Setup connection
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Accept", "application/json");
                connection.setConnectTimeout(TIMEOUT);
                connection.setReadTimeout(TIMEOUT);

                // Get response
                int responseCode = connection.getResponseCode();
                BufferedReader reader;
                
                if (responseCode >= 200 && responseCode < 300) {
                    reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                } else {
                    reader = new BufferedReader(new InputStreamReader(connection.getErrorStream(), StandardCharsets.UTF_8));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                String responseString = response.toString();
                
                if (responseCode >= 200 && responseCode < 300) {
                    callback.onSuccess(responseString);
                } else {
                    callback.onError("HTTP Error " + responseCode + ": " + responseString);
                }

            } catch (IOException e) {
                callback.onError("Network error: " + e.getMessage());
            } catch (Exception e) {
                callback.onError("Unexpected error: " + e.getMessage());
            }
        });
    }

    public static JSONObject createJsonObject(String... keyValues) {
        JSONObject json = new JSONObject();
        try {
            for (int i = 0; i < keyValues.length; i += 2) {
                if (i + 1 < keyValues.length) {
                    json.put(keyValues[i], keyValues[i + 1]);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return json;
    }
}