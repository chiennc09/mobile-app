package com.example.tictactoeapplication.services;

import android.content.Context;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class UserStatsService {
//    private static final String BASE_URL = "http://10.0.2.2:8080/api";
    private static final String BASE_URL = "https://xo-backend-lz02.onrender.com/api";
    private RequestQueue requestQueue;
    private Context context;

    public UserStatsService(Context context) {
        this.context = context;
        this.requestQueue = Volley.newRequestQueue(context);
    }

    public interface UserStatsCallback {
        void onSuccess(String username, int score, String rank);
        void onError(String error);
    }

    // Model class cho Leaderboard item
    public static class LeaderboardItem {
        public String username;
        public int score;
        public String rankName;
        public int rank;
        public int gamesWon;
        public int gamesPlayed;
        public String winRate;

        public LeaderboardItem(String username, int score, String rankName, int rank, 
                             int gamesWon, int gamesPlayed, String winRate) {
            this.username = username;
            this.score = score;
            this.rankName = rankName;
            this.rank = rank;
            this.gamesWon = gamesWon;
            this.gamesPlayed = gamesPlayed;
            this.winRate = winRate;
        }
    }

    // Model class cho User Profile
    public static class UserProfile {
        public String username;
        public int score;
        public String rank;
        public int rankNumber; // Thêm field để lưu rank number
        public int gamesWon;
        public int gamesLost;
        public int gamesPlayed;
        public int currentStreak;
        public int bestStreak;
        public int nextRankRating;
        public String winRate;

        public UserProfile(String username, int score, String rank, int gamesWon, 
                         int gamesLost, int gamesPlayed, int currentStreak, 
                         int bestStreak, int nextRankRating) {
            this.username = username;
            this.score = score;
            this.rank = rank;
            this.gamesWon = gamesWon;
            this.gamesLost = gamesLost;
            this.gamesPlayed = gamesPlayed;
            this.currentStreak = currentStreak;
            this.bestStreak = bestStreak;
            this.nextRankRating = nextRankRating;
            // Tính win rate
            if (gamesPlayed > 0) {
                this.winRate = String.format("%.1f", (gamesWon * 100.0 / gamesPlayed));
            } else {
                this.winRate = "0.0";
            }
        }
    }

    public interface LeaderboardCallback {
        void onSuccess(List<LeaderboardItem> leaderboard);
        void onError(String error);
    }

    public interface UserProfileCallback {
        void onSuccess(UserProfile userProfile);
        void onError(String error);
    }

    public void getCurrentUserStats(UserStatsCallback callback) {
        AuthService authService = new AuthService(context);
        String token = authService.getToken();
        if (token == null) {
            callback.onError("Không có token đăng nhập");
            return;
        }

        String url = BASE_URL + "/statistics/my-profile";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject data = response.getJSONObject("data");
                        String username = data.getString("username");
                        int score = data.getInt("score");
                        String rank = data.getString("rank");

                        callback.onSuccess(username, score, rank);
                    } catch (Exception e) {
                        callback.onError("Lỗi parse dữ liệu: " + e.getMessage());
                    }
                },
                error -> callback.onError("Lỗi kết nối: " + error.getMessage())
        ) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers = new java.util.HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        requestQueue.add(request);
    }

    public void getUserStatsByUsername(String username, UserStatsCallback callback) {
        AuthService authService = new AuthService(context);
        String token = authService.getToken();
        if (token == null) {
            callback.onError("Không có token đăng nhập");
            return;
        }

        String url = BASE_URL + "/statistics/profile/" + username;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject data = response.getJSONObject("data");
                        String playerName = data.getString("username");
                        int score = data.getInt("score");
                        String rank = data.getString("rank");

                        callback.onSuccess(playerName, score, rank);
                    } catch (Exception e) {
                        callback.onError("Lỗi parse dữ liệu: " + e.getMessage());
                    }
                },
                error -> callback.onError("Lỗi kết nối: " + error.getMessage())
        ) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers = new java.util.HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        requestQueue.add(request);
    }

    public void getLeaderboard(LeaderboardCallback callback) {
        AuthService authService = new AuthService(context);
        String token = authService.getToken();
        if (token == null) {
            callback.onError("Không có token đăng nhập");
            return;
        }

        String url = BASE_URL + "/statistics/leaderboard?page=0&size=5";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject data = response.getJSONObject("data");
                        JSONArray leaderboardArray = data.getJSONArray("leaderboard");
                        
                        List<LeaderboardItem> leaderboard = new ArrayList<>();
                        for (int i = 0; i < leaderboardArray.length(); i++) {
                            JSONObject item = leaderboardArray.getJSONObject(i);
                            String username = item.getString("username");
                            int score = item.getInt("score");
                            String rankName = item.getString("rank_name");
                            int rank = item.getInt("rank");
                            int gamesWon = item.getInt("games_won");
                            int gamesPlayed = item.getInt("games_played");
                            String winRate = item.getString("win_rate");

                            leaderboard.add(new LeaderboardItem(username, score, rankName, 
                                                              rank, gamesWon, gamesPlayed, winRate));
                        }

                        callback.onSuccess(leaderboard);
                    } catch (Exception e) {
                        callback.onError("Lỗi parse dữ liệu: " + e.getMessage());
                    }
                },
                error -> callback.onError("Lỗi kết nối: " + error.getMessage())
        ) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers = new java.util.HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        requestQueue.add(request);
    }

    public void getMyProfile(UserProfileCallback callback) {
        AuthService authService = new AuthService(context);
        String token = authService.getToken();
        if (token == null) {
            callback.onError("Không có token đăng nhập");
            return;
        }

        String url = BASE_URL + "/statistics/my-profile";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject data = response.getJSONObject("data");
                        String username = data.getString("username"); // Lấy username từ response
                        int score = data.getInt("score");
                        int rankNumber = data.getInt("rank"); // Rank giờ là số
                        String rank = String.valueOf(rankNumber); // Convert to string for compatibility
                        int gamesWon = data.getInt("games_won");
                        int gamesLost = data.getInt("games_lost");
                        int gamesPlayed = data.getInt("games_played");
                        int currentStreak = data.getInt("current_streak");
                        int bestStreak = data.getInt("best_streak");
                        int nextRankRating = data.getInt("next_rank_rating");

                        UserProfile userProfile = new UserProfile(username, score, rank, 
                                                                gamesWon, gamesLost, gamesPlayed, 
                                                                currentStreak, bestStreak, nextRankRating);
                        // Set rank number for display
                        userProfile.rankNumber = rankNumber;

                        callback.onSuccess(userProfile);
                    } catch (Exception e) {
                        callback.onError("Lỗi parse dữ liệu: " + e.getMessage());
                    }
                },
                error -> callback.onError("Lỗi kết nối: " + error.getMessage())
        ) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers = new java.util.HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                headers.put("Content-Type", "application/json");
                return headers;
            }
        };

        requestQueue.add(request);
    }
}