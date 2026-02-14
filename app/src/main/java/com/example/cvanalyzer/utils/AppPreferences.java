package com.example.cvanalyzer.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Utility class for persisting user preferences (last analyzed CV, last
 * selected job).
 */
public class AppPreferences {

    private static final String PREFS_NAME = "cv_analyzer_prefs";
    private static final String KEY_LAST_CV_ID = "last_cv_id";
    private static final String KEY_LAST_JOB_ID = "last_job_id";

    private final SharedPreferences prefs;

    public AppPreferences(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    // --- Last analyzed CV ---

    public void setLastCvId(int cvId) {
        prefs.edit().putInt(KEY_LAST_CV_ID, cvId).apply();
    }

    public int getLastCvId() {
        return prefs.getInt(KEY_LAST_CV_ID, -1);
    }

    // --- Last selected Job ---

    public void setLastJobId(int jobId) {
        prefs.edit().putInt(KEY_LAST_JOB_ID, jobId).apply();
    }

    public int getLastJobId() {
        return prefs.getInt(KEY_LAST_JOB_ID, -1);
    }
}
