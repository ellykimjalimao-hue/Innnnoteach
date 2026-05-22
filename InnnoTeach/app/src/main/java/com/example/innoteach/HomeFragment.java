package com.example.innoteach;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.innoteach.data.DataManager;
import com.example.innoteach.databinding.FragmentHomeBinding;
import com.example.innoteach.models.User;

public class HomeFragment extends Fragment {
    private FragmentHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);

        // Setup Toolbar Menu for Logout
        binding.toolbar.inflateMenu(R.menu.toolbar_home);
        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                DataManager.getInstance().logout();
                android.content.Intent intent = new android.content.Intent(requireContext(), LoginActivity.class);
                intent.setFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK | android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                return true;
            }
            return false;
        });

        // Display current authenticated user's name
        User user = DataManager.getInstance().getCurrentUser();
        if (user != null) {
            String userName = user.getUsername();
            // Clean up email to display name if username contains @
            if (userName.contains("@")) {
                userName = userName.split("@")[0];
            }
            // Capitalize first letter
            if (!userName.isEmpty()) {
                userName = userName.substring(0, 1).toUpperCase() + userName.substring(1);
            }
            binding.tvWelcome.setText("Welcome, " + userName + "! 👋");
        }

        // Setup Course Filtering
        binding.chipGroupCourses.setOnCheckedStateChangeListener((group, checkedIds) -> {
            int checkedId = checkedIds.isEmpty() ? R.id.chip_all : checkedIds.get(0);
            
            if (checkedId == R.id.chip_all) {
                binding.cardCss.setVisibility(View.VISIBLE);
                binding.cardFbs.setVisibility(View.VISIBLE);
                binding.cardDriving.setVisibility(View.VISIBLE);
            } else if (checkedId == R.id.chip_css) {
                binding.cardCss.setVisibility(View.VISIBLE);
                binding.cardFbs.setVisibility(View.GONE);
                binding.cardDriving.setVisibility(View.GONE);
            } else if (checkedId == R.id.chip_fbs) {
                binding.cardCss.setVisibility(View.GONE);
                binding.cardFbs.setVisibility(View.VISIBLE);
                binding.cardDriving.setVisibility(View.GONE);
            } else if (checkedId == R.id.chip_driving) {
                binding.cardCss.setVisibility(View.GONE);
                binding.cardFbs.setVisibility(View.GONE);
                binding.cardDriving.setVisibility(View.VISIBLE);
            }
        });

        // Setup button handlers
        binding.btnMockAssessment.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            int checkedId = binding.chipGroupCourses.getCheckedChipId();
            if (checkedId == R.id.chip_css) bundle.putString("courseId", "css");
            else if (checkedId == R.id.chip_fbs) bundle.putString("courseId", "fbs");
            else if (checkedId == R.id.chip_driving) bundle.putString("courseId", "driving");
            
            Navigation.findNavController(v).navigate(R.id.quizFragment, bundle);
        });
        
        binding.btnProgress.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            int checkedId = binding.chipGroupCourses.getCheckedChipId();
            if (checkedId == R.id.chip_css) bundle.putString("courseId", "css");
            else if (checkedId == R.id.chip_fbs) bundle.putString("courseId", "fbs");
            else if (checkedId == R.id.chip_driving) bundle.putString("courseId", "driving");
            
            Navigation.findNavController(v).navigate(R.id.progressFragment, bundle);
        });

        // Connect course start buttons to navigate to the Learn modules screen
        binding.btnCss.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("courseId", "css");
            Navigation.findNavController(v).navigate(R.id.modulesFragment, bundle);
        });
        
        binding.btnFbs.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("courseId", "fbs");
            Navigation.findNavController(v).navigate(R.id.modulesFragment, bundle);
        });
        
        binding.btnDriving.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("courseId", "driving");
            Navigation.findNavController(v).navigate(R.id.modulesFragment, bundle);
        });

        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}