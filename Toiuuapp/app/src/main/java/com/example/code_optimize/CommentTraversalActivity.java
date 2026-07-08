package com.example.code_optimize;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.os.SystemClock;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.util.Stack;

public class CommentTraversalActivity extends AppCompatActivity {

    private EditText edtDepth;
    private Button btnRunTraversal;
    private TextView txtResult;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_comment_traversal);

        edtDepth = findViewById(R.id.edtDepth);
        btnRunTraversal = findViewById(R.id.btnRunTraversal);
        txtResult = findViewById(R.id.txtTraversalResult);

        btnRunTraversal.setOnClickListener(v -> runExperiment());
    }

    private void runExperiment() {
        String s = edtDepth.getText().toString().trim();
        if (s.isEmpty()) {
            edtDepth.setError("Nhập depth trước");
            return;
        }
        int depth = Integer.parseInt(s);
        if (depth < 1) depth = 1;

        // 1. Tạo cây comment giả lập
        CommentNode root = buildCommentTree(depth, 3); // 3 reply mỗi node

        int totalNodes = countNodesRecursive(root);

        // 2. Duyệt bằng đệ quy
        long startRecMs = SystemClock.elapsedRealtime();
        int visitedRec = traverseRecursive(root);
        long endRecMs = SystemClock.elapsedRealtime();
        long timeRec = endRecMs - startRecMs;

        // 3. Duyệt bằng lặp (Stack)
        long startIterMs = SystemClock.elapsedRealtime();
        int visitedIter = traverseIterative(root);
        long endIterMs = SystemClock.elapsedRealtime();
        long timeIter = endIterMs - startIterMs;

        String result = "Depth = " + depth +
                "\nSố node trong cây: " + totalNodes +
                "\n\nĐệ quy:" +
                "\n - Số node duyệt: " + visitedRec +
                "\n - Thời gian: " + timeRec + " ms" +
                "\n\nVòng lặp (Stack):" +
                "\n - Số node duyệt: " + visitedIter +
                "\n - Thời gian: " + timeIter + " ms";

        txtResult.setText(result);
    }

    /**
     * Xây dựng cây comment đầy đủ: mỗi node có 'branchingFactor' reply,
     * chiều sâu = depth (root tính là level 1).
     */
    private CommentNode buildCommentTree(int depth, int branchingFactor) {
        CommentNode root = new CommentNode("root", "Root comment");
        buildChildren(root, depth - 1, branchingFactor, "C");
        return root;
    }

    private void buildChildren(CommentNode parent, int remainingDepth,
                               int branchingFactor, String prefix) {
        if (remainingDepth <= 0) return;
        for (int i = 0; i < branchingFactor; i++) {
            String id = prefix + "_" + remainingDepth + "_" + i;
            CommentNode child = new CommentNode(id, "Reply " + id);
            parent.addReply(child);
            buildChildren(child, remainingDepth - 1, branchingFactor, prefix);
        }
    }

    // Đệ quy duyệt cây, trả về số node đã duyệt
    private int traverseRecursive(CommentNode node) {
        int count = 1; // process(node)
        for (CommentNode child : node.getReplies()) {
            count += traverseRecursive(child);
        }
        return count;
    }

    // Duyệt cây dùng Stack (iterative)
    private int traverseIterative(CommentNode root) {
        Stack<CommentNode> stack = new Stack<>();
        stack.push(root);
        int count = 0;

        while (!stack.isEmpty()) {
            CommentNode node = stack.pop();
            count++; // process(node)
            // Đẩy children lên stack
            for (int i = node.getReplies().size() - 1; i >= 0; i--) {
                stack.push(node.getReplies().get(i));
            }
        }
        return count;
    }

    // Dùng riêng để đếm node cây (có thể dùng trong trình bày)
    private int countNodesRecursive(CommentNode node) {
        int c = 1;
        for (CommentNode child : node.getReplies()) {
            c += countNodesRecursive(child);
        }
        return c;
    }
}
