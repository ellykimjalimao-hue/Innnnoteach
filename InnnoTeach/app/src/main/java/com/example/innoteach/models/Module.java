package com.example.innoteach.models;

import java.io.Serializable;

public class Module implements Serializable {
    private String id;
    private String courseId;
    private String title;
    private String content;

    // Required no-arg constructor for Firebase
    public Module() {}

    public Module(String id, String courseId, String title, String content) {
        this.id = id;
        this.courseId = courseId;
        this.title = title;
        this.content = content;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
