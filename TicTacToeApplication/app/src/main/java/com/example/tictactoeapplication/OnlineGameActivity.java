package com.example.tictactoeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.tictactoeapplication.services.AuthService;
import com.example.tictactoeapplication.services.UserStatsService;
import com.example.tictactoeapplication.models.User;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

public class OnlineGameActivity extends AppCompatActivity {
    private static final String TAG = "OnlineGameActivity";
    private static final String WS_URL = "http://10.0.2.2:8080/api/ws"; // SockJS base endpoint

    // UI Elements
    private TextView tvPlayer1Name, tvPlayer2Name;
    private TextView tvPlayer1Score, tvPlayer2Score;
    private TextView tvGameStatus;
    private ImageView btnBack;
    private ImageView btnMenu;
    private View[][] boardCells = new View[3][3];
    private TextView turnTextView;

    // Game State
    private int[][] gameBoard = new int[3][3];
    private boolean isMyTurn = false;
    private String myUsername;
    private String opponentUsername;
    private String currentRoomId;
    private String mySymbol = "X";
    private String opponentSymbol = "O";
    private boolean gameActive = false;

    // Services
    private AuthService authService;
    private UserStatsService userStatsService;

    // WebSocket
    private OkHttpClient client;
    private WebSocket webSocket;
    private boolean isConnected = false;
    private boolean isStompConnected = false;
    private boolean isSearchingMatch = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_online_game);

        // Initialize services first
        authService = new AuthService(this);
        userStatsService = new UserStatsService(this);

        // Debug: Check auth status
        Log.d(TAG, "AuthService token: " + authService.getToken());
        Log.d(TAG, "AuthService isLoggedIn: " + authService.isLoggedIn());

        // Check if user is authenticated
        if (!authService.isLoggedIn()) {
            Log.e(TAG, "User is not logged in!");
            Toast.makeText(this, "Bạn chưa đăng nhập. Vui lòng đăng nhập để chơi online.", Toast.LENGTH_LONG).show();

            // Redirect to login
            Intent loginIntent = new Intent(this, LoginActivity.class);
            loginIntent.putExtra("from_game_request", true);
            startActivity(loginIntent);
            finish();
            return;
        }

        // Get username from intent or AuthService
        myUsername = getIntent().getStringExtra("username");
        Log.d(TAG, "Username from intent: " + myUsername);

        if (myUsername == null) {
            // Try to get from AuthService
            Log.d(TAG, "Username from intent is null, checking AuthService...");
            Log.d(TAG, "AuthService isLoggedIn: " + authService.isLoggedIn());

            if (authService.isLoggedIn()) {
                User currentUser = authService.getCurrentUser();
                Log.d(TAG, "Current user from AuthService: " + currentUser);

                if (currentUser != null) {
                    myUsername = currentUser.getUsername();
                    Log.d(TAG, "Username from AuthService: " + myUsername);
                }
            }
        }

        Log.d(TAG, "Final username: " + myUsername);

        if (myUsername == null) {
            Log.e(TAG, "Cannot get username from both intent and AuthService");
            Toast.makeText(this, "Không thể lấy thông tin người dùng", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Initialize UI
        initializeUI();
        initializeBoard();

        // Initialize WebSocket
        initializeWebSocket();

        // Connect and start matchmaking
        connectWebSocket();
    }

    private void initializeUI() {
        tvPlayer1Name = findViewById(R.id.tvUser);
        tvPlayer2Name = findViewById(R.id.tvRobot);
        tvPlayer1Score = findViewById(R.id.tvPlayer1Score);
        tvPlayer2Score = findViewById(R.id.tvPlayer2Score);
        tvGameStatus = findViewById(R.id.tvGameStatus);
        btnBack = findViewById(R.id.btnBack);
        btnMenu = findViewById(R.id.btnMenu);

        if (tvPlayer1Name != null) {
            tvPlayer1Name.setText(myUsername);
        }
        if (tvPlayer2Name != null) {
            tvPlayer2Name.setText("Đang tìm đối thủ...");
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (isSearchingMatch) {
                    cancelMatchmaking();
                }
                if (webSocket != null) {
                    webSocket.close(1000, "User leaving");
                }
                finish();
            });
        }

        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                Intent intent = new Intent(this, LoggedInMenuActivity.class);
                intent.putExtra("username", myUsername);
                startActivity(intent);
                finish();
            });
        }

        // Load current user stats
        loadCurrentUserStats();
    }

    private void initializeBoard() {
        // Initialize 3x3 grid
        int[] cellIds = {
                R.id.cell00, R.id.cell01, R.id.cell02,
                R.id.cell10, R.id.cell11, R.id.cell12,
                R.id.cell20, R.id.cell21, R.id.cell22
        };

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                View cell = findViewById(cellIds[i * 3 + j]);
                if (cell != null) {
                    boardCells[i][j] = cell;
                    final int row = i;
                    final int col = j;

                    cell.setOnClickListener(v -> onCellClick(row, col));
                    gameBoard[i][j] = 0;
                }
            }
        }
    }

    private void initializeWebSocket() {
        client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .build();
    }

    private void connectWebSocket() {
        String token = authService.getToken();
        if (token == null) {
            Toast.makeText(this, "Không có token xác thực", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        updateGameStatus("Đang kết nối WebSocket...");

        // Kết nối WebSocket trực tiếp
        actuallyConnectWebSocket(token);
    }



    private void actuallyConnectWebSocket(String token) {
        // SockJS WebSocket endpoint - server sẽ expect STOMP frames
        String wsUrl = WS_URL.replace("http://", "ws://") + "/websocket";
        Request request = new Request.Builder()
                .url(wsUrl)
                .addHeader("Authorization", "Bearer " + token)
                .build();

        webSocket = client.newWebSocket(request, new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                Log.d(TAG, "WebSocket connected - sending STOMP CONNECT");
                runOnUiThread(() -> {
                    isConnected = true;
                    updateGameStatus("Kết nối thành công. Đang thiết lập STOMP...");
                    sendStompConnect();
                });
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                Log.d(TAG, "=== RAW STOMP Frame ===");
                Log.d(TAG, "Content: " + text);
                Log.d(TAG, "=== End Frame ===");
                runOnUiThread(() -> handleStompFrame(text));
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                Log.d(TAG, "WebSocket bytes received: " + bytes.hex());
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                Log.d(TAG, "WebSocket closing: " + code + " / " + reason);
                runOnUiThread(() -> {
                    isConnected = false;
                    updateGameStatus("Kết nối bị đóng: " + reason);
                });
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                Log.e(TAG, "WebSocket error", t);
                String errorMsg = t.getMessage();
                String responseInfo;
                if (response != null) {
                    responseInfo = " (HTTP " + response.code() + ")";
                } else {
                    responseInfo = "";
                }

                runOnUiThread(() -> {
                    isConnected = false;
                    updateGameStatus("Lỗi kết nối: " + errorMsg + responseInfo);
                    Toast.makeText(OnlineGameActivity.this, "Lỗi WebSocket: " + errorMsg, Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void startMatchmaking() {
        if (!isStompConnected) {
            updateGameStatus("Chưa kết nối STOMP");
            return;
        }

        isSearchingMatch = true;
        updateGameStatus("Đang tìm trận đấu...");

        try {
            // Gửi STOMP SEND frame như example: stompClient.send('/app/matchmaking/join', {}, JSON.stringify(...))
            JSONObject payload = new JSONObject();
            payload.put("gameMode", "PVP");
            payload.put("isRanked", true);

            String stompFrame = "SEND\n" +
                    "destination:/app/matchmaking/join\n" +
                    "content-type:application/json\n" +
                    "\n" +
                    payload.toString() + "\u0000";

            webSocket.send(stompFrame);
            Log.d(TAG, "Sent STOMP matchmaking request: " + payload.toString());

        } catch (JSONException e) {
            Log.e(TAG, "Error creating matchmaking request", e);
            updateGameStatus("Lỗi tạo yêu cầu tìm trận");
        }
    }

    private void cancelMatchmaking() {
        if (!isConnected || !isSearchingMatch) {
            return;
        }

        try {
            JSONObject stompMessage = new JSONObject();
            stompMessage.put("command", "SEND");
            stompMessage.put("destination", "/app/matchmaking/cancel");
            stompMessage.put("body", "{}");

            webSocket.send(stompMessage.toString());
            isSearchingMatch = false;
            updateGameStatus("Đã hủy tìm trận");

        } catch (JSONException e) {
            Log.e(TAG, "Error canceling matchmaking", e);
        }
    }

    private void handleWebSocketMessage(String message) {
        try {
            JSONObject json = new JSONObject(message);

            // Handle different message types based on STOMP protocol
            if (json.has("command")) {
                String command = json.getString("command");

                if ("MESSAGE".equals(command)) {
                    String destination = json.optString("destination", "");
                    String body = json.optString("body", "");

                    if (destination.contains("/user/queue/matchmaking")) {
                        handleMatchmakingResponse(body);
                    } else if (destination.contains("/topic/room/")) {
                        handleGameEvent(body);
                    } else if (destination.contains("/user/queue/game-error")) {
                        handleGameError(body);
                    }
                }
            }

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing WebSocket message", e);
        }
    }

    private void handleMatchmakingResponse(String body) {
        try {
            JSONObject response = new JSONObject(body);
            String status = response.optString("status", "");

            switch (status) {
                case "SEARCHING":
                    int waitTime = response.optInt("estimatedWaitTime", 0);
                    updateGameStatus("Đang tìm trận... (ước tính: " + waitTime + "s)");
                    break;

                case "MATCH_FOUND":
                    isSearchingMatch = false;
                    currentRoomId = response.optString("roomId", "");
                    opponentUsername = response.optString("opponentUsername", "Đối thủ");

                    updateGameStatus("Tìm thấy đối thủ: " + opponentUsername);
                    if (tvPlayer2Name != null) {
                        tvPlayer2Name.setText(opponentUsername);
                    }

                    loadOpponentInfo(opponentUsername);
                    subscribeToRoom(currentRoomId);
                    break;

                case "CANCELLED":
                    isSearchingMatch = false;
                    updateGameStatus("Đã hủy tìm trận");
                    break;

                case "ERROR":
                    isSearchingMatch = false;
                    String errorMsg = response.optString("message", "Lỗi không xác định");
                    updateGameStatus("Lỗi: " + errorMsg);
                    break;
            }

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing matchmaking response", e);
        }
    }

    private void subscribeToRoom(String roomId) {
        Log.d(TAG, "=== SUBSCRIBING TO ROOM ===");
        Log.d(TAG, "Room ID: " + roomId);

        // Subscribe như example: stompClient.subscribe('/topic/room/' + roomId, ...)
        String subscribeFrame = "SUBSCRIBE\n" +
                "id:room-" + roomId + "\n" +
                "destination:/topic/room/" + roomId + "\n" +
                "\n" +
                "\u0000";

        webSocket.send(subscribeFrame);
        Log.d(TAG, "Subscribed to room: " + roomId);

        // Set a delay to auto-start game if no GAME_START event received
        new android.os.Handler().postDelayed(() -> {
            if (!gameActive && currentRoomId != null) {
                Log.w(TAG, "No GAME_START event received after 3 seconds, auto-starting");
                autoStartGame();
            }
        }, 3000);
    }

    private void handleGameEvent(String body) {
        try {
            JSONObject event = new JSONObject(body);
            String eventType = event.optString("eventType", "");

            switch (eventType) {
                case "GAME_START":
                    handleGameStart(event);
                    break;

                case "MOVE_MADE":
                    handleMoveMade(event);
                    break;

                case "GAME_END":
                    handleGameEnd(event);
                    break;

                case "PLAYER_JOIN":
                    String joinPlayer = event.optString("data", "");
                    Log.d(TAG, "Player joined: " + joinPlayer);
                    break;

                case "PLAYER_LEAVE":
                    String leavePlayer = event.optString("data", "");
                    updateGameStatus("Đối thủ đã rời khỏi trận đấu");
                    break;

                case "ERROR":
                    String errorMsg = event.optString("message", "Lỗi game");
                    updateGameStatus("Lỗi: " + errorMsg);
                    break;
            }

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing game event", e);
        }
    }

    private void handleGameStart(JSONObject event) {
        try {
            // Parse game start data
            JSONObject data = event.optJSONObject("data");
            String currentTurn = event.optString("currentTurn", "");

            if (data != null) {
                // Determine player symbols and turn
                String player1 = data.optString("player1", "");
                String player2 = data.optString("player2", "");

                // Set symbols based on player order
                if (myUsername.equals(player1)) {
                    mySymbol = "X";
                    opponentSymbol = "O";
                } else {
                    mySymbol = "O";
                    opponentSymbol = "X";
                }

                Log.d(TAG, "Game start - I am: " + myUsername + ", Symbol: " + mySymbol);
            }

            // Set turn based on currentTurn from event
            if (!currentTurn.isEmpty()) {
                isMyTurn = myUsername.equals(currentTurn);
            } else {
                // Fallback: X (first player) goes first
                isMyTurn = mySymbol.equals("X");
            }

            gameActive = true;
            resetGame();
            String turnText = isMyTurn ? "Lượt của bạn! (" + mySymbol + ")" : "Lượt của " + opponentUsername + " (" + opponentSymbol + ")";
            updateGameStatus(turnText);

            Log.d(TAG, "Game started. My turn: " + isMyTurn);

        } catch (Exception e) {
            Log.e(TAG, "Error handling game start", e);
            // Fallback
            gameActive = true;
            isMyTurn = true;
            updateGameStatus("Game started! Lượt của bạn!");
        }
    }

    private void handleMoveMade(JSONObject event) {
        try {
            JSONObject data = event.optJSONObject("data");
            String currentTurn = event.optString("currentTurn", "");

            if (data != null) {
                // Parse move details
                int row = data.optInt("row", -1);
                int col = data.optInt("col", -1);
                String player = data.optString("player", "");

                Log.d(TAG, "Move made by: " + player + " at (" + row + ", " + col + ")");

                // Parse full board if available
                if (data.has("board")) {
                    parseAndUpdateBoard(data.getJSONArray("board"));
                } else if (row >= 0 && row < 3 && col >= 0 && col < 3) {
                    // Update single cell if board not provided
                    if (player.equals(myUsername)) {
                        gameBoard[row][col] = 1; // My move
                        updateCellDisplay(row, col, 1);
                    } else {
                        gameBoard[row][col] = 2; // Opponent move
                        updateCellDisplay(row, col, 2);
                    }
                }
            }

            // Update turn based on currentTurn from event
            if (!currentTurn.isEmpty()) {
                isMyTurn = myUsername.equals(currentTurn);
                if (currentTurn.isEmpty()) {
                    updateGameStatus("Game Over");
                } else {
                    String turnText = isMyTurn ? "Lượt của bạn! (" + mySymbol + ")" : "Lượt của " + opponentUsername + " (" + opponentSymbol + ")";
                    updateGameStatus(turnText);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error handling move made", e);
        }
    }

    private void parseAndUpdateBoard(org.json.JSONArray boardArray) {
        try {
            Log.d(TAG, "Parsing board: " + boardArray.toString());

            for (int i = 0; i < Math.min(3, boardArray.length()); i++) {
                org.json.JSONArray row = boardArray.getJSONArray(i);
                for (int j = 0; j < Math.min(3, row.length()); j++) {
                    int value = row.getInt(j);
                    gameBoard[i][j] = value;
                    updateCellDisplay(i, j, value);
                    Log.d(TAG, "Board[" + i + "][" + j + "] = " + value);
                }
            }
        } catch (JSONException e) {
            Log.e(TAG, "Error parsing board", e);
        }
    }

    private void handleGameEnd(JSONObject event) {
        try {
            gameActive = false;
            isMyTurn = false;

            JSONObject data = event.optJSONObject("data");
            if (data != null) {
                String resultType = data.optString("resultType", "");
                String winner = data.optString("winner", "");

                String resultMessage;
                if ("DRAW".equals(resultType)) {
                    resultMessage = "Hòa! Trận đấu kết thúc bằng hòa.";
                } else if (winner.equals(myUsername)) {
                    resultMessage = "Chúc mừng! Bạn đã thắng!";
                } else {
                    resultMessage = "Tiếc quá! Bạn đã thua!";
                }

                updateGameStatus(resultMessage);
                Toast.makeText(this, resultMessage, Toast.LENGTH_LONG).show();

                // Show score changes if available
                int scoreChange1 = data.optInt("player1ScoreChange", 0);
                int scoreChange2 = data.optInt("player2ScoreChange", 0);
                if (scoreChange1 != 0 || scoreChange2 != 0) {
                    Log.d(TAG, "Score changes - Player1: " + scoreChange1 + ", Player2: " + scoreChange2);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error handling game end", e);
        }
    }

    private void handleGameError(String body) {
        try {
            JSONObject error = new JSONObject(body);
            String message = error.optString("message", "Lỗi game không xác định");

            updateGameStatus("Lỗi: " + message);
            Toast.makeText(this, "Lỗi game: " + message, Toast.LENGTH_LONG).show();

        } catch (JSONException e) {
            Log.e(TAG, "Error parsing game error", e);
        }
    }

    private void onCellClick(int row, int col) {
        Log.d(TAG, "Cell clicked: (" + row + ", " + col + ")");
        Log.d(TAG, "Game active: " + gameActive + ", My turn: " + isMyTurn + ", Cell value: " + gameBoard[row][col]);

        if (!gameActive) {
            Toast.makeText(this, "Game chưa bắt đầu hoặc đã kết thúc", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!isMyTurn) {
            Toast.makeText(this, "Chưa đến lượt của bạn", Toast.LENGTH_SHORT).show();
            return;
        }

        if (gameBoard[row][col] != 0) {
            Toast.makeText(this, "Ô này đã được đánh", Toast.LENGTH_SHORT).show();
            return;
        }

        makeMove(row, col);
    }

    private void makeMove(int row, int col) {
        if (!isStompConnected || currentRoomId == null) {
            Toast.makeText(this, "Chưa kết nối đến server", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            // Gửi STOMP frame như example: stompClient.send('/app/game/move', {}, JSON.stringify(...))
            JSONObject payload = new JSONObject();
            payload.put("roomId", currentRoomId);
            payload.put("row", row);
            payload.put("col", col);

            String stompFrame = "SEND\n" +
                    "destination:/app/game/move\n" +
                    "content-type:application/json\n" +
                    "\n" +
                    payload.toString() + "\u0000";

            webSocket.send(stompFrame);

            // Don't update UI optimistically - wait for server response
            Log.d(TAG, "Sent move to server: (" + row + ", " + col + ") in room: " + currentRoomId);

        } catch (JSONException e) {
            Log.e(TAG, "Error sending move", e);
            Toast.makeText(this, "Lỗi gửi nước đi", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetGame() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                gameBoard[i][j] = 0;
                updateCellDisplay(i, j, 0);
            }
        }
    }

    private void updateCellDisplay(int row, int col, int value) {
        View cell = boardCells[row][col];
        if (cell instanceof TextView) {
            TextView textCell = (TextView) cell;
            if (value == 1) {
                textCell.setText(mySymbol);
                textCell.setTextColor(getColor(android.R.color.holo_blue_bright));
            } else if (value == 2) {
                textCell.setText(opponentSymbol);
                textCell.setTextColor(getColor(android.R.color.holo_red_light));
            } else {
                textCell.setText("");
            }
        } else if (cell instanceof ImageView) {
            ImageView imageCell = (ImageView) cell;
            if (value == 1) {
                imageCell.setImageResource(R.drawable.x_large);
            } else if (value == 2) {
                imageCell.setImageResource(R.drawable.o_large);
            } else {
                imageCell.setImageResource(0);
            }
        }
    }

    private void updateGameStatus(String status) {
        if (tvGameStatus != null) {
            tvGameStatus.setText(status);
        }
    }

    private void loadCurrentUserStats() {
        if (userStatsService != null && myUsername != null) {
            userStatsService.getCurrentUserStats(new UserStatsService.UserStatsCallback() {
                @Override
                public void onSuccess(String playerName, int score, String rank) {
                    runOnUiThread(() -> {
                        if (tvPlayer1Score != null) {
                            tvPlayer1Score.setText("Score: " + score + " (" + rank + ")");
                        }
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        if (tvPlayer1Score != null) {
                            tvPlayer1Score.setText("Score: --");
                        }
                    });
                }
            });
        }
    }

    private void loadOpponentInfo(String username) {
        if (userStatsService != null && username != null) {
            userStatsService.getUserStatsByUsername(username, new UserStatsService.UserStatsCallback() {
                @Override
                public void onSuccess(String playerName, int score, String rank) {
                    runOnUiThread(() -> {
                        if (tvPlayer2Score != null) {
                            tvPlayer2Score.setText("Score: " + score + " (" + rank + ")");
                        }
                    });
                }

                @Override
                public void onError(String error) {
                    runOnUiThread(() -> {
                        if (tvPlayer2Score != null) {
                            tvPlayer2Score.setText("Score: --");
                        }
                    });
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (webSocket != null) {
            webSocket.close(1000, "Activity destroyed");
        }
        if (client != null) {
            client.dispatcher().executorService().shutdown();
        }
        Log.d(TAG, "OnlineGameActivity destroyed");
    }

    private String generateRandomId() {
        return String.valueOf((int) (Math.random() * 999));
    }

    private void sendStompConnect() {
        // Gửi STOMP CONNECT frame như stompClient.connect()
        String connectFrame = "CONNECT\n" +
                "accept-version:1.0,1.1,2.0\n" +
                "heart-beat:10000,10000\n" +
                "\n" +
                "\u0000";

        webSocket.send(connectFrame);
        Log.d(TAG, "Sent STOMP CONNECT frame");
    }

    private void subscribeToUserQueue() {
        // Subscribe như example: stompClient.subscribe('/user/queue/matchmaking', ...)
        String subscribeFrame = "SUBSCRIBE\n" +
                "id:matchmaking-sub\n" +
                "destination:/user/queue/matchmaking\n" +
                "\n" +
                "\u0000";

        webSocket.send(subscribeFrame);
        Log.d(TAG, "Subscribed to user matchmaking queue");
    }

    private void handleStompFrame(String frame) {
        try {
            String[] lines = frame.split("\n");
            if (lines.length < 1) return;

            String command = lines[0];
            Log.d(TAG, "STOMP Command: " + command);

            if ("CONNECTED".equals(command)) {
                Log.d(TAG, "STOMP connected successfully");
                isStompConnected = true;
                // Subscribe to user queue như example: stompClient.subscribe('/user/queue/matchmaking', ...)
                subscribeToUserQueue();
                // Start matchmaking
                startMatchmaking();
                return;
            }

            if ("MESSAGE".equals(command)) {
                // Parse STOMP MESSAGE frame
                String destination = "";
                String body = "";

                int bodyIndex = -1;
                for (int i = 1; i < lines.length; i++) {
                    if (lines[i].isEmpty()) {
                        bodyIndex = i + 1;
                        break;
                    }
                    if (lines[i].startsWith("destination:")) {
                        destination = lines[i].substring(12);
                    }
                }

                if (bodyIndex > 0 && bodyIndex < lines.length) {
                    body = lines[bodyIndex].replace("\u0000", "");
                }

                Log.d(TAG, "Message destination: " + destination);
                Log.d(TAG, "Message body: " + body);

                // Handle based on destination như examples
                if (destination.contains("/user/queue/matchmaking")) {
                    handleMatchmakingResponse(body);
                } else if (destination.contains("/topic/room/")) {
                    handleGameEvent(body);
                } else if (destination.contains("/user/queue/game-error")) {
                    handleGameError(body);
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error parsing STOMP frame", e);
        }
    }

    private void autoStartGame() {
        Log.d(TAG, "Auto-starting game - setting default values");

        // Set default game state
        gameActive = true;
        isMyTurn = true; // Default: first player goes first
        mySymbol = "X";
        opponentSymbol = "O";

        resetGame();
        updateGameStatus("Game đã bắt đầu! Lượt của bạn! (" + mySymbol + ")");

        Log.d(TAG, "Auto-start complete. Game active: " + gameActive + ", My turn: " + isMyTurn);
    }
}

