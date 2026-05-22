package com.example.innoteach.models;

import java.io.Serializable;
import java.util.List;

public class Question implements Serializable {
    private String id;
    private String moduleId;
    private String text;
    private String imageUrl;
    private List<String> options;
    private int correctAnswerIndex;

    // Required no-arg constructor for Firebase
    public Question() {}

    public Question(String id, String moduleId, String text, String imageUrl, List<String> options, int correctAnswerIndex) {
        this.id = id;
        this.moduleId = moduleId;
        this.text = text;
        this.imageUrl = imageUrl;
        this.options = options;
        this.correctAnswerIndex = correctAnswerIndex;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getModuleId() { return moduleId; }
    public void setModuleId(String moduleId) { this.moduleId = moduleId; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public int getCorrectAnswerIndex() { return correctAnswerIndex; }
    public void setCorrectAnswerIndex(int correctAnswerIndex) { this.correctAnswerIndex = correctAnswerIndex; }
}
