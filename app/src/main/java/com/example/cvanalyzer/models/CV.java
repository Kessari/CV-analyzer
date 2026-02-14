package com.example.cvanalyzer.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/**
 * CV Entity - جدول السير الذاتية
 * 
 * Fields:
 * - id: معرف فريد
 * - userId: معرف المستخدم (Foreign Key)
 * - filePath: مسار الملف
 * - fileName: اسم الملف
 * - extractedText: النص المستخرج
 * - score: درجة التحليل
 * - uploadDate: تاريخ الرفع
 */
@Entity(tableName = "cvs",
        indices = {@Index(value = "user_id")},
        foreignKeys = @ForeignKey(
                entity = User.class,
                parentColumns = "id",
                childColumns = "user_id",
                onDelete = ForeignKey.CASCADE
        ))
public class CV {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "user_id")
    private int userId;

    @ColumnInfo(name = "file_path")
    private String filePath;

    @ColumnInfo(name = "file_name")
    private String fileName;

    @ColumnInfo(name = "extracted_text")
    private String extractedText;

    @ColumnInfo(name = "score")
    private int score;

    @ColumnInfo(name = "upload_date")
    private long uploadDate;

    // Constructors
    public CV() {
        this.uploadDate = System.currentTimeMillis();
        this.score = 0;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(long uploadDate) {
        this.uploadDate = uploadDate;
    }

    @Override
    public String toString() {
        return "CV{" +
                "id=" + id +
                ", userId=" + userId +
                ", fileName='" + fileName + '\'' +
                ", score=" + score +
                ", uploadDate=" + uploadDate +
                '}';
    }
}
