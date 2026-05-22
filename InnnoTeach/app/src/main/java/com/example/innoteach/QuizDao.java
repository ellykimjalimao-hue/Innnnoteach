package com.example.innoteach;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import java.util.List;

@Dao
public interface QuizDao {
    @Insert
    void insert(QuizResult result);

    @Query("SELECT * FROM quiz_results ORDER BY timestamp DESC")
    List<QuizResult> getAllResults();

    @Query("SELECT * FROM quiz_results WHERE username = :username ORDER BY timestamp DESC")
    List<QuizResult> getAllResultsByUsername(String username);
}