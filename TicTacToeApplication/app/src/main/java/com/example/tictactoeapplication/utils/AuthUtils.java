package com.example.tictactoeapplication.utils;

import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.example.tictactoeapplication.LoginActivity;
import com.example.tictactoeapplication.services.AuthService;

/**
 * Utility class để quản lý authentication checks và redirects
 */
public class AuthUtils {
    
    /**
     * Kiểm tra auth và redirect đến LoginActivity nếu cần
     * @param context Context của activity/fragment
     * @return true nếu user đã login, false nếu đã redirect đến login
     */
    public static boolean checkAuthAndRedirect(Context context) {
        AuthService authService = new AuthService(context);
        
        if (!authService.isLoggedIn()) {
            Toast.makeText(context, "❌ Bạn cần đăng nhập để truy cập chức năng này!", Toast.LENGTH_LONG).show();
            
            Intent intent = new Intent(context, LoginActivity.class);
            intent.putExtra("from_game_request", true);
            context.startActivity(intent);
            
            return false; // Không được phép truy cập
        }
        
        return true; // Đã login, cho phép truy cập
    }
    
    /**
     * Kiểm tra auth với thông báo tùy chỉnh
     * @param context Context của activity/fragment
     * @param customMessage Thông báo tùy chỉnh khi chưa login
     * @return true nếu user đã login, false nếu đã redirect đến login
     */
    public static boolean checkAuthAndRedirect(Context context, String customMessage) {
        AuthService authService = new AuthService(context);
        
        if (!authService.isLoggedIn()) {
            Toast.makeText(context, "❌ " + customMessage, Toast.LENGTH_LONG).show();
            
            Intent intent = new Intent(context, LoginActivity.class);
            intent.putExtra("from_game_request", true);
            context.startActivity(intent);
            
            return false;
        }
        
        return true;
    }
    
    /**
     * Lấy tên hiển thị của user hiện tại
     * @param context Context của activity/fragment
     * @return Tên user hoặc "Guest" nếu chưa login
     */
    public static String getCurrentUserDisplayName(Context context) {
        AuthService authService = new AuthService(context);
        
        if (authService.isLoggedIn() && authService.getCurrentUser() != null) {
            return authService.getCurrentUser().getDisplayName();
        }
        
        return "Guest";
    }
    
    /**
     * Kiểm tra xem user có đang login không
     * @param context Context của activity/fragment
     * @return true nếu user đã login
     */
    public static boolean isLoggedIn(Context context) {
        AuthService authService = new AuthService(context);
        return authService.isLoggedIn();
    }
}