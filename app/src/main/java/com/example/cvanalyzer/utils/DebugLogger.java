package com.example.cvanalyzer.utils;

import android.content.Context;
import android.util.Log;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * DebugLogger - Handles strict traceability logging to DEBUG_TRACE.txt
 */
public class DebugLogger {

    private static final String FILE_NAME = "DEBUG_TRACE.txt";
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);

    private static File getLogFile(Context context) {
        // Use internal storage to ensure we can always write without extra permissions
        return new File(context.getFilesDir(), FILE_NAME);
    }

    private static synchronized void writeEntry(Context context, String title, String content) {
        File file = getLogFile(context);
        String timestamp = DATE_FORMAT.format(new Date());
        StringBuilder sb = new StringBuilder();

        sb.append("\n--------------------------------\n");
        sb.append("[").append(title).append("]\n");
        sb.append("Time: ").append(timestamp).append("\n");
        sb.append(content).append("\n");
        sb.append("--------------------------------\n");

        try (FileWriter writer = new FileWriter(file, true)) { // append = true
            writer.append(sb.toString());
            Log.d("DebugLogger", "Written to file: " + title);
        } catch (IOException e) {
            Log.e("DebugLogger", "Failed to write to debug file", e);
        }
    }

    // Step 0: Start
    public static void logStep0_Start(Context context) {
        Log.d("AI_DEBUG", "STEP 0 — PDF extraction started");
    }

    // Step 0: PDF Extraction
    public static void logStep0_PDF(Context context, String fileName, String extractedText) {
        int length = extractedText != null ? extractedText.length() : 0;
        int lines = extractedText != null ? extractedText.split("\r\n|\r|\n").length : 0;

        String content = "File: " + fileName + "\n" +
                "Length: " + length + " chars\n" +
                "Lines: " + lines + "\n\n" +
                "--- FULL EXTRACTED TEXT ---\n" +
                (extractedText != null ? extractedText : "[NULL]");

        writeEntry(context, "STEP 0: PDF EXTRACTION", content);
    }

    // Step 1: AI Prompt Preparation
    public static void logStep1_Prompt(Context context, String model, String prompt) {
        String content = "Model: " + model + "\n" +
                "Prompt Length: " + (prompt != null ? prompt.length() : 0) + "\n\n" +
                "--- FULL PROMPT ---\n" +
                (prompt != null ? prompt : "[NULL]");

        writeEntry(context, "STEP 1: AI PROMPT PREPARATION", content);
    }

    // Step 2: Request Sent
    public static void logStep2_RequestSent(Context context) {
        String content = "Thread: " + Thread.currentThread().getName() + "\n" +
                "Status: Request sent to AI service.";
        writeEntry(context, "STEP 2: REQUEST SENT", content);
    }

    // Step 3: Waiting (Ticker)
    public static void logStep3_Waiting(Context context, int secondsElapsed) {
        // Minimal log to avoid cluttering too much but required by spec
        String content = "Still waiting for AI response... (" + secondsElapsed + "s)";

        // We bypass the big header for these ticker updates to keep file readable?
        // User said: "Write: 'Still waiting for AI response... (Xs)'"
        // I will adhere to the strict format using writeEntry for consistency or just
        // append line?
        // User said: "You MUST write entries in this EXACT ORDER... [STEP 3] ... Write
        // 'Still waiting...'"
        // So I will just write the line.

        File file = getLogFile(context);
        String timestamp = DATE_FORMAT.format(new Date());
        try (FileWriter writer = new FileWriter(file, true)) {
            writer.append("\n[STEP 3] ").append(timestamp).append(": ").append(content).append("\n");
        } catch (IOException e) {
            Log.e("DebugLogger", "Failed to write ticker", e);
        }
    }

    // Step 4: AI Response Received
    public static void logStep4_Response(Context context, long durationMs, String rawResponse) {
        String content = "Response Time: " + durationMs + "ms\n\n" +
                "--- FULL RAW RESPONSE ---\n" +
                (rawResponse != null ? rawResponse : "[NULL]");

        writeEntry(context, "STEP 4: AI RESPONSE RECEIVED", content);
    }

    // Step 4 (Alternative): Timeout
    public static void logStep4_Timeout(Context context) {
        writeEntry(context, "STEP 4: AI TIMEOUT", "Request aborted after 5 minutes.");
    }

    // Step 4 (Alternative): Failure
    public static void logStep4_Failure(Context context, String error) {
        writeEntry(context, "STEP 4: AI FAILURE", "Error: " + error);
    }

    // Step 5: Parsing Result
    public static void logStep5_Parsing(Context context, boolean success, String details) {
        String content = "Status: " + (success ? "SUCCESS" : "FAILURE") + "\n" +
                "Details: " + details;
        writeEntry(context, "STEP 5: PARSING RESULT", content);
    }

    // Step 6: Final Status
    public static void logStep6_Final(Context context, boolean success, boolean savedToDb, boolean navTriggered) {
        String content = "Overall Status: " + (success ? "SUCCESS" : "FAILURE") + "\n" +
                "Data Saved to DB: " + (savedToDb ? "YES" : "NO") + "\n" +
                "Navigation Triggered: " + (navTriggered ? "YES" : "NO");
        writeEntry(context, "STEP 6: FINAL STATUS", content);
    }

    // Helper to read file for display if needed
    public static String readLogFile(Context context) {
        File file = getLogFile(context);
        if (!file.exists())
            return "Log file empty.";

        StringBuilder text = new StringBuilder();
        try {
            java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                text.append(line).append('\n');
            }
            br.close();
        } catch (IOException e) {
            return "Error reading log: " + e.getMessage();
        }
        return text.toString();
    }

    // Helper to clear log if needed (for fresh start)
    public static void clearLog(Context context) {
        File file = getLogFile(context);
        if (file.exists())
            file.delete();
    }
}
