package com.example.innoteach;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.example.innoteach.data.DataManager;
import com.example.innoteach.data.OnlineReviewerLoader;
import com.example.innoteach.databinding.ActivityMainBinding;
import com.example.innoteach.models.User;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize dynamic DataManager instance
        DataManager.getInstance(this);
        User user = DataManager.getInstance().getCurrentUser();
        
        if (user == null) {
            // Force authentication if no active user session
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // Trigger dynamic online updates check
        OnlineReviewerLoader.loadOnlineReviewers(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment);
        if (navHostFragment != null) {
            NavigationUI.setupWithNavController(binding.bottomNavigation, navHostFragment.getNavController());
            
            // Manage dynamic Admin menu visibility based on user role
            boolean isAdmin = "admin".equalsIgnoreCase(user.getRole());
            binding.bottomNavigation.getMenu().findItem(R.id.adminFragment).setVisible(isAdmin);
        }
    }
}