package com.example.innoteach.data;

import android.content.Context;
import android.util.Log;

import com.example.innoteach.models.Course;
import com.example.innoteach.models.Module;
import com.example.innoteach.models.Question;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

public class OnlineReviewerLoader {
    private static final String TAG = "OnlineReviewerLoader";
    // Standard URL hosted for dynamic updates
    private static final String ONLINE_URL = "https://raw.githubusercontent.com/penoliotristan-cmd/InnnoTeach/main/reviewer.json";

    public static void loadOnlineReviewers(Context context) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                Log.d(TAG, "Starting online reviewer fetch from: " + ONLINE_URL);
                URL url = new URL(ONLINE_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int responseCode = conn.getResponseCode();
                if (responseCode == HttpURLConnection.HTTP_OK) {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String inputLine;

                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    in.close();

                    Log.d(TAG, "Online reviewer data successfully downloaded!");
                    parseAndRegisterData(context, response.toString());
                } else {
                    Log.w(TAG, "Server returned response code: " + responseCode + ". Falling back to local data.");
                }
                conn.disconnect();
            } catch (Exception e) {
                Log.e(TAG, "Failed to load online reviewers due to exception: " + e.getMessage() + ". Running with offline resources.");
            }
        });
    }

    private static void parseAndRegisterData(Context context, String jsonStr) {
        try {
            JSONObject root = new JSONObject(jsonStr);
            DataManager dm = DataManager.getInstance(context);

            // 1. Parse Courses
            if (root.has("courses")) {
                JSONArray coursesArray = root.getJSONArray("courses");
                for (int i = 0; i < coursesArray.length(); i++) {
                    JSONObject courseObj = coursesArray.getJSONObject(i);
                    String id = courseObj.getString("id");
                    String title = courseObj.getString("title");
                    String desc = courseObj.getString("description");
                    
                    // Check if already exists in list to avoid duplicates
                    boolean exists = false;
                    for (Course c : dm.getCourses()) {
                        if (c.getId().equalsIgnoreCase(id)) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        Log.d(TAG, "Adding online course: " + title);
                        // Fallback ic_menu_today default icon
                        dm.addCourse(new Course(id, title, desc, android.R.drawable.ic_menu_today));
                    }
                }
            }

            // 2. Parse Modules
            if (root.has("modules")) {
                JSONArray modulesArray = root.getJSONArray("modules");
                for (int i = 0; i < modulesArray.length(); i++) {
                    JSONObject moduleObj = modulesArray.getJSONObject(i);
                    String id = moduleObj.getString("id");
                    String courseId = moduleObj.getString("courseId");
                    String title = moduleObj.getString("title");
                    String content = moduleObj.getString("content");

                    boolean exists = false;
                    for (Module m : dm.getModulesByCourse(courseId)) {
                        if (m.getId().equalsIgnoreCase(id)) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        Log.d(TAG, "Adding online module: " + title);
                        dm.addModule(new Module(id, courseId, title, content));
                    }
                }
            }

            // 3. Parse Questions
            if (root.has("questions")) {
                JSONArray questionsArray = root.getJSONArray("questions");
                for (int i = 0; i < questionsArray.length(); i++) {
                    JSONObject questionObj = questionsArray.getJSONObject(i);
                    String id = questionObj.getString("id");
                    String moduleId = questionObj.getString("moduleId");
                    String text = questionObj.getString("text");
                    
                    JSONArray optionsArray = questionObj.getJSONArray("options");
                    List<String> options = new ArrayList<>();
                    for (int j = 0; j < optionsArray.length(); j++) {
                        options.add(optionsArray.getString(j));
                    }
                    
                    int correctIdx = questionObj.getInt("correctAnswerIndex");

                    boolean exists = false;
                    for (Question q : dm.getQuestionsByModule(moduleId)) {
                        if (q.getId().equalsIgnoreCase(id)) {
                            exists = true;
                            break;
                        }
                    }

                    if (!exists) {
                        Log.d(TAG, "Adding online question: " + text);
                        dm.addQuestion(new Question(id, moduleId, text, null, options, correctIdx));
                    }
                }
            }

        } catch (Exception e) {
            Log.e(TAG, "Error parsing online reviewer JSON payload: " + e.getMessage());
        }
    }
}
