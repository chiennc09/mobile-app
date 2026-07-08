package com.example.tictactoeapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.tictactoeapplication.LoginActivity;
import com.example.tictactoeapplication.MainActivity;
import com.example.tictactoeapplication.R;
import com.example.tictactoeapplication.services.AuthService;

public class WelcomeFragment extends Fragment {
    private AuthService authService;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_welcome, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize AuthService
        authService = new AuthService(requireContext());

        Button btnLogin = view.findViewById(R.id.button2);
        Button btnPlayNow = view.findViewById(R.id.button);

        btnLogin.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            startActivity(intent);
        });

        // Khi nhấn nút "Chơi Ngay"
        btnPlayNow.setOnClickListener(v -> {
            // SỬA: BỎ LOGIC ĐIỀU HƯỚNG CŨ. CHỈ GỌI PHƯƠNG THỨC KIỂM TRA ĐĂNG NHẬP Ở MAIN ACTIVITY.
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).handlePlayNowClick();
            }
        });

        // Gỡ bỏ phương thức checkAuthAndProceed() vì logic đã được chuyển sang MainActivity
        // (Nếu bạn vẫn giữ nó, nó sẽ không bao giờ được gọi và làm code bị dư thừa)
    }

    // Bỏ qua checkAuthAndProceed() cũ ở đây
}
