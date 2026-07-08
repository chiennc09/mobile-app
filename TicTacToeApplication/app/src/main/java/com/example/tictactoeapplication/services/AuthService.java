package com.example.tictactoeapplication.services;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import com.example.tictactoeapplication.models.AuthResponse;
import com.example.tictactoeapplication.models.LoginRequest;
import com.example.tictactoeapplication.models.RegisterRequest;
import com.example.tictactoeapplication.models.User;
import com.example.tictactoeapplication.utils.HttpUtils;
import com.example.tictactoeapplication.utils.NetworkConfig;

import org.json.JSONException;
import org.json.JSONObject;

public class AuthService {
    private static final String TAG = "AuthService";
    private static final String PREF_NAME = "auth_prefs";
    private static final String KEY_TOKEN = "auth_token";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_DISPLAY_NAME = "display_name";
    private static final String KEY_EMAIL = "email";

    private SharedPreferences sharedPreferences;
    private Context context;

    public AuthService(Context context) {
        this.context = context;
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public interface AuthCallback {
        void onSuccess(AuthResponse response);
        void onError(String error);
    }

    public void login(LoginRequest loginRequest, AuthCallback callback) {
        try {
            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("usernameOrEmail", loginRequest.getUsernameOrEmail());
            jsonRequest.put("password", loginRequest.getPassword());
            
            HttpUtils.post(NetworkConfig.LOGIN_ENDPOINT, jsonRequest, new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                
                // Debug: Log server response
                Log.d(TAG, "Server response: " + response);
                
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    
                    if (jsonResponse.getBoolean("success")) {
                        AuthResponse authResponse = parseAuthResponse(jsonResponse);
                        
                        // Validate parsed response
                        if (authResponse != null && authResponse.getUser() != null) {
                            // Save auth data
                            saveAuthData(authResponse);
                            callback.onSuccess(authResponse);
                        } else {
                            callback.onError("Lỗi xử lý dữ liệu người dùng");
                        }
                    } else {
                        String errorMessage = jsonResponse.optString("message", "Đăng nhập thất bại");
                        callback.onError(errorMessage);
                    }
                } catch (JSONException e) {
                    Log.e(TAG, "JSON parse error: " + e.getMessage());
                    callback.onError("Lỗi xử lý dữ liệu: " + e.getMessage());
                } catch (Exception e) {
                    Log.e(TAG, "Unexpected error: " + e.getMessage());
                    callback.onError("Lỗi không xác định: " + e.getMessage());
                }
            }

            @Override
            public void onError(String error) {
                callback.onError("Lỗi kết nối: " + error);
            }
        });
        } catch (JSONException e) {
            callback.onError("Lỗi tạo dữ liệu đăng nhập");
        }
    }

    public void register(RegisterRequest registerRequest, AuthCallback callback) {
        try {
            JSONObject jsonRequest = new JSONObject();
            jsonRequest.put("displayName", registerRequest.getDisplayName());
            jsonRequest.put("username", registerRequest.getUsername());
            jsonRequest.put("email", registerRequest.getEmail());
            jsonRequest.put("password", registerRequest.getPassword());
            
            HttpUtils.post(NetworkConfig.REGISTER_ENDPOINT, jsonRequest, new HttpUtils.HttpCallback() {
            @Override
            public void onSuccess(String response) {
                
                try {
                    JSONObject jsonResponse = new JSONObject(response);
                    
                    if (jsonResponse.getBoolean("success")) {
                        // Check if response includes token (auto-login after register)
                        if (jsonResponse.has("token") && jsonResponse.has("user")) {
                            AuthResponse authResponse = parseAuthResponse(jsonResponse);
                            if (authResponse != null && authResponse.getUser() != null) {
                                saveAuthData(authResponse);
                                callback.onSuccess(authResponse);
                            } else {
                                callback.onError("Lỗi xử lý dữ liệu sau đăng ký");
                            }
                        } else {
                            // Registration successful but no auto-login
                            AuthResponse response1 = new AuthResponse();
                            response1.setSuccess(true);
                            response1.setMessage(jsonResponse.optString("message", "Đăng ký thành công"));
                            callback.onSuccess(response1);
                        }
                    } else {
                        String errorMessage = jsonResponse.optString("message", "Đăng ký thất bại");
                        callback.onError(errorMessage);
                    }
                } catch (JSONException e) {
                    Log.e(TAG, "JSON parse error: " + e.getMessage());
                    callback.onError("Lỗi xử lý dữ liệu: " + e.getMessage());
                } catch (Exception e) {
                    Log.e(TAG, "Unexpected error: " + e.getMessage());
                    callback.onError("Lỗi không xác định: " + e.getMessage());
                }
            }

            @Override
            public void onError(String error) {
                callback.onError("Lỗi kết nối: " + error);
            }
        });
        } catch (JSONException e) {
            callback.onError("Lỗi tạo dữ liệu đăng ký");
        }
    }

    private AuthResponse parseAuthResponse(JSONObject jsonResponse) {
        try {
            Log.d(TAG, "Parsing auth response: " + jsonResponse.toString());
            
            AuthResponse authResponse = new AuthResponse();
            authResponse.setSuccess(jsonResponse.getBoolean("success"));
            authResponse.setMessage(jsonResponse.optString("message", ""));
            
            // Debug: Check all possible token field names
            String token = jsonResponse.optString("token", "");
            if (token.isEmpty()) {
                token = jsonResponse.optString("accessToken", "");
            }
            if (token.isEmpty()) {
                token = jsonResponse.optString("jwt", "");
            }
            if (token.isEmpty()) {
                token = jsonResponse.optString("authToken", "");
            }
            if (token.isEmpty() && jsonResponse.has("data")) {
                JSONObject data = jsonResponse.getJSONObject("data");
                token = data.optString("token", "");
                if (token.isEmpty()) {
                    token = data.optString("accessToken", "");
                }
            }
            
            Log.d(TAG, "Parsed token: " + token);
            authResponse.setToken(token);
            
            // Parse user object - check multiple possible field names
            JSONObject userJson = null;
            if (jsonResponse.has("user")) {
                userJson = jsonResponse.getJSONObject("user");
            } else if (jsonResponse.has("data")) {
                JSONObject data = jsonResponse.getJSONObject("data");
                if (data.has("user")) {
                    userJson = data.getJSONObject("user");
                } else {
                    // Maybe the user data is directly in data object
                    if (data.has("username") || data.has("email")) {
                        userJson = data;
                    }
                }
            } else if (jsonResponse.has("username") || jsonResponse.has("email")) {
                // User data might be at root level
                userJson = jsonResponse;
            }
            
            if (userJson != null) {
                User user = new User();
                
                // Handle different possible field names
                user.setId(userJson.optString("id", userJson.optString("_id", "")));
                user.setUsername(userJson.optString("username", ""));
                user.setDisplayName(userJson.optString("displayName", 
                    userJson.optString("display_name", userJson.optString("username", ""))));
                user.setEmail(userJson.optString("email", ""));
                
                // Validate required fields
                if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                    return null;
                }
                
                if (user.getDisplayName() == null || user.getDisplayName().trim().isEmpty()) {
                    user.setDisplayName(user.getUsername()); // Fallback to username
                }
                
                authResponse.setUser(user);
            } else {
                return null;
            }

            return authResponse;
        } catch (JSONException e) {
            return null;
        }
    }

    private void saveAuthData(AuthResponse response) {
        if (response == null || response.getUser() == null) {
            Log.e(TAG, "Cannot save null auth data");
            return;
        }
        
        // Debug: Check what we're trying to save
        Log.d(TAG, "Saving auth data - Token: " + response.getToken());
        Log.d(TAG, "Saving auth data - User: " + response.getUser().getUsername());
        Log.d(TAG, "Saving auth data - UserId: " + response.getUser().getId());
        
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_TOKEN, response.getToken());
        editor.putString(KEY_USER_ID, response.getUser().getId());
        editor.putString(KEY_USERNAME, response.getUser().getUsername());
        editor.putString(KEY_DISPLAY_NAME, response.getUser().getDisplayName());
        editor.putString(KEY_EMAIL, response.getUser().getEmail());
        boolean saved = editor.commit();
        
        // Debug: Check what was actually saved
        Log.d(TAG, "Auth data saved: " + saved + " for user: " + response.getUser().getUsername());
        Log.d(TAG, "Verification - Token from SharedPrefs: " + sharedPreferences.getString(KEY_TOKEN, "NULL"));
        Log.d(TAG, "Verification - IsLoggedIn: " + isLoggedIn());
    }

    public boolean isLoggedIn() {
        String token = sharedPreferences.getString(KEY_TOKEN, null);
        boolean loggedIn = token != null && !token.isEmpty();
        Log.d(TAG, "Is logged in: " + loggedIn);
        return loggedIn;
    }

    public String getToken() {
        return sharedPreferences.getString(KEY_TOKEN, null);
    }

    public User getCurrentUser() {
        if (!isLoggedIn()) {
            return null;
        }

        User user = new User();
        user.setId(sharedPreferences.getString(KEY_USER_ID, ""));
        user.setUsername(sharedPreferences.getString(KEY_USERNAME, ""));
        user.setDisplayName(sharedPreferences.getString(KEY_DISPLAY_NAME, ""));
        user.setEmail(sharedPreferences.getString(KEY_EMAIL, ""));
        
        return user;
    }

    public void logout() {
        Log.d(TAG, "Logging out user");
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
    }
    
    // Public method to save auth data (for test mode)
    public void saveAuthDataPublic(AuthResponse response) {
        saveAuthData(response);
    }
}