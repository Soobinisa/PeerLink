package com.example.peerlink;

public class GroupMaterial {
    public final int id;
    public final int groupId;
    public final String title;
    public final String filePath;
    public final String type;
    public final long createdAt;

    public GroupMaterial(int id, int groupId, String title, String filePath, String type, long createdAt) {
        this.id = id;
        this.groupId = groupId;
        this.title = title;
        this.filePath = filePath;
        this.type = type;
        this.createdAt = createdAt;
    }
}