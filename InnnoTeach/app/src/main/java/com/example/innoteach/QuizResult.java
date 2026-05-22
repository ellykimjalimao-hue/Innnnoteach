package com.example.innoteach;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "quiz_results")
public class QuizResult {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String course;
    public int score;
    public int total;
    public long timestamp;
    public String username;

    public QuizResult() {}

    public QuizResult(String username, String course, int score, int total) {
        this.username = username;
        this.course = course;
        this.score = score;
        this.total = total;
        this.timestamp = System.currentTimeMillis();
    }
}