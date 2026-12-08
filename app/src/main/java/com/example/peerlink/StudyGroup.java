package com.example.peerlink;

public class StudyGroup {
    private String title;
    private String category;
    private String members;
    private String schedule;

    public StudyGroup(String title, String category, String members, String schedule) {
        this.title = title;
        this.category = category;
        this.members = members;
        this.schedule = schedule;
    }

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getMembers() { return members; }
    public String getSchedule() { return schedule; }
}