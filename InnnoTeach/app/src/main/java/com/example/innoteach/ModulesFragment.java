package com.example.innoteach;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.example.innoteach.data.DataManager;
import com.example.innoteach.databinding.FragmentModulesBinding;
import com.example.innoteach.models.Course;
import com.example.innoteach.models.Module;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.button.MaterialButton;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.List;

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class ModulesFragment extends Fragment {
    private FragmentModulesBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentModulesBinding.inflate(inflater, container, false);
        
        String initialCourseId = null;
        if (getArguments() != null) {
            initialCourseId = getArguments().getString("courseId");
        }
        
        setupFirebaseProgressListener(initialCourseId);
        populateDynamicModules(initialCourseId);

        return binding.getRoot();
    }

    private void setupFirebaseProgressListener(String filterCourseId) {
        if (getContext() == null) return;
        SharedPreferences prefs = requireContext().getSharedPreferences("InnoTeachPrefs", Context.MODE_PRIVATE);
        String username = "student";
        if (DataManager.getInstance(requireContext()).getCurrentUser() != null) {
            username = DataManager.getInstance(requireContext()).getCurrentUser().getUsername();
        }
        final String activeUser = username;
        String sanitizedUser = DataManager.sanitizeEmailKey(activeUser);

        FirebaseDatabase.getInstance().getReference()
            .child("progress").child("chapters").child(sanitizedUser)
            .addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (!isAdded()) return;
                    boolean changed = false;
                    SharedPreferences.Editor editor = prefs.edit();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        String moduleId = child.getKey();
                        Boolean remoteVal = child.getValue(Boolean.class);
                        if (remoteVal != null) {
                            boolean localVal = prefs.getBoolean("completed_" + activeUser + "_" + moduleId, false);
                            if (remoteVal != localVal) {
                                editor.putBoolean("completed_" + activeUser + "_" + moduleId, remoteVal);
                                changed = true;
                            }
                        }
                    }
                    if (changed) {
                        editor.apply();
                        populateDynamicModules(filterCourseId);
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {}
            });
    }

    private void populateDynamicModules(String filterCourseId) {
        binding.layoutModulesContainer.removeAllViews();
        
        SharedPreferences prefs = requireContext().getSharedPreferences("InnoTeachPrefs", Context.MODE_PRIVATE);
        String username = "student";
        if (DataManager.getInstance(requireContext()).getCurrentUser() != null) {
            username = DataManager.getInstance(requireContext()).getCurrentUser().getUsername();
        }
        final String activeUser = username;

        List<Course> courseList = DataManager.getInstance(requireContext()).getCourses();
        for (Course course : courseList) {
            // Filter by course ID if provided
            if (filterCourseId != null && !course.getId().equalsIgnoreCase(filterCourseId)) {
                continue;
            }

            // Card layout
            MaterialCardView card = new MaterialCardView(requireContext());
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, 20);
            card.setLayoutParams(cardParams);
            card.setRadius(dpToPx(16));
            card.setCardElevation(dpToPx(4));
            card.setBackgroundTintList(android.content.res.ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.surface_card)));
            card.setStrokeColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.stroke_color));
            card.setStrokeWidth(dpToPx(1.5f));

            // Inner Linear Layout
            LinearLayout innerLayout = new LinearLayout(requireContext());
            innerLayout.setOrientation(LinearLayout.VERTICAL);
            innerLayout.setPadding(dpToPx(18), dpToPx(18), dpToPx(18), dpToPx(18));

            // Course Title
            TextView tvCourseTitle = new TextView(requireContext());
            tvCourseTitle.setText(course.getTitle());
            tvCourseTitle.setTextSize(18);
            tvCourseTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            tvCourseTitle.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.text_primary));
            innerLayout.addView(tvCourseTitle);

            // Course Description
            TextView tvCourseDesc = new TextView(requireContext());
            tvCourseDesc.setText(course.getDescription());
            tvCourseDesc.setTextSize(13);
            tvCourseDesc.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.text_secondary));
            LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            descParams.setMargins(0, 4, 0, 16);
            tvCourseDesc.setLayoutParams(descParams);
            innerLayout.addView(tvCourseDesc);

            // Calculate progress for this course
            List<Module> moduleList = DataManager.getInstance(requireContext()).getModulesByCourse(course.getId());
            int totalCount = moduleList.size();
            int completedCount = 0;
            for (Module m : moduleList) {
                if (prefs.getBoolean("completed_" + activeUser + "_" + m.getId(), false)) {
                    completedCount++;
                }
            }
            int progressPercent = totalCount > 0 ? (completedCount * 100 / totalCount) : 0;

            // Course Progress Header Layout
            LinearLayout progressHeader = new LinearLayout(requireContext());
            progressHeader.setOrientation(LinearLayout.HORIZONTAL);
            progressHeader.setGravity(android.view.Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams headerParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            headerParams.setMargins(0, 0, 0, 6);
            progressHeader.setLayoutParams(headerParams);

            TextView tvProgressTitle = new TextView(requireContext());
            tvProgressTitle.setText("Course Progress");
            tvProgressTitle.setTextSize(12);
            tvProgressTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            tvProgressTitle.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.text_secondary));
            progressHeader.addView(tvProgressTitle);

            View spacer = new View(requireContext());
            spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 0, 1f));
            progressHeader.addView(spacer);

            TextView tvProgressText = new TextView(requireContext());
            tvProgressText.setText(completedCount + " of " + totalCount + " studied (" + progressPercent + "%)");
            tvProgressText.setTextSize(11);
            tvProgressText.setTypeface(null, android.graphics.Typeface.BOLD);
            tvProgressText.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.success_color));
            progressHeader.addView(tvProgressText);

            innerLayout.addView(progressHeader);

            // Progress Indicator Bar
            LinearProgressIndicator progressIndicator = new LinearProgressIndicator(requireContext());
            LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dpToPx(6));
            progressParams.setMargins(0, 0, 0, 18);
            progressIndicator.setLayoutParams(progressParams);
            progressIndicator.setProgress(progressPercent);
            progressIndicator.setTrackCornerRadius(dpToPx(3));
            progressIndicator.setTrackColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.stroke_color));
            progressIndicator.setIndicatorColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.success_color));
            innerLayout.addView(progressIndicator);

            // Modules list section header
            TextView tvModulesHeader = new TextView(requireContext());
            tvModulesHeader.setText("Study Chapters:");
            tvModulesHeader.setTextSize(12);
            tvModulesHeader.setTypeface(null, android.graphics.Typeface.BOLD);
            tvModulesHeader.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.primary_light));
            tvModulesHeader.setPadding(0, 0, 0, 8);
            innerLayout.addView(tvModulesHeader);

            if (moduleList.isEmpty()) {
                TextView tvNoModules = new TextView(requireContext());
                tvNoModules.setText("No modules available for this course.");
                tvNoModules.setTextSize(13);
                tvNoModules.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.text_secondary));
                tvNoModules.setPadding(12, 4, 0, 4);
                innerLayout.addView(tvNoModules);
            } else {
                for (Module mod : moduleList) {
                    // Inflate custom module row
                    View rowView = getLayoutInflater().inflate(R.layout.item_module_row, innerLayout, false);
                    TextView tvModTitle = rowView.findViewById(R.id.tv_module_title);
                    TextView tvModIcon = rowView.findViewById(R.id.tv_module_icon);
                    TextView tvStatusText = rowView.findViewById(R.id.tv_status_badge);
                    MaterialCardView statusCard = rowView.findViewById(R.id.card_status_badge);

                    tvModTitle.setText(mod.getTitle());
                    
                    // Style emoji icons for variety
                    if (course.getId().equalsIgnoreCase("css")) {
                        tvModIcon.setText("💻");
                    } else if (course.getId().equalsIgnoreCase("fbs")) {
                        tvModIcon.setText("🍽️");
                    } else if (course.getId().equalsIgnoreCase("driving")) {
                        tvModIcon.setText("🚗");
                    } else {
                        tvModIcon.setText("📖");
                    }

                    // Set completion status styling
                    boolean isModCompleted = prefs.getBoolean("completed_" + activeUser + "_" + mod.getId(), false);
                    if (isModCompleted) {
                        tvStatusText.setText("Studied");
                        tvStatusText.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.white));
                        statusCard.setCardBackgroundColor(android.content.res.ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.success_color)));
                    } else {
                        tvStatusText.setText("Not Started");
                        tvStatusText.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.text_secondary));
                        statusCard.setCardBackgroundColor(android.content.res.ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.stroke_color)));
                    }

                    // Click handler
                    rowView.setOnClickListener(v -> showModuleDetails(mod));

                    innerLayout.addView(rowView);
                }
            }

            card.addView(innerLayout);
            binding.layoutModulesContainer.addView(card);
        }
    }

    private void showModuleDetails(Module mod) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_module_content, null);

        TextView tvDialogTitle = dialogView.findViewById(R.id.tv_dialog_title);
        TextView tvDialogSubtitle = dialogView.findViewById(R.id.tv_dialog_subtitle);
        TextView tvDialogContent = dialogView.findViewById(R.id.tv_dialog_content);
        TextView tvDialogEmoji = dialogView.findViewById(R.id.tv_dialog_header_emoji);
        MaterialButton btnClose = dialogView.findViewById(R.id.btn_dialog_close);
        MaterialButton btnMark = dialogView.findViewById(R.id.btn_dialog_mark_studied);

        tvDialogTitle.setText(mod.getTitle());

        // Get parent course details
        Course course = null;
        for (Course c : DataManager.getInstance(requireContext()).getCourses()) {
            if (c.getId().equalsIgnoreCase(mod.getCourseId())) {
                course = c;
                break;
            }
        }
        if (course != null) {
            tvDialogSubtitle.setText(course.getTitle());
            if (course.getId().equalsIgnoreCase("css")) {
                tvDialogEmoji.setText("💻");
            } else if (course.getId().equalsIgnoreCase("fbs")) {
                tvDialogEmoji.setText("🍽️");
            } else if (course.getId().equalsIgnoreCase("driving")) {
                tvDialogEmoji.setText("🚗");
            } else {
                tvDialogEmoji.setText("📖");
            }
        } else {
            tvDialogSubtitle.setText("Study Chapter");
            tvDialogEmoji.setText("📖");
        }

        tvDialogContent.setText(mod.getContent());

        // Read/Write active session preferences
        SharedPreferences prefs = requireContext().getSharedPreferences("InnoTeachPrefs", Context.MODE_PRIVATE);
        String username = "student";
        if (DataManager.getInstance(requireContext()).getCurrentUser() != null) {
            username = DataManager.getInstance(requireContext()).getCurrentUser().getUsername();
        }
        final String activeUser = username;
        final String prefKey = "completed_" + activeUser + "_" + mod.getId();

        boolean initiallyCompleted = prefs.getBoolean(prefKey, false);
        updateMarkButtonState(btnMark, initiallyCompleted);

        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnMark.setOnClickListener(v -> {
            boolean isCompleted = prefs.getBoolean(prefKey, false);
            boolean updatedVal = !isCompleted;
            prefs.edit().putBoolean(prefKey, updatedVal).apply();
            updateMarkButtonState(btnMark, updatedVal);
            
            // Push to Firebase Realtime Database
            String sanitizedUser = DataManager.sanitizeEmailKey(activeUser);
            FirebaseDatabase.getInstance().getReference()
                .child("progress").child("chapters").child(sanitizedUser)
                .child(mod.getId()).setValue(updatedVal);
            
            // Re-draw list view to reflect changes in real-time
            String courseId = null;
            if (getArguments() != null) {
                courseId = getArguments().getString("courseId");
            }
            populateDynamicModules(courseId);
        });

        dialog.show();
    }

    private void updateMarkButtonState(MaterialButton btn, boolean isCompleted) {
        if (isCompleted) {
            btn.setText("Studied ✅");
            btn.setBackgroundColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.success_color));
        } else {
            btn.setText("Mark as Studied");
            btn.setBackgroundColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.colorPrimary));
        }
    }

    private int dpToPx(float dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}