package com.example.tictactoeapplication.services;

import android.content.Context;
import android.util.Log;
import org.json.JSONException;
import org.json.JSONObject;
import java.net.URI;
import java.net.URISyntaxException;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

public class WebSocketService extends WebSocketListener {
    private static final String TAG = "WebSocketService";
    private static final String WS_URL = "ws://10.0.2.2:8080/api/ws";
    
    private WebSocket webSocket;
    private OkHttpClient client;
    private Context context;
    private WebSocketCallback callback;
    private AuthService authService;

    public interface WebSocketCallback {
        void onConnected();
        void onDisconnected();
        void onMatchFound(String opponent);
        void onGameStart(boolean isMyTurn);
        void onOpponentMove(int row, int col);
        void onGameEnd(String result, String winner);
        void onError(String error);
    }

    public WebSocketService(Context context) {
        this.context = context;
        this.client = new OkHttpClient();
        this.authService = new AuthService(context);
    }

    public void connect(WebSocketCallback callback) {
        this.callback = callback;
        
        String token = authService.getToken();
        if (token == null) {
            callback.onError("Không có token đăng nhập");
            return;
        }

        try {
            Request request = new Request.Builder()
                    .url(WS_URL)
                    .addHeader("Authorization", "Bearer " + token)
                    .build();

            webSocket = client.newWebSocket(request, this);
            Log.d(TAG, "Connecting to WebSocket: " + WS_URL);
        } catch (Exception e) {
            Log.e(TAG, "Error connecting to WebSocket", e);
            callback.onError("Lỗi kết nối WebSocket: " + e.getMessage());
        }
    }

    public void joinMatchmaking(String gameType, String mapSize) {
        if (webSocket != null) {
            try {
                JSONObject message = new JSONObject();
                message.put("type", "FIND_MATCH");
                message.put("gameType", gameType);
                message.put("mapSize", mapSize);
                
                webSocket.send(message.toString());
                Log.d(TAG, "Sent matchmaking request: " + message.toString());
            } catch (JSONException e) {
                Log.e(TAG, "Error creating matchmaking message", e);
            }
        }
    }

    public void sendMove(int row, int col) {
        if (webSocket != null) {
            try {
                JSONObject message = new JSONObject();
                message.put("type", "MOVE");
                message.put("row", row);
                message.put("col", col);
                
                webSocket.send(message.toString());
                Log.d(TAG, "Sent move: " + message.toString());
            } catch (JSONException e) {
                Log.e(TAG, "Error creating move message", e);
            }
        }
    }

    public void disconnect() {
        if (webSocket != null) {
            webSocket.close(1000, "User disconnected");
            webSocket = null;
        }
    }

    @Override
    public void onOpen(WebSocket webSocket, Response response) {
        Log.d(TAG, "WebSocket connected");
        if (callback != null) {
            callback.onConnected();
        }
    }

    @Override
    public void onMessage(WebSocket webSocket, String text) {
        Log.d(TAG, "Received message: " + text);
        
        try {
            JSONObject message = new JSONObject(text);
            String type = message.getString("type");
            
            switch (type) {
                case "MATCH_FOUND":
                    String opponent = message.getString("opponent");
                    if (callback != null) {
                        callback.onMatchFound(opponent);
                    }
                    break;
                    
                case "GAME_START":
                    boolean isMyTurn = message.getBoolean("isMyTurn");
                    if (callback != null) {
                        callback.onGameStart(isMyTurn);
                    }
                    break;
                    
                case "OPPONENT_MOVE":
                    int row = message.getInt("row");
                    int col = message.getInt("col");
                    if (callback != null) {
                        callback.onOpponentMove(row, col);
                    }
                    break;
                    
                case "GAME_END":
                    String result = message.getString("result");
                    String winner = message.optString("winner", "");
                    if (callback != null) {
                        callback.onGameEnd(result, winner);
                    }
                    break;
                    
                default:
                    Log.w(TAG, "Unknown message type: " + type);
                    break;
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing WebSocket message", e);
            if (callback != null) {
                callback.onError("Lỗi parse message: " + e.getMessage());
            }
        }
    }

    @Override
    public void onClosing(WebSocket webSocket, int code, String reason) {
        Log.d(TAG, "WebSocket closing: " + reason);
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
        Log.d(TAG, "WebSocket closed: " + reason);
        if (callback != null) {
            callback.onDisconnected();
        }
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, Response response) {
        Log.e(TAG, "WebSocket failure", t);
        if (callback != null) {
            callback.onError("Lỗi WebSocket: " + t.getMessage());
        }
    }
}