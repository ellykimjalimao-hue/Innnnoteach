package com.example.innoteach;

import androidx.annotation.NonNull;           // ← Add this import
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "progress")
public class ProgressEntity {

    @PrimaryKey
    @NonNull                                  // ← This was missing
    public String competency;

    public int percentage;
    public long lastUpdated;
    public String username;

    public ProgressEntity() {}

    public ProgressEntity(String username, String competency, int percentage) {
        this.username = username;
        this.competency = competency;
        this.percentage = percentage;
        this.lastUpdated = System.currentTimeMillis();
    }
}