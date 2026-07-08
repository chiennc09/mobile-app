package com.example.tictactoeapplication.utils;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import com.example.tictactoeapplication.LoginActivity;
import com.example.tictactoeapplication.MainActivity;
import com.example.tictactoeapplication.models.AuthResponse;
import com.example.tictactoeapplication.models.LoginRequest;
import com.example.tictactoeapplication.models.User;
import com.example.tictactoeapplication.services.AuthService;

/**
 * Debug utilities for testing authentication flow
 */
public class AuthDebugUtils {
    private static final String TAG = "AuthDebugUtils";
    
    /**
     * Test login flow with mock success
     */
    public static void testLoginSuccess(Context context) {
        Log.d(TAG, "Testing login success flow");
        
        Toast.makeText(context, "🧪 Test Login Success", Toast.LENGTH_SHORT).show();
        
        // Mock successful response
        AuthResponse mockResponse = new AuthResponse();
        mockResponse.setSuccess(true);
        mockResponse.setMessage("Login successful");
        mockResponse.setToken("mock_token_12345");
        
        User mockUser = new User();
        mockUser.setId("1");
        mockUser.setUsername("testuser");
        mockUser.setDisplayName("Test User");
        mockUser.setEmail("test@example.com");
        mockResponse.setUser(mockUser);
        
        // Save mock auth data
        AuthService authService = new AuthService(context);
        // We would need to make saveAuthData public or create a test method
        
        String welcomeMessage = "✅ Đăng nhập thành công! Chào mừng " + mockUser.getDisplayName();
        Toast.makeText(context, welcomeMessage, Toast.LENGTH_SHORT).show();
        
        new android.os.Handler().postDelayed(() -> {
            Intent intent = new Intent(context, MainActivity.class);
            intent.putExtra("navigate_to", "pre_match");
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            Log.d(TAG, "Starting MainActivity with navigate_to=pre_match");
            context.startActivity(intent);
            
            if (context instanceof LoginActivity) {
                ((LoginActivity) context).finish();
            }
        }, 1500);
    }
    
    /**
     * Test navigation directly
     */
    public static void testDirectNavigation(Context context) {
        Log.d(TAG, "Testing direct navigation to pre_match");
        
        Toast.makeText(context, "🚀 Direct Navigation Test", Toast.LENGTH_SHORT).show();
        
        new android.os.Handler().postDelayed(() -> {
            Intent intent = new Intent(context, MainActivity.class);
            intent.putExtra("navigate_to", "pre_match");
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            Log.d(TAG, "Direct navigation - Starting MainActivity");
            context.startActivity(intent);
        }, 1000);
    }
    
    /**
     * Log network configuration
     */
    public static void logNetworkConfig() {
        Log.d(TAG, "=== Network Configuration ===");
        Log.d(TAG, "BASE_URL: " + NetworkConfig.BASE_URL);
        Log.d(TAG, "LOGIN_ENDPOINT: " + NetworkConfig.LOGIN_ENDPOINT);
        Log.d(TAG, "REGISTER_ENDPOINT: " + NetworkConfig.REGISTER_ENDPOINT);
        Log.d(TAG, "================================");
    }
}