package com.example.fibodemo;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import java.math.BigInteger;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // View Components
    private EditText edtInputN;
    private TextView tvResult1, tvResult2, tvResult3, tvResult4, tvResult5, tvResult6, tvResult7;

    // Safety Limits
    private static final int RECURSIVE_SAFE_MAX = 42;   // Case 1, 2 rất chậm nếu > 42
    private static final int LONG_MAX_N = 92;           // Kiểu long chỉ chứa được đến F(92)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind Views
        edtInputN = findViewById(R.id.edtInputN);

        Button btn1 = findViewById(R.id.btnCase1);
        Button btn2 = findViewById(R.id.btnCase2);
        Button btn3 = findViewById(R.id.btnCase3);
        Button btn4 = findViewById(R.id.btnCase4);
        Button btn5 = findViewById(R.id.btnCase5);
        Button btn6 = findViewById(R.id.btnCase6);
        Button btn7 = findViewById(R.id.btnCase7);

        tvResult1 = findViewById(R.id.tvCase1Result);
        tvResult2 = findViewById(R.id.tvCase2Result);
        tvResult3 = findViewById(R.id.tvCase3Result);
        tvResult4 = findViewById(R.id.tvCase4Result);
        tvResult5 = findViewById(R.id.tvCase5Result);
        tvResult6 = findViewById(R.id.tvCase6Result);
        tvResult7 = findViewById(R.id.tvCase7Result);

        // Set Listeners
        btn1.setOnClickListener(v -> runCaseLong(1, tvResult1));
        btn2.setOnClickListener(v -> runCaseLong(2, tvResult2));
        btn3.setOnClickListener(v -> runCaseLong(3, tvResult3));
        btn4.setOnClickListener(v -> runCaseLong(4, tvResult4));

        btn5.setOnClickListener(v -> runCaseBigInt(5, tvResult5));
        btn6.setOnClickListener(v -> runCaseBigInt(6, tvResult6));
        btn7.setOnClickListener(v -> runCaseBigInt(7, tvResult7));
    }

    private int getInputN() {
        String text = edtInputN.getText().toString().trim();
        try {
            int n = Integer.parseInt(text);
            return Math.max(n, 0);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // Xử lý cho Case 1, 2, 3, 4 (Trả về Long)
    private void runCaseLong(int caseType, TextView tvResult) {
        final int n = getInputN();

        // Kiểm tra an toàn cho đệ quy (Case 1, 2)
        if ((caseType == 1 || caseType == 2) && n > RECURSIVE_SAFE_MAX) {
            tvResult.setText("N quá lớn! Với đệ quy, vui lòng nhập N <= " + RECURSIVE_SAFE_MAX);
            return;
        }
        // Kiểm tra tràn số Long (Case 3, 4)
        if (n > LONG_MAX_N) {
            tvResult.setText("N quá lớn cho kiểu Long (Max 92). Hãy dùng Case 5, 6, 7.");
            return;
        }

        tvResult.setText("Đang chạy...");
        new Thread(() -> {
            long start = System.nanoTime();
            long result = 0;

            switch (caseType) {
                case 1: result = FibonacciUtils.algo1_RecursiveBasic(n); break;
                case 2: result = FibonacciUtils.algo2_RecursiveWithLoop(n); break;
                case 3: result = FibonacciUtils.algo3_Iterative(n); break;
                case 4: result = FibonacciUtils.algo4_IterativeFaster(n); break;
            }

            long time = System.nanoTime() - start;
            showResult(tvResult, n, String.valueOf(result), time);
        }).start();
    }

    // Xử lý cho Case 5, 6, 7 (Trả về BigInteger)
    private void runCaseBigInt(int caseType, TextView tvResult) {
        final int n = getInputN();

        tvResult.setText("Đang tính toán BigInteger...");
        new Thread(() -> {
            long start = System.nanoTime();
            BigInteger result = BigInteger.ZERO;

            switch (caseType) {
                case 5: result = FibonacciUtils.algo5_IterativeBigInteger(n); break;
                case 6: result = FibonacciUtils.algo6_RecursiveFastDoubling(n); break;
                case 7: result = FibonacciUtils.algo7_RecursiveWithCache(n); break;
            }

            long time = System.nanoTime() - start;

            // Chỉ hiển thị số rút gọn nếu quá dài
            String resStr = result.toString();
            if (resStr.length() > 50) {
                resStr = resStr.substring(0, 20) + "..." + resStr.substring(resStr.length() - 10)
                        + " (" + resStr.length() + " chữ số)";
            }
            showResult(tvResult, n, resStr, time);
        }).start();
    }

    private void showResult(TextView tv, int n, String result, long timeNs) {
        runOnUiThread(() -> {
            double ms = timeNs / 1_000_000.0;
            tv.setText(String.format(Locale.US, "F(%d) = %s\nThời gian: %.4f ms", n, result, ms));
        });
    }
}