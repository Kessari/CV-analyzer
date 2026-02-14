package com.example.cvanalyzer.utils;

import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.provider.OpenableColumns;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;
import java.io.IOException;
import java.io.InputStream;

/**
 * PdfUtils - أدوات معالجة ملفات PDF
 * 
 * Features:
 * - استخراج النص من PDF
 * - الحصول على اسم الملف
 * - التحقق من حجم الملف
 */
public class PdfUtils {

    /**
     * استخراج النص من ملف PDF
     * 
     * @param context السياق
     * @param pdfUri  رابط الملف
     * @return النص المستخرج
     * @throws IOException في حالة خطأ في القراءة
     */
    public static String extractTextFromPdf(Context context, Uri pdfUri) throws IOException {
        if (context == null) {
            throw new IOException("Context is null.");
        }
        
        if (pdfUri == null) {
            throw new IOException("File URI is null.");
        }

        // Validate file size and existence
        long size = getFileSize(context, pdfUri);
        if (size > Constants.MAX_PDF_SIZE_MB * 1024 * 1024) {
            throw new IOException("File is too large. Max size is " + Constants.MAX_PDF_SIZE_MB + "MB.");
        }

        if (size == 0) {
            throw new IOException("File is empty or could not be read.");
        }

        StringBuilder text = new StringBuilder();

        try (InputStream inputStream = context.getContentResolver().openInputStream(pdfUri)) {
            if (inputStream == null) {
                throw new IOException("Unable to open file stream.");
            }
            try (PDDocument document = PDDocument.load(inputStream)) {
                if (document.isEncrypted()) {
                    // Encrypted PDFs are not readable without a password; fail safely.
                    throw new IOException("PDF is password protected.");
                }
                PDFTextStripper pdfStripper = new PDFTextStripper();
                String extractedText = pdfStripper.getText(document);
                if (extractedText == null || extractedText.trim().isEmpty()) {
                    throw new IOException("PDF contains no extractable text.");
                }
                text.append(extractedText);
            }
        } catch (SecurityException e) {
            throw new IOException("Permission denied while reading the PDF.", e);
        } catch (Exception e) {
            // Rethrow as IOException to keep callers safe and avoid leaking details
            throw new IOException("Error parsing PDF.", e);
        }

        return text.toString().trim();
    }

    /**
     * الحصول على اسم الملف من Uri
     * 
     * @param context السياق
     * @param uri     رابط الملف
     * @return اسم الملف
     */
    public static String getFileName(Context context, Uri uri) {
        String result = null;

        String scheme = uri != null ? uri.getScheme() : null;
        if ("content".equals(scheme)) {
            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    if (index >= 0) {
                        result = cursor.getString(index);
                    }
                }
            }
        }

        if (result == null && uri != null) {
            result = uri.getLastPathSegment();
        }

        return result;
    }

    /**
     * الحصول على حجم الملف بالبايت
     * 
     * @param context السياق
     * @param uri     رابط الملف
     * @return حجم الملف
     */
    public static long getFileSize(Context context, Uri uri) {
        long size = 0;

        if (uri == null) {
            return 0;
        }

        String scheme = uri.getScheme();
        if ("content".equals(scheme)) {
            try (Cursor cursor = context.getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int index = cursor.getColumnIndex(OpenableColumns.SIZE);
                    if (index >= 0) {
                        size = cursor.getLong(index);
                    }
                }
            }
        } else if ("file".equals(scheme)) {
            java.io.File file = new java.io.File(uri.getPath() == null ? "" : uri.getPath());
            if (file.exists()) {
                size = file.length();
            }
        }

        return size;
    }

    /**
     * التحقق من أن حجم الملف مقبول
     * 
     * @param context السياق
     * @param uri     رابط الملف
     * @return true إذا كان الحجم مقبولاً
     */
    public static boolean isFileSizeValid(Context context, Uri uri) {
        long fileSize = getFileSize(context, uri);
        long maxSize = Constants.MAX_PDF_SIZE_MB * 1024 * 1024; // تحويل لبايت
        return fileSize <= maxSize;
    }

    /**
     * استخراج المهارات من النص
     * 
     * @param text       النص
     * @param skillsList قائمة المهارات للبحث عنها
     * @return قائمة بالمهارات الموجودة
     */
    public static java.util.List<String> extractSkills(String text, java.util.List<String> skillsList) {
        java.util.List<String> foundSkills = new java.util.ArrayList<>();
        String lowerText = text.toLowerCase();

        for (String skill : skillsList) {
            if (lowerText.contains(skill.toLowerCase())) {
                foundSkills.add(skill);
            }
        }

        return foundSkills;
    }

    /**
     * حساب نسبة التطابق
     * 
     * @param foundSkills    المهارات الموجودة
     * @param requiredSkills المهارات المطلوبة
     * @return النسبة المئوية
     */
    public static int calculateMatchScore(java.util.List<String> foundSkills,
            java.util.List<String> requiredSkills) {
        if (requiredSkills.isEmpty()) {
            return 0;
        }

        int matchedCount = 0;
        for (String skill : requiredSkills) {
            if (foundSkills.contains(skill)) {
                matchedCount++;
            }
        }

        return (matchedCount * 100) / requiredSkills.size();
    }

    private PdfUtils() {
        // Prevent instantiation
    }
}
