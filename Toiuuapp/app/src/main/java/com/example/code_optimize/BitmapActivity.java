package com.example.code_optimize;

import androidx.appcompat.app.AppCompatActivity;

import android.app.ActivityManager;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Debug;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Locale;

public class BitmapActivity extends AppCompatActivity {

    private Button btnLoadFull, btnLoadSampled;
    private ImageView imgPreview;
    private TextView txtInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bitmap);

        btnLoadFull = findViewById(R.id.btnLoadFull);
        btnLoadSampled = findViewById(R.id.btnLoadSampled);
        imgPreview = findViewById(R.id.imgPreview);
        txtInfo = findViewById(R.id.txtBitmapInfo);

        btnLoadFull.setOnClickListener(v -> loadBitmap(false));
        btnLoadSampled.setOnClickListener(v -> loadBitmap(true));
    }

    private void loadBitmap(boolean sampled) {
        long memBefore = getAppMemoryInMB();

        long startMs = SystemClock.elapsedRealtime();

        Bitmap bitmap;
        if (!sampled) {
            bitmap = BitmapFactory.decodeResource(
                    getResources(),
                    R.drawable.img  // TODO: đổi đúng tên file của bạn
            );
        } else {
            bitmap = decodeSampledBitmapFromResource(
                    getResources(),
                    R.drawable.img, // TODO: đổi đúng tên file
                    800, 800
            );
        }

        long endMs = SystemClock.elapsedRealtime();
        long timeMs = endMs - startMs;

        long memAfter = getAppMemoryInMB();

        imgPreview.setImageBitmap(bitmap);

        int byteCount = bitmap.getByteCount();
        float mbBitmap = byteCount / (1024f * 1024f);

        String mode = sampled ? "DOWN-SAMPLED" : "FULL";
        String info = "Chế độ: " + mode +
                "\nKích thước bitmap: " + bitmap.getWidth() + " x " + bitmap.getHeight() +
                "\nDung lượng bitmap (ước tính): " + String.format(Locale.US, "%.2f MB", mbBitmap) +
                "\n\nRAM app TRƯỚC khi decode: " + memBefore + " MB" +
                "\nRAM app SAU khi decode: " + memAfter + " MB" +
                "\nChênh lệch RAM (xấp xỉ): " + (memAfter - memBefore) + " MB" +
                "\n\nThời gian decode: " + timeMs + " ms";

        txtInfo.setText(info);
    }

    private long getAppMemoryInMB() {
        ActivityManager am = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        int pid = android.os.Process.myPid();
        Debug.MemoryInfo[] memInfos = am.getProcessMemoryInfo(new int[]{pid});
        Debug.MemoryInfo memInfo = memInfos[0];
        return memInfo.getTotalPss() / 1024; // MB
    }

    // Hàm decodeSampled chuẩn cho bitmap
    public static Bitmap decodeSampledBitmapFromResource(Resources res, int resId,
                                                         int reqWidth, int reqHeight) {
        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(res, resId, options);

        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);

        options.inJustDecodeBounds = false;
        return BitmapFactory.decodeResource(res, resId, options);
    }

    public static int calculateInSampleSize(
            BitmapFactory.Options options, int reqWidth, int reqHeight) {

        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;

            while ((halfHeight / inSampleSize) >= reqHeight
                    && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }
}
