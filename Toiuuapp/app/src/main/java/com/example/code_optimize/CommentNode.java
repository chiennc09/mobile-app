package com.example.code_optimize;

import java.util.ArrayList;
import java.util.List;

public class CommentNode {
    private final String id;
    private final String content;
    private final List<CommentNode> replies = new ArrayList<>();

    public CommentNode(String id, String content) {
        this.id = id;
        this.content = content;
    }

    public void addReply(CommentNode child) {
        replies.add(child);
    }

    public List<CommentNode> getReplies() {
        return replies;
    }

    public String getId() {
        return id;
    }

    public String getContent() {
        return content;
    }
}

