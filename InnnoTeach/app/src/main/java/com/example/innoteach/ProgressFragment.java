package com.example.innoteach;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.innoteach.databinding.FragmentProgressBinding;
import java.util.List;
import java.util.concurrent.Executors;

public class ProgressFragment extends Fragment {
    private FragmentProgressBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProgressBinding.inflate(inflater, container, false);

        loadProgress();

        return binding.getRoot();
    }

    private void loadProgress() {
        String username = "student";
        if (com.example.innoteach.data.DataManager.getInstance(requireContext()).getCurrentUser() != null) {
            username = com.example.innoteach.data.DataManager.getInstance(requireContext()).getCurrentUser().getUsername();
        }
        
        String sanitizedUser = com.example.innoteach.data.DataManager.sanitizeEmailKey(username);
        
        com.google.firebase.database.FirebaseDatabase.getInstance().getReference()
            .child("quiz_results").child(sanitizedUser)
            .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                @Override
                public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                    if (!isAdded()) return;
                    long latestTime = -1;
                    QuizResult latest = null;
                    for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                        QuizResult qr = child.getValue(QuizResult.class);
                        if (qr != null && qr.timestamp > latestTime) {
                            latestTime = qr.timestamp;
                            latest = qr;
                        }
                    }
                    
                    if (latest != null) {
                        binding.tvLastScore.setText("Latest Mock Score: " + latest.score + "/" + latest.total);
                    } else {
                        binding.tvLastScore.setText("No assessments yet");
                    }
                }

                @Override
                public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {
                    if (isAdded()) {
                        binding.tvLastScore.setText("Error loading assessments");
                    }
                }
            });
            
        com.google.firebase.database.FirebaseDatabase.getInstance().getReference()
            .child("progress").child("mastery").child(sanitizedUser)
            .addListenerForSingleValueEvent(new com.google.firebase.database.ValueEventListener() {
                @Override
                public void onDataChange(@NonNull com.google.firebase.database.DataSnapshot snapshot) {
                    if (!isAdded()) return;
                    int signsProgress = 0;
                    int motherboardProgress = 0;
                    
                    for (com.google.firebase.database.DataSnapshot child : snapshot.getChildren()) {
                        ProgressEntity pe = child.getValue(ProgressEntity.class);
                        if (pe != null) {
                            if (pe.competency.toLowerCase().contains("signs") || pe.competency.toLowerCase().contains("driving")) {
                                signsProgress = Math.max(signsProgress, pe.percentage);
                            } else if (pe.competency.toLowerCase().contains("css") || pe.competency.toLowerCase().contains("hardware")) {
                                motherboardProgress = Math.max(motherboardProgress, pe.percentage);
                            }
                        }
                    }
                    
                    binding.progressRoadSigns.setProgress(signsProgress);
                    binding.progressMotherboard.setProgress(motherboardProgress);
                }

                @Override
                public void onCancelled(@NonNull com.google.firebase.database.DatabaseError error) {}
            });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}