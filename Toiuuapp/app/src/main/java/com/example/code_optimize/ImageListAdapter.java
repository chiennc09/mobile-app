package com.example.code_optimize;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ImageListAdapter extends RecyclerView.Adapter<ImageListAdapter.ImageViewHolder> {

    public interface OnImageLoadListener {
        void onImageLoaded(long loadTimeMs, boolean fromCache);
    }

    private final List<String> imageUrls;
    private final boolean useCache;
    private final LayoutInflater inflater;
    private final ImageCache cache = ImageCache.getInstance();
    private final ExecutorService executor = Executors.newFixedThreadPool(4);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final OnImageLoadListener listener;

    public ImageListAdapter(LayoutInflater inflater,
                            List<String> imageUrls,
                            boolean useCache,
                            OnImageLoadListener listener) {
        this.inflater = inflater;
        this.imageUrls = imageUrls;
        this.useCache = useCache;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ImageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = inflater.inflate(R.layout.item_image, parent, false);
        return new ImageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ImageViewHolder holder, int position) {
        String url = imageUrls.get(position);
        holder.bind(url);
    }

    @Override
    public int getItemCount() {
        return imageUrls.size();
    }

    class ImageViewHolder extends RecyclerView.ViewHolder {

        ImageView imgItem;

        public ImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imgItem = itemView.findViewById(R.id.imgItem);
        }

        void bind(String url) {
            imgItem.setImageDrawable(null);

            long startMs = SystemClock.elapsedRealtime();

            if (useCache) {
                Bitmap cached = cache.get(url);
                if (cached != null) {
                    long endMs = SystemClock.elapsedRealtime();
                    long timeMs = endMs - startMs;
                    imgItem.setImageBitmap(cached);
                    if (listener != null) {
                        listener.onImageLoaded(timeMs, true);
                    }
                    return;
                }
            }

            executor.execute(() -> {
                Bitmap bmp = downloadBitmap(url);
                long endMs = SystemClock.elapsedRealtime();
                long timeMs = endMs - startMs;

                if (useCache && bmp != null) {
                    cache.put(url, bmp);
                }

                mainHandler.post(() -> {
                    if (bmp != null) {
                        imgItem.setImageBitmap(bmp);
                    }
                    if (listener != null) {
                        listener.onImageLoaded(timeMs, false);
                    }
                });
            });
        }
    }

    private Bitmap downloadBitmap(String src) {
        try {
            URL url = new URL(src);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(6000);
            connection.setReadTimeout(6000);
            connection.setDoInput(true);
            connection.connect();
            InputStream input = connection.getInputStream();
            return BitmapFactory.decodeStream(input);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
