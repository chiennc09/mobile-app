package com.example.code_optimize;

import android.graphics.Bitmap;
import android.util.LruCache;

public class ImageCache {

    private static ImageCache instance;
    private final LruCache<String, Bitmap> memoryCache;

    private ImageCache() {
        final int maxMemoryKb = (int) (Runtime.getRuntime().maxMemory() / 1024);
        final int cacheSizeKb = maxMemoryKb / 8;

        memoryCache = new LruCache<String, Bitmap>(cacheSizeKb) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount() / 1024; // KB
            }
        };
    }

    public static synchronized ImageCache getInstance() {
        if (instance == null) {
            instance = new ImageCache();
        }
        return instance;
    }

    public Bitmap get(String key) {
        return memoryCache.get(key);
    }

    public void put(String key, Bitmap bitmap) {
        if (get(key) == null && bitmap != null) {
            memoryCache.put(key, bitmap);
        }
    }
}
