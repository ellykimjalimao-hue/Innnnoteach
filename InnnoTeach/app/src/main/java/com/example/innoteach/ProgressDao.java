package com.example.innoteach;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import java.util.List;

@Dao
public interface ProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ProgressEntity progress);

    @Query("SELECT * FROM progress")
    List<ProgressEntity> getAllProgress();

    @Query("SELECT * FROM progress WHERE username = :username")
    List<ProgressEntity> getAllProgressByUsername(String username);
}