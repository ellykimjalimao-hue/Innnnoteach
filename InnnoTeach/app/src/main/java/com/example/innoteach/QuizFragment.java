package com.example.innoteach;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.innoteach.data.DataManager;
import com.example.innoteach.databinding.FragmentQuizBinding;
import com.google.firebase.database.FirebaseDatabase;
import com.example.innoteach.models.Course;
import com.example.innoteach.models.Module;
import com.example.innoteach.models.Question;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executors;

public class QuizFragment extends Fragment {
    private FragmentQuizBinding binding;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private List<Question> quizQuestions = new ArrayList<>();
    private Course selectedCourse;
    private String initialCourseId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentQuizBinding.inflate(inflater, container, false);

        initialCourseId = null;
        if (getArguments() != null) {
            initialCourseId = getArguments().getString("courseId");
        }

        if (initialCourseId != null) {
            Course targetCourseInstance = null;
            for (Course c : DataManager.getInstance().getCourses()) {
                if (c.getId().equalsIgnoreCase(initialCourseId)) {
                    targetCourseInstance = c;
                    break;
                }
            }
            if (targetCourseInstance != null) {
                startQuizForCourse(targetCourseInstance);
            } else {
                showCourseSelection();
            }
        } else {
            showCourseSelection();
        }

        binding.btnCancelQuiz.setOnClickListener(v -> {
            selectedCourse = null;
            quizQuestions.clear();
            showCourseSelection();
        });

        binding.btnNext.setOnClickListener(v -> {
            int selectedId = binding.rgOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(requireContext(), "Please select an answer", Toast.LENGTH_SHORT).show();
                return;
            }

            RadioButton selected = binding.rgOptions.findViewById(selectedId);
            int chosenIndex = binding.rgOptions.indexOfChild(selected);
            
            if (chosenIndex == quizQuestions.get(currentQuestionIndex).getCorrectAnswerIndex()) {
                score++;
            }

            currentQuestionIndex++;
            if (currentQuestionIndex < quizQuestions.size()) {
                showQuestion();
            } else {
                saveResult();
                Toast.makeText(requireContext(), "🎉 Mock Assessment Completed!\nScore: " + score + "/" + quizQuestions.size(), Toast.LENGTH_LONG).show();
                showCourseSelection();
            }
        });

        return binding.getRoot();
    }

    private void showCourseSelection() {
        binding.layoutCourseSelection.setVisibility(View.VISIBLE);
        binding.layoutQuizContainer.setVisibility(View.GONE);
        binding.layoutTestCoursesContainer.removeAllViews();

        List<Course> courses = DataManager.getInstance().getCourses();
        if (courses.isEmpty()) {
            TextView emptyText = new TextView(requireContext());
            emptyText.setText("No courses available. Add courses in Admin panel!");
            emptyText.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.text_secondary));
            emptyText.setTextSize(14);
            binding.layoutTestCoursesContainer.addView(emptyText);
            return;
        }

        for (Course course : courses) {
            // Filter if we have an initialCourseId
            if (initialCourseId != null && !course.getId().equalsIgnoreCase(initialCourseId)) {
                continue;
            }

            // Material Card container
            MaterialCardView card = new MaterialCardView(requireContext());
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.setMargins(0, 0, 0, 16);
            card.setLayoutParams(cardParams);
            card.setRadius(dpToPx(16));
            card.setCardElevation(dpToPx(4));
            card.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.surface_card)));
            card.setStrokeColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.stroke_color));
            card.setStrokeWidth(dpToPx(1.5f));

            // Content Layout
            LinearLayout innerLayout = new LinearLayout(requireContext());
            innerLayout.setOrientation(LinearLayout.VERTICAL);
            innerLayout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

            // Title
            TextView tvTitle = new TextView(requireContext());
            tvTitle.setText(course.getTitle());
            tvTitle.setTextSize(17);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            tvTitle.setTextColor(getResources().getColor(R.color.text_primary));
            innerLayout.addView(tvTitle);

            // Description
            TextView tvDesc = new TextView(requireContext());
            tvDesc.setText(course.getDescription());
            tvDesc.setTextSize(13);
            tvDesc.setTextColor(getResources().getColor(R.color.text_secondary));
            LinearLayout.LayoutParams descParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            descParams.setMargins(0, 4, 0, 16);
            tvDesc.setLayoutParams(descParams);
            innerLayout.addView(tvDesc);

            // Action Button
            MaterialButton startBtn = new MaterialButton(requireContext());
            startBtn.setText("Start Practice Quiz");
            startBtn.setBackgroundTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.primary_accent)));
            startBtn.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.white));
            startBtn.setTextSize(13);
            startBtn.setAllCaps(false);
            startBtn.setCornerRadius(dpToPx(8));
            
            startBtn.setOnClickListener(v -> startQuizForCourse(course));
            innerLayout.addView(startBtn);

            card.addView(innerLayout);
            binding.layoutTestCoursesContainer.addView(card);
        }
    }

    private void startQuizForCourse(Course course) {
        // Collect all questions for this course
        List<Module> courseModules = DataManager.getInstance().getModulesByCourse(course.getId());
        List<Question> pool = new ArrayList<>();
        
        for (Module module : courseModules) {
            pool.addAll(DataManager.getInstance().getQuestionsByModule(module.getId()));
        }

        if (pool.isEmpty()) {
            Toast.makeText(requireContext(), "No assessment questions for " + course.getTitle() + " yet!", Toast.LENGTH_SHORT).show();
            return;
        }

        selectedCourse = course;
        currentQuestionIndex = 0;
        score = 0;

        // Shuffle and choose up to 50 questions
        Collections.shuffle(pool);
        quizQuestions = pool.subList(0, Math.min(50, pool.size()));

        binding.layoutCourseSelection.setVisibility(View.GONE);
        binding.layoutQuizContainer.setVisibility(View.VISIBLE);
        binding.tvQuizSubjectTitle.setText(course.getTitle() + " Quiz");

        showQuestion();
    }

    private void showQuestion() {
        if (quizQuestions.isEmpty() || currentQuestionIndex >= quizQuestions.size()) return;
        
        Question q = quizQuestions.get(currentQuestionIndex);
        binding.tvQuestion.setText((currentQuestionIndex + 1) + ". " + q.getText());
        
        // Hide image placeholder
        binding.imgQuestion.setVisibility(View.GONE);

        binding.rgOptions.removeAllViews();
        for (String opt : q.getOptions()) {
            RadioButton rb = new RadioButton(requireContext());
            rb.setText(opt);
            rb.setTextSize(14);
            rb.setTextColor(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.text_primary));
            rb.setButtonTintList(ColorStateList.valueOf(androidx.core.content.ContextCompat.getColor(requireContext(), R.color.primary_light)));
            
            RadioGroup.LayoutParams params = new RadioGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            params.setMargins(0, 8, 0, 8);
            rb.setLayoutParams(params);
            rb.setPadding(12, 12, 12, 12);
            
            binding.rgOptions.addView(rb);
        }
    }

    private void saveResult() {
        if (selectedCourse == null) return;
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        String testTitle = selectedCourse.getTitle() + " Assessment";
        String username = "student";
        if (DataManager.getInstance(requireContext()).getCurrentUser() != null) {
            username = DataManager.getInstance(requireContext()).getCurrentUser().getUsername();
        }
        final String finalUsername = username;
        
        Executors.newSingleThreadExecutor().execute(() -> {
            QuizResult qr = new QuizResult(finalUsername, testTitle, score, quizQuestions.size());
            ProgressEntity pe = new ProgressEntity(finalUsername, finalUsername + "_" + selectedCourse.getTitle() + " Mastery", 100);
            
            db.quizDao().insert(qr);
            db.progressDao().insert(pe);
            
            // Push to Firebase Realtime Database
            String sanitizedUser = DataManager.sanitizeEmailKey(finalUsername);
            String resultId = FirebaseDatabase.getInstance().getReference().child("quiz_results").child(sanitizedUser).push().getKey();
            if (resultId != null) {
                FirebaseDatabase.getInstance().getReference().child("quiz_results").child(sanitizedUser).child(resultId).setValue(qr);
            }
            FirebaseDatabase.getInstance().getReference().child("progress").child("mastery").child(sanitizedUser).child(DataManager.sanitizeEmailKey(pe.competency)).setValue(pe);
        });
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