package com.example.code_optimize;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    private Button btnCommentTraversal, btnBitmapOptimization, btnImageCache;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnCommentTraversal = findViewById(R.id.btnCommentTraversal);
        btnBitmapOptimization = findViewById(R.id.btnBitmapOptimization);
        btnImageCache = findViewById(R.id.btnImageCache);

        btnCommentTraversal.setOnClickListener(v ->
                startActivity(new Intent(this, CommentTraversalActivity.class)));

        btnBitmapOptimization.setOnClickListener(v ->
                startActivity(new Intent(this, BitmapActivity.class)));

        btnImageCache.setOnClickListener(v ->
                startActivity(new Intent(this, CacheActivity.class)));
    }
}
