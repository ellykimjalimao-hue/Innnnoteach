package com.example.innoteach;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.innoteach.data.DataManager;
import com.example.innoteach.models.Course;
import com.example.innoteach.models.Module;
import com.example.innoteach.models.Question;
import com.example.innoteach.models.User;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Collections;
import java.util.concurrent.Executors;

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

public class AdminFragment extends Fragment {

    // Tab Views
    private View scrollCurriculum;
    private View layoutStudentsTab;
    private View scrollAdminProfile;
    private TabLayout tabLayout;

    // Course fields
    private TextInputEditText etCourseTitle, etCourseId;
    private MaterialButton btnAddCourse;

    // Module fields
    private AutoCompleteTextView spinnerParentCourse;
    private TextInputEditText etModuleTitle, etModuleContent;
    private MaterialButton btnAddModule;

    // Question fields
    private AutoCompleteTextView spinnerParentModule;
    private TextInputEditText etQText;
    private TextInputEditText etQOpt1, etQOpt2, etQOpt3, etQOpt4;
    private AutoCompleteTextView spinnerCorrectOption;
    private MaterialButton btnAddQuestion;

    // Curriculum List container
    private LinearLayout layoutCurriculumList;

    // Students Directory
    private TextInputEditText etStudentSearch;
    private RecyclerView rvStudents;
    private StudentAdapter studentAdapter;
    private List<User> allStudentsList = new ArrayList<>();

    // Admin Profile Tab views
    private TextView tvProfileAvatarChar, tvProfileUsername, tvProfileRole;
    private TextView tvStatCourses, tvStatModules, tvStatQuestions, tvStatUsers;
    private TextInputEditText etAdminNewPassword;
    private MaterialButton btnAdminChangePassword, btnAdminRegisterNewAdmin;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin, container, false);

        // Bind basic controls
        scrollCurriculum = view.findViewById(R.id.scroll_curriculum);
        layoutStudentsTab = view.findViewById(R.id.layout_students_tab);
        scrollAdminProfile = view.findViewById(R.id.scroll_admin_profile);
        tabLayout = view.findViewById(R.id.tab_layout);

        // Bind Admin Profile Tab views
        tvProfileAvatarChar = view.findViewById(R.id.tv_admin_profile_avatar_char);
        tvProfileUsername = view.findViewById(R.id.tv_admin_profile_username);
        tvProfileRole = view.findViewById(R.id.tv_admin_profile_role);
        tvStatCourses = view.findViewById(R.id.tv_stat_courses);
        tvStatModules = view.findViewById(R.id.tv_stat_modules);
        tvStatQuestions = view.findViewById(R.id.tv_stat_questions);
        tvStatUsers = view.findViewById(R.id.tv_stat_users);
        etAdminNewPassword = view.findViewById(R.id.et_admin_new_password);
        btnAdminChangePassword = view.findViewById(R.id.btn_admin_change_password);
        btnAdminRegisterNewAdmin = view.findViewById(R.id.btn_admin_register_new_admin);

        btnAdminChangePassword.setOnClickListener(v -> handleChangePassword());
        btnAdminRegisterNewAdmin.setOnClickListener(v -> showRegisterAdminDialog());

        // Header Logout
        view.findViewById(R.id.btn_logout_admin).setOnClickListener(v -> handleLogout());

        // Setup Tabs
        tabLayout.addTab(tabLayout.newTab().setText("Curriculum"));
        tabLayout.addTab(tabLayout.newTab().setText("Students"));
        tabLayout.addTab(tabLayout.newTab().setText("Profile"));
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                if (tab.getPosition() == 0) {
                    scrollCurriculum.setVisibility(View.VISIBLE);
                    layoutStudentsTab.setVisibility(View.GONE);
                    scrollAdminProfile.setVisibility(View.GONE);
                    refreshCurriculumViews();
                } else if (tab.getPosition() == 1) {
                    scrollCurriculum.setVisibility(View.GONE);
                    layoutStudentsTab.setVisibility(View.VISIBLE);
                    scrollAdminProfile.setVisibility(View.GONE);
                    refreshStudentViews();
                } else if (tab.getPosition() == 2) {
                    scrollCurriculum.setVisibility(View.GONE);
                    layoutStudentsTab.setVisibility(View.GONE);
                    scrollAdminProfile.setVisibility(View.VISIBLE);
                    refreshAdminProfileViews();
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        // 1. Course Registration Setup
        etCourseTitle = view.findViewById(R.id.et_course_title);
        etCourseId = view.findViewById(R.id.et_course_id);
        btnAddCourse = view.findViewById(R.id.btn_add_course);
        btnAddCourse.setOnClickListener(v -> saveCourse());

        // 2. Module Registration Setup
        spinnerParentCourse = view.findViewById(R.id.spinner_parent_course);
        etModuleTitle = view.findViewById(R.id.et_module_title);
        etModuleContent = view.findViewById(R.id.et_module_content);
        btnAddModule = view.findViewById(R.id.btn_add_module);
        btnAddModule.setOnClickListener(v -> saveModule());

        // 3. Question Registration Setup
        spinnerParentModule = view.findViewById(R.id.spinner_parent_module);
        etQText = view.findViewById(R.id.et_q_text);
        etQOpt1 = view.findViewById(R.id.et_q_opt1);
        etQOpt2 = view.findViewById(R.id.et_q_opt2);
        etQOpt3 = view.findViewById(R.id.et_q_opt3);
        etQOpt4 = view.findViewById(R.id.et_q_opt4);
        spinnerCorrectOption = view.findViewById(R.id.spinner_correct_option);
        btnAddQuestion = view.findViewById(R.id.btn_add_question);
        btnAddQuestion.setOnClickListener(v -> saveQuestion());

        // 4. Curriculum List Setup
        layoutCurriculumList = view.findViewById(R.id.layout_curriculum_list);

        // 5. Student List Search Setup
        etStudentSearch = view.findViewById(R.id.et_student_search);
        rvStudents = view.findViewById(R.id.rv_students);
        rvStudents.setLayoutManager(new LinearLayoutManager(getContext()));
        studentAdapter = new StudentAdapter(new ArrayList<>(), this::showStudentDetailsDialog);
        rvStudents.setAdapter(studentAdapter);

        etStudentSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterStudents(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Load all menus and trees
        refreshCurriculumViews();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshCurriculumViews();
        refreshStudentViews();
        if (tabLayout != null && tabLayout.getSelectedTabPosition() == 2) {
            refreshAdminProfileViews();
        }
    }

    private void handleLogout() {
        DataManager.getInstance(requireContext()).logout();
        Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    // Refresh curriculum tab dropdowns and visual list
    private void refreshCurriculumViews() {
        DataManager dm = DataManager.getInstance(requireContext());
        List<Course> courses = dm.getCourses();
        
        // 1. Update Course Selector Dropdown
        List<String> courseStrings = new ArrayList<>();
        for (Course c : courses) {
            courseStrings.add(c.getTitle() + " (" + c.getId() + ")");
        }
        ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, courseStrings);
        spinnerParentCourse.setAdapter(courseAdapter);

        // 2. Update Module Selector Dropdown
        List<String> moduleStrings = new ArrayList<>();
        for (Course c : courses) {
            List<Module> mods = dm.getModulesByCourse(c.getId());
            for (Module m : mods) {
                moduleStrings.add(m.getTitle() + " (" + m.getId() + ")");
            }
        }
        ArrayAdapter<String> moduleAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, moduleStrings);
        spinnerParentModule.setAdapter(moduleAdapter);

        // 3. Update Correct Option Dropdown
        List<String> correctOptions = Arrays.asList("Option 1", "Option 2", "Option 3", "Option 4");
        ArrayAdapter<String> correctAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_dropdown_item_1line, correctOptions);
        spinnerCorrectOption.setAdapter(correctAdapter);

        // 4. Render the interactive curriculum tree
        renderCurriculumTree();
    }

    // Render tree representation of courses -> modules -> questions
    private void renderCurriculumTree() {
        layoutCurriculumList.removeAllViews();
        DataManager dm = DataManager.getInstance(requireContext());
        List<Course> courses = dm.getCourses();

        if (courses.isEmpty()) {
            TextView emptyText = new TextView(getContext());
            emptyText.setText("No courses active. Use the forms above to start populating!");
            emptyText.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            emptyText.setTextSize(14);
            emptyText.setPadding(8, 8, 8, 8);
            layoutCurriculumList.addView(emptyText);
            return;
        }

        for (Course course : courses) {
            // Course Row Layout
            LinearLayout courseLayout = new LinearLayout(getContext());
            courseLayout.setOrientation(LinearLayout.HORIZONTAL);
            courseLayout.setPadding(0, 8, 0, 8);
            courseLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

            // Title
            TextView tvCourseTitle = new TextView(getContext());
            tvCourseTitle.setText("📁 " + course.getTitle() + " (" + course.getId() + ")");
            tvCourseTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            tvCourseTitle.setTextSize(16);
            tvCourseTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            tvCourseTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            courseLayout.addView(tvCourseTitle);

            // Edit Button
            ImageView btnEditCourse = new ImageView(getContext());
            btnEditCourse.setImageResource(android.R.drawable.ic_menu_edit);
            btnEditCourse.setColorFilter(ContextCompat.getColor(requireContext(), R.color.primary_accent));
            btnEditCourse.setPadding(8, 8, 8, 8);
            btnEditCourse.setOnClickListener(v -> showEditCourseDialog(course));
            courseLayout.addView(btnEditCourse);

            // Delete Button
            ImageView btnDeleteCourse = new ImageView(getContext());
            btnDeleteCourse.setImageResource(android.R.drawable.ic_menu_delete);
            btnDeleteCourse.setColorFilter(ContextCompat.getColor(requireContext(), R.color.danger_color));
            btnDeleteCourse.setPadding(8, 8, 8, 8);
            btnDeleteCourse.setOnClickListener(v -> {
                new AlertDialog.Builder(getContext())
                        .setTitle("Delete Course?")
                        .setMessage("Are you sure you want to delete '" + course.getTitle() + "'? This will remove all child modules and questions permanently.")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            dm.deleteCourse(course.getId());
                            Toast.makeText(getContext(), "Course deleted", Toast.LENGTH_SHORT).show();
                            refreshCurriculumViews();
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
            courseLayout.addView(btnDeleteCourse);
            layoutCurriculumList.addView(courseLayout);

            // Indented Modules Layout
            LinearLayout modulesContainer = new LinearLayout(getContext());
            modulesContainer.setOrientation(LinearLayout.VERTICAL);
            modulesContainer.setPadding(24, 0, 0, 0); // Indent
            layoutCurriculumList.addView(modulesContainer);

            List<Module> modules = dm.getModulesByCourse(course.getId());
            for (Module m : modules) {
                // Module Row Layout
                LinearLayout moduleLayout = new LinearLayout(getContext());
                moduleLayout.setOrientation(LinearLayout.HORIZONTAL);
                moduleLayout.setPadding(0, 6, 0, 6);
                moduleLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

                TextView tvModuleTitle = new TextView(getContext());
                tvModuleTitle.setText("📘 " + m.getTitle());
                tvModuleTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
                tvModuleTitle.setTextSize(14);
                tvModuleTitle.setTypeface(null, android.graphics.Typeface.BOLD);
                tvModuleTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                moduleLayout.addView(tvModuleTitle);

                ImageView btnEditModule = new ImageView(getContext());
                btnEditModule.setImageResource(android.R.drawable.ic_menu_edit);
                btnEditModule.setColorFilter(ContextCompat.getColor(requireContext(), R.color.primary_accent));
                btnEditModule.setPadding(6, 6, 6, 6);
                btnEditModule.setOnClickListener(v -> showEditModuleDialog(m));
                moduleLayout.addView(btnEditModule);

                ImageView btnDeleteModule = new ImageView(getContext());
                btnDeleteModule.setImageResource(android.R.drawable.ic_menu_delete);
                btnDeleteModule.setColorFilter(ContextCompat.getColor(requireContext(), R.color.danger_color));
                btnDeleteModule.setPadding(6, 6, 6, 6);
                btnDeleteModule.setOnClickListener(v -> {
                    new AlertDialog.Builder(getContext())
                            .setTitle("Delete Module?")
                            .setMessage("Are you sure you want to delete '" + m.getTitle() + "'? This removes all quiz questions inside it.")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                dm.deleteModule(m.getId());
                                Toast.makeText(getContext(), "Module deleted", Toast.LENGTH_SHORT).show();
                                refreshCurriculumViews();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });
                moduleLayout.addView(btnDeleteModule);
                modulesContainer.addView(moduleLayout);

                // Indented Questions Layout
                LinearLayout questionsContainer = new LinearLayout(getContext());
                questionsContainer.setOrientation(LinearLayout.VERTICAL);
                questionsContainer.setPadding(24, 0, 0, 0);
                modulesContainer.addView(questionsContainer);

                List<Question> questions = dm.getQuestionsByModule(m.getId());
                for (Question q : questions) {
                    LinearLayout questionLayout = new LinearLayout(getContext());
                    questionLayout.setOrientation(LinearLayout.HORIZONTAL);
                    questionLayout.setPadding(0, 4, 0, 4);
                    questionLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);

                    TextView tvQuestionText = new TextView(getContext());
                    tvQuestionText.setText("❓ " + q.getText());
                    tvQuestionText.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
                    tvQuestionText.setTextSize(13);
                    tvQuestionText.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                    questionLayout.addView(tvQuestionText);

                    ImageView btnEditQuestion = new ImageView(getContext());
                    btnEditQuestion.setImageResource(android.R.drawable.ic_menu_edit);
                    btnEditQuestion.setColorFilter(ContextCompat.getColor(requireContext(), R.color.primary_accent));
                    btnEditQuestion.setPadding(4, 4, 4, 4);
                    btnEditQuestion.setOnClickListener(v -> showEditQuestionDialog(q));
                    questionLayout.addView(btnEditQuestion);

                    ImageView btnDeleteQuestion = new ImageView(getContext());
                    btnDeleteQuestion.setImageResource(android.R.drawable.ic_menu_delete);
                    btnDeleteQuestion.setColorFilter(ContextCompat.getColor(requireContext(), R.color.danger_color));
                    btnDeleteQuestion.setPadding(4, 4, 4, 4);
                    btnDeleteQuestion.setOnClickListener(v -> {
                        dm.deleteQuestion(q.getId());
                        Toast.makeText(getContext(), "Question deleted", Toast.LENGTH_SHORT).show();
                        refreshCurriculumViews();
                    });
                    questionLayout.addView(btnDeleteQuestion);
                    questionsContainer.addView(questionLayout);
                }
            }

            // Separator line
            View divider = new View(getContext());
            LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
            dividerParams.setMargins(0, 8, 0, 8);
            divider.setLayoutParams(dividerParams);
            divider.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.stroke_color));
            layoutCurriculumList.addView(divider);
        }
    }

    private void saveCourse() {
        String title = etCourseTitle.getText().toString().trim();
        String id = etCourseId.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(id)) {
            Toast.makeText(getContext(), "Please fill all course fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Clean ID
        id = id.replaceAll("[^a-zA-Z0-9_]", "").toLowerCase();

        Course newCourse = new Course(id, title, "Custom curriculum course added via console", android.R.drawable.ic_menu_today);
        DataManager.getInstance(requireContext()).addCourse(newCourse);

        etCourseTitle.setText("");
        etCourseId.setText("");
        Toast.makeText(getContext(), "Course registered!", Toast.LENGTH_SHORT).show();
        refreshCurriculumViews();
    }

    private void saveModule() {
        String selectedCourseText = spinnerParentCourse.getText().toString();
        String title = etModuleTitle.getText().toString().trim();
        String content = etModuleContent.getText().toString().trim();

        if (TextUtils.isEmpty(selectedCourseText) || TextUtils.isEmpty(title) || TextUtils.isEmpty(content)) {
            Toast.makeText(getContext(), "Please fill all module fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Extract Course ID from "(id)"
        String parentId = parseIdFromSpinner(selectedCourseText);
        if (TextUtils.isEmpty(parentId)) {
            Toast.makeText(getContext(), "Invalid course selected", Toast.LENGTH_SHORT).show();
            return;
        }

        String moduleId = parentId + "_m" + (System.currentTimeMillis() % 1000);
        Module newModule = new Module(moduleId, parentId, title, content);
        DataManager.getInstance(requireContext()).addModule(newModule);

        spinnerParentCourse.setText("");
        etModuleTitle.setText("");
        etModuleContent.setText("");
        Toast.makeText(getContext(), "Module registered!", Toast.LENGTH_SHORT).show();
        refreshCurriculumViews();
    }

    private void saveQuestion() {
        String selectedModuleText = spinnerParentModule.getText().toString();
        String text = etQText.getText().toString().trim();
        String opt1 = etQOpt1.getText().toString().trim();
        String opt2 = etQOpt2.getText().toString().trim();
        String opt3 = etQOpt3.getText().toString().trim();
        String opt4 = etQOpt4.getText().toString().trim();
        String selectedCorrectOption = spinnerCorrectOption.getText().toString();

        if (TextUtils.isEmpty(selectedModuleText) || TextUtils.isEmpty(text) ||
                TextUtils.isEmpty(opt1) || TextUtils.isEmpty(opt2) ||
                TextUtils.isEmpty(opt3) || TextUtils.isEmpty(opt4) ||
                TextUtils.isEmpty(selectedCorrectOption)) {
            Toast.makeText(getContext(), "Please fill all question fields and options", Toast.LENGTH_SHORT).show();
            return;
        }

        String moduleId = parseIdFromSpinner(selectedModuleText);
        if (TextUtils.isEmpty(moduleId)) {
            Toast.makeText(getContext(), "Invalid module selected", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> options = Arrays.asList(opt1, opt2, opt3, opt4);
        int correctIndex = 0;
        if (selectedCorrectOption.contains("2")) correctIndex = 1;
        else if (selectedCorrectOption.contains("3")) correctIndex = 2;
        else if (selectedCorrectOption.contains("4")) correctIndex = 3;

        String questionId = moduleId + "_q" + (System.currentTimeMillis() % 1000);
        Question newQuestion = new Question(questionId, moduleId, text, null, options, correctIndex);
        DataManager.getInstance(requireContext()).addQuestion(newQuestion);

        spinnerParentModule.setText("");
        etQText.setText("");
        etQOpt1.setText("");
        etQOpt2.setText("");
        etQOpt3.setText("");
        etQOpt4.setText("");
        spinnerCorrectOption.setText("");
        Toast.makeText(getContext(), "Question registered!", Toast.LENGTH_SHORT).show();
        refreshCurriculumViews();
    }

    private String parseIdFromSpinner(String spinnerStr) {
        int startIndex = spinnerStr.lastIndexOf("(");
        int endIndex = spinnerStr.lastIndexOf(")");
        if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
            return spinnerStr.substring(startIndex + 1, endIndex).trim();
        }
        return "";
    }

    // Refresh students directory list
    private void refreshStudentViews() {
        DataManager dm = DataManager.getInstance(requireContext());
        List<User> students = dm.getAllUsers(); // load all users to show admins & students
        
        allStudentsList.clear();
        allStudentsList.addAll(students);
        
        studentAdapter.updateList(allStudentsList);
    }

    private void filterStudents(String query) {
        if (TextUtils.isEmpty(query)) {
            studentAdapter.updateList(allStudentsList);
            return;
        }
        List<User> filtered = new ArrayList<>();
        for (User u : allStudentsList) {
            if (u.getUsername().toLowerCase().contains(query.toLowerCase()) || 
                u.getRole().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(u);
            }
        }
        studentAdapter.updateList(filtered);
    }

    // Displays student stats, promotion/demotion toggles, and deletion options
    private void showStudentDetailsDialog(User user) {
        Dialog dialog = new Dialog(requireContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_student_details);
        
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvUsername = dialog.findViewById(R.id.tv_dialog_username);
        TextView tvRole = dialog.findViewById(R.id.tv_dialog_role);
        TextView tvDialogTitle = dialog.findViewById(R.id.dialog_title);
        LinearLayout layoutHistory = dialog.findViewById(R.id.layout_dialog_quiz_history);
        MaterialButton btnToggleRole = dialog.findViewById(R.id.btn_dialog_toggle_role);
        MaterialButton btnDelete = dialog.findViewById(R.id.btn_dialog_delete_user);
        MaterialButton btnClose = dialog.findViewById(R.id.btn_dialog_close);

        if (tvDialogTitle != null) {
            if ("admin".equalsIgnoreCase(user.getRole())) {
                tvDialogTitle.setText("👤 Admin Profile");
            } else {
                tvDialogTitle.setText("👤 Student Profile");
            }
        }

        tvUsername.setText(user.getUsername());
        tvRole.setText("Role: " + user.getRole().toUpperCase());

        // Check if admin is modifying their own account
        User currentUser = DataManager.getInstance(requireContext()).getCurrentUser();
        boolean isSelf = currentUser != null && currentUser.getUsername().equalsIgnoreCase(user.getUsername());
        if (isSelf) {
            btnToggleRole.setEnabled(false);
            btnDelete.setEnabled(false);
            btnToggleRole.setAlpha(0.5f);
            btnDelete.setAlpha(0.5f);
        }

        // Show role change button to allow promoting/demoting users
        btnToggleRole.setVisibility(View.VISIBLE);

        // Configure role change button text
        if ("admin".equalsIgnoreCase(user.getRole())) {
            btnToggleRole.setText("DEMOTE TO STUDENT");
        } else {
            btnToggleRole.setText("PROMOTE TO ADMIN");
        }

        // Fetch Room assessment results and competency progress
        AppDatabase db = AppDatabase.getDatabase(requireContext());
        String sanitizedUser = DataManager.sanitizeEmailKey(user.getUsername());

        FirebaseDatabase.getInstance().getReference().child("progress").child("mastery").child(sanitizedUser)
            .addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot masterySnapshot) {
                    List<ProgressEntity> progressList = new ArrayList<>();
                    for (DataSnapshot child : masterySnapshot.getChildren()) {
                        ProgressEntity pe = child.getValue(ProgressEntity.class);
                        if (pe != null) {
                            progressList.add(pe);
                        }
                    }

                    FirebaseDatabase.getInstance().getReference().child("quiz_results").child(sanitizedUser)
                        .addListenerForSingleValueEvent(new ValueEventListener() {
                            @Override
                            public void onDataChange(@NonNull DataSnapshot resultsSnapshot) {
                                List<QuizResult> results = new ArrayList<>();
                                for (DataSnapshot child : resultsSnapshot.getChildren()) {
                                    QuizResult qr = child.getValue(QuizResult.class);
                                    if (qr != null) {
                                        results.add(qr);
                                    }
                                }

                                Collections.sort(results, (r1, r2) -> Long.compare(r2.timestamp, r1.timestamp));

                                if (progressList.isEmpty() && results.isEmpty()) {
                                    loadFromLocalRoom(db, user, layoutHistory);
                                } else {
                                    renderStudentDetails(progressList, results, layoutHistory);
                                }
                            }

                            @Override
                            public void onCancelled(@NonNull DatabaseError error) {
                                loadFromLocalRoom(db, user, layoutHistory);
                            }
                        });
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    loadFromLocalRoom(db, user, layoutHistory);
                }
            });

        // Click listeners
        btnToggleRole.setOnClickListener(v -> {
            String newRole = "admin".equalsIgnoreCase(user.getRole()) ? "student" : "admin";
            DataManager.getInstance(requireContext()).updateUserRole(user.getUsername(), newRole);
            Toast.makeText(getContext(), "User role updated successfully", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
            refreshStudentViews();
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("Delete User Account?")
                    .setMessage("Are you sure you want to permanently delete user '" + user.getUsername() + "'? This operation is irreversible.")
                    .setPositiveButton("Delete", (d, w) -> {
                        DataManager.getInstance(requireContext()).deleteUser(user.getUsername());
                        Toast.makeText(getContext(), "User account deleted", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        refreshStudentViews();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnClose.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
    }

    private void renderStudentDetails(List<ProgressEntity> progressList, List<QuizResult> results, LinearLayout layoutHistory) {
        if (getContext() == null || getActivity() == null) return;
        layoutHistory.removeAllViews();
        
        // 1. Show Competency / Course Progress
        TextView tvProgressHeader = new TextView(getContext());
        tvProgressHeader.setText("📈 Competency Completion Progress:");
        tvProgressHeader.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_light));
        tvProgressHeader.setTextSize(14);
        tvProgressHeader.setTypeface(null, android.graphics.Typeface.BOLD);
        tvProgressHeader.setPadding(0, 8, 0, 8);
        layoutHistory.addView(tvProgressHeader);

        if (progressList.isEmpty()) {
            TextView tvEmpty = new TextView(getContext());
            tvEmpty.setText("No course modules mastered yet.");
            tvEmpty.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tvEmpty.setTextSize(12);
            tvEmpty.setPadding(0, 0, 0, 16);
            layoutHistory.addView(tvEmpty);
        } else {
            for (ProgressEntity pe : progressList) {
                TextView tvProgress = new TextView(getContext());
                String competencyName = pe.competency;
                if (competencyName.contains("_")) {
                    competencyName = competencyName.substring(competencyName.indexOf("_") + 1);
                }
                tvProgress.setText("🏆 " + competencyName + ": " + pe.percentage + "%");
                tvProgress.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
                tvProgress.setTextSize(13);
                tvProgress.setPadding(0, 4, 0, 4);
                layoutHistory.addView(tvProgress);
            }
        }

        // Divider
        View divider = new View(getContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2));
        divider.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.stroke_color));
        LinearLayout.LayoutParams dp = (LinearLayout.LayoutParams) divider.getLayoutParams();
        dp.setMargins(0, 12, 0, 12);
        layoutHistory.addView(divider);

        // 2. Show Assessment History
        TextView tvQuizHeader = new TextView(getContext());
        tvQuizHeader.setText("📝 Assessment Scores:");
        tvQuizHeader.setTextColor(ContextCompat.getColor(requireContext(), R.color.primary_light));
        tvQuizHeader.setTextSize(14);
        tvQuizHeader.setTypeface(null, android.graphics.Typeface.BOLD);
        tvQuizHeader.setPadding(0, 8, 0, 8);
        layoutHistory.addView(tvQuizHeader);

        if (results.isEmpty()) {
            TextView tvEmpty = new TextView(getContext());
            tvEmpty.setText("No assessments completed yet.");
            tvEmpty.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tvEmpty.setTextSize(12);
            layoutHistory.addView(tvEmpty);
        } else {
            for (QuizResult res : results) {
                TextView tvResult = new TextView(getContext());
                tvResult.setText("✓ " + res.course + "\nScore: " + res.score + "/" + res.total + " (" + formatTime(res.timestamp) + ")");
                tvResult.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
                tvResult.setTextSize(13);
                tvResult.setPadding(0, 4, 0, 8);
                layoutHistory.addView(tvResult);
            }
        }
    }

    private void loadFromLocalRoom(AppDatabase db, User user, LinearLayout layoutHistory) {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<QuizResult> results = db.quizDao().getAllResultsByUsername(user.getUsername());
            List<ProgressEntity> progressList = db.progressDao().getAllProgressByUsername(user.getUsername());
            if (getActivity() == null) return;
            requireActivity().runOnUiThread(() -> {
                renderStudentDetails(progressList, results, layoutHistory);
            });
        });
    }

    private void showEditCourseDialog(Course course) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Edit Course: " + course.getId());

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);

        TextView tvTitleLabel = new TextView(getContext());
        tvTitleLabel.setText("Course Title:");
        tvTitleLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        tvTitleLabel.setPadding(0, 8, 0, 4);
        layout.addView(tvTitleLabel);

        final TextInputEditText etTitle = new TextInputEditText(getContext());
        etTitle.setText(course.getTitle());
        layout.addView(etTitle);

        TextView tvDescLabel = new TextView(getContext());
        tvDescLabel.setText("Course Description:");
        tvDescLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        tvDescLabel.setPadding(0, 16, 0, 4);
        layout.addView(tvDescLabel);

        final TextInputEditText etDesc = new TextInputEditText(getContext());
        etDesc.setText(course.getDescription());
        layout.addView(etDesc);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String desc = etDesc.getText().toString().trim();
            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(desc)) {
                Toast.makeText(getContext(), "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            DataManager.getInstance(requireContext()).updateCourse(course.getId(), title, desc);
            Toast.makeText(getContext(), "Course updated!", Toast.LENGTH_SHORT).show();
            refreshCurriculumViews();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showEditModuleDialog(Module module) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Edit Module");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);

        TextView tvTitleLabel = new TextView(getContext());
        tvTitleLabel.setText("Module Title:");
        tvTitleLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        tvTitleLabel.setPadding(0, 8, 0, 4);
        layout.addView(tvTitleLabel);

        final TextInputEditText etTitle = new TextInputEditText(getContext());
        etTitle.setText(module.getTitle());
        layout.addView(etTitle);

        TextView tvContentLabel = new TextView(getContext());
        tvContentLabel.setText("Module Content:");
        tvContentLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        tvContentLabel.setPadding(0, 16, 0, 4);
        layout.addView(tvContentLabel);

        final TextInputEditText etContent = new TextInputEditText(getContext());
        etContent.setText(module.getContent());
        layout.addView(etContent);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String content = etContent.getText().toString().trim();
            if (TextUtils.isEmpty(title) || TextUtils.isEmpty(content)) {
                Toast.makeText(getContext(), "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }
            DataManager.getInstance(requireContext()).updateModule(module.getId(), title, content);
            Toast.makeText(getContext(), "Module updated!", Toast.LENGTH_SHORT).show();
            refreshCurriculumViews();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showEditQuestionDialog(Question question) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Edit Question");

        LinearLayout layout = new LinearLayout(getContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(32, 16, 32, 16);

        TextView tvTextLabel = new TextView(getContext());
        tvTextLabel.setText("Question Text:");
        tvTextLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        tvTextLabel.setPadding(0, 8, 0, 4);
        layout.addView(tvTextLabel);

        final TextInputEditText etText = new TextInputEditText(getContext());
        etText.setText(question.getText());
        layout.addView(etText);

        final TextInputEditText[] etOptions = new TextInputEditText[4];
        for (int i = 0; i < 4; i++) {
            TextView tvOptLabel = new TextView(getContext());
            tvOptLabel.setText("Option " + (i + 1) + ":");
            tvOptLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tvOptLabel.setPadding(0, 12, 0, 4);
            layout.addView(tvOptLabel);

            etOptions[i] = new TextInputEditText(getContext());
            if (i < question.getOptions().size()) {
                etOptions[i].setText(question.getOptions().get(i));
            }
            layout.addView(etOptions[i]);
        }

        TextView tvCorrectLabel = new TextView(getContext());
        tvCorrectLabel.setText("Correct Option (1-4):");
        tvCorrectLabel.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        tvCorrectLabel.setPadding(0, 16, 0, 4);
        layout.addView(tvCorrectLabel);

        final TextInputEditText etCorrect = new TextInputEditText(getContext());
        etCorrect.setText(String.valueOf(question.getCorrectAnswerIndex() + 1));
        layout.addView(etCorrect);

        builder.setView(layout);

        builder.setPositiveButton("Save", (dialog, which) -> {
            String text = etText.getText().toString().trim();
            List<String> options = new ArrayList<>();
            for (int i = 0; i < 4; i++) {
                options.add(etOptions[i].getText().toString().trim());
            }
            String correctStr = etCorrect.getText().toString().trim();
            
            if (TextUtils.isEmpty(text) || options.contains("") || TextUtils.isEmpty(correctStr)) {
                Toast.makeText(getContext(), "All fields must be filled", Toast.LENGTH_SHORT).show();
                return;
            }

            int correctIdx;
            try {
                correctIdx = Integer.parseInt(correctStr) - 1;
                if (correctIdx < 0 || correctIdx > 3) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Correct option must be a number between 1 and 4", Toast.LENGTH_SHORT).show();
                return;
            }

            DataManager.getInstance(requireContext()).updateQuestion(question.getId(), text, options, correctIdx);
            Toast.makeText(getContext(), "Question updated!", Toast.LENGTH_SHORT).show();
            refreshCurriculumViews();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void refreshAdminProfileViews() {
        DataManager dm = DataManager.getInstance(requireContext());
        User currentUser = dm.getCurrentUser();
        if (currentUser != null) {
            tvProfileUsername.setText(currentUser.getUsername());
            String roleText = "System Administrator";
            if (!"admin".equalsIgnoreCase(currentUser.getRole())) {
                roleText = currentUser.getRole().toUpperCase();
            }
            tvProfileRole.setText(roleText);
            
            String avatarChar = "A";
            if (!TextUtils.isEmpty(currentUser.getUsername())) {
                avatarChar = currentUser.getUsername().substring(0, 1).toUpperCase();
            }
            tvProfileAvatarChar.setText(avatarChar);
        }

        // Global System Statistics
        int coursesCount = dm.getCourses().size();
        int modulesCount = dm.getAllModules().size();
        int questionsCount = dm.getAllQuestions().size();
        int usersCount = dm.getAllUsers().size();

        tvStatCourses.setText(String.valueOf(coursesCount));
        tvStatModules.setText(String.valueOf(modulesCount));
        tvStatQuestions.setText(String.valueOf(questionsCount));
        tvStatUsers.setText(String.valueOf(usersCount));
        
        // Reset password input
        etAdminNewPassword.setText("");
    }

    private void handleChangePassword() {
        String newPassword = etAdminNewPassword.getText().toString().trim();
        if (TextUtils.isEmpty(newPassword)) {
            Toast.makeText(getContext(), "Please enter a new password", Toast.LENGTH_SHORT).show();
            return;
        }
        if (newPassword.length() < 6) {
            Toast.makeText(getContext(), "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show();
            return;
        }

        DataManager dm = DataManager.getInstance(requireContext());
        User currentUser = dm.getCurrentUser();
        if (currentUser != null) {
            dm.updateUserPassword(currentUser.getUsername(), newPassword);
            Toast.makeText(getContext(), "Password updated successfully!", Toast.LENGTH_SHORT).show();
            etAdminNewPassword.setText("");
        } else {
            Toast.makeText(getContext(), "Error: No logged in user session", Toast.LENGTH_SHORT).show();
        }
    }

    private void showRegisterAdminDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = getLayoutInflater().inflate(R.layout.dialog_register, null);
        builder.setView(view);
        AlertDialog dialog = builder.create();

        // Allow rounded card corners to show
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Customise for administrator registration
        TextView tvTitle = view.findViewById(R.id.tv_register_title);
        TextView tvSubtitle = view.findViewById(R.id.tv_register_subtitle);
        TextView tvRoleLabel = view.findViewById(R.id.tv_register_role_label);
        RadioGroup rgRole = view.findViewById(R.id.rg_role_register);

        if (tvTitle != null) tvTitle.setText("🆕 Register Co-Administrator");
        if (tvSubtitle != null) tvSubtitle.setText("Create a new administrative user with full access controls");
        if (tvRoleLabel != null) tvRoleLabel.setVisibility(View.GONE);
        if (rgRole != null) rgRole.setVisibility(View.GONE);

        view.findViewById(R.id.btn_register).setOnClickListener(regBtn -> {
            TextInputEditText etEmail = view.findViewById(R.id.et_email_register);
            TextInputEditText etPass = view.findViewById(R.id.et_password_register);

            if (etEmail != null && etPass != null) {
                String emailReg = etEmail.getText().toString().trim();
                String passReg = etPass.getText().toString().trim();

                if (TextUtils.isEmpty(emailReg) || TextUtils.isEmpty(passReg)) {
                    Toast.makeText(getContext(), "Please fill in all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (passReg.length() < 6) {
                    Toast.makeText(getContext(), "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                    return;
                }

                DataManager dm = DataManager.getInstance(requireContext());
                // Validate duplicate username
                boolean exists = false;
                for (User u : dm.getAllUsers()) {
                    if (u.getUsername().equalsIgnoreCase(emailReg)) {
                        exists = true;
                        break;
                    }
                }
                if (exists) {
                    Toast.makeText(getContext(), "Username/Email already registered!", Toast.LENGTH_SHORT).show();
                    return;
                }

                dm.register(emailReg, passReg, "admin");
                Toast.makeText(getContext(), "Co-Administrator Registered Successfully!", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
                
                // Refresh statistics immediately
                refreshAdminProfileViews();
            }
        });

        dialog.show();
    }

    private String formatTime(long timestamp) {
        return android.text.format.DateFormat.format("MM/dd/yyyy hh:mm a", new java.util.Date(timestamp)).toString();
    }

    // Nested Recycler Adapter for Students List
    private static class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {
        private final List<User> list;
        private final OnStudentClickListener clickListener;

        public interface OnStudentClickListener {
            void onStudentClick(User user);
        }

        public StudentAdapter(List<User> list, OnStudentClickListener clickListener) {
            this.list = list;
            this.clickListener = clickListener;
        }

        public void updateList(List<User> newList) {
            this.list.clear();
            this.list.addAll(newList);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            User user = list.get(position);
            holder.tvUsername.setText(user.getUsername());
            holder.tvRole.setText(user.getRole().toUpperCase());
            
            // Avatar letter
            String avatarChar = user.getUsername().substring(0, 1).toUpperCase();
            holder.tvAvatar.setText(avatarChar);

            // Click listener
            holder.itemView.setOnClickListener(v -> clickListener.onStudentClick(user));
        }

        @Override
        public int getItemCount() {
            return list.size();
        }

        public static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvUsername, tvRole, tvAvatar;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvUsername = itemView.findViewById(R.id.tv_student_username);
                tvRole = itemView.findViewById(R.id.tv_student_role);
                tvAvatar = itemView.findViewById(R.id.tv_avatar_char);
            }
        }
    }
}
