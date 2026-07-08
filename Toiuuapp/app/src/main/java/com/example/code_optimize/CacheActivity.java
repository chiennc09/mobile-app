package com.example.code_optimize;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class CacheActivity extends AppCompatActivity {

    private RecyclerView recyclerImages;
    private Switch switchCache;
    private TextView txtCacheInfo;

    private boolean useCache = true;
    private final List<Long> timesFromNetwork = new ArrayList<>();
    private final List<Long> timesFromCache = new ArrayList<>();

    // TODO: Thay các URL này bằng URL ảnh thật của bạn
    private final List<String> IMAGE_URLS = Arrays.asList(
            "https://images.pexels.com/photos/414612/pexels-photo-414612.jpeg",
            "https://images.pexels.com/photos/34950/pexels-photo.jpg",
            "https://images.pexels.com/photos/210186/pexels-photo-210186.jpeg",
            "https://images.pexels.com/photos/417173/pexels-photo-417173.jpeg",
            "https://images.pexels.com/photos/248797/pexels-photo-248797.jpeg"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cache);

        recyclerImages = findViewById(R.id.recyclerImages);
        switchCache = findViewById(R.id.switchCache);
        txtCacheInfo = findViewById(R.id.txtCacheInfo);

        recyclerImages.setLayoutManager(new LinearLayoutManager(this));

        switchCache.setOnCheckedChangeListener((buttonView, isChecked) -> {
            useCache = isChecked;
            resetStats();
            setupAdapter();
        });

        switchCache.setChecked(true); // mặc định bật cache
    }

    private void setupAdapter() {
        ImageListAdapter adapter = new ImageListAdapter(
                getLayoutInflater(),
                IMAGE_URLS,
                useCache,
                (loadTimeMs, fromCache) -> {
                    if (fromCache) {
                        timesFromCache.add(loadTimeMs);
                    } else {
                        timesFromNetwork.add(loadTimeMs);
                    }
                    updateInfo();
                }
        );
        recyclerImages.setAdapter(adapter);
    }

    private void resetStats() {
        timesFromCache.clear();
        timesFromNetwork.clear();
        txtCacheInfo.setText("Thống kê thời gian tải sẽ hiển thị ở đây.");
    }

    private void updateInfo() {
        double avgNet = average(timesFromNetwork);
        double avgCache = average(timesFromCache);

        String info = "Cache bật: " + useCache +
                "\nLượt tải từ NETWORK: " + timesFromNetwork.size() +
                " | Avg: " + String.format(Locale.US, "%.2f ms", avgNet) +
                "\nLượt tải từ CACHE: " + timesFromCache.size() +
                " | Avg: " + String.format(Locale.US, "%.2f ms", avgCache);

        txtCacheInfo.setText(info);
    }

    private double average(List<Long> list) {
        if (list.isEmpty()) return 0;
        long sum = 0;
        for (Long v : list) sum += v;
        return sum * 1.0 / list.size();
    }
}
