package com.example.cvanalyzer.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Skill Entity - جدول المهارات
 * 
 * Fields:
 * - id: معرف فريد
 * - name: اسم المهارة
 * - category: فئة المهارة (Technical, Soft, etc.)
 * - isRequired: هل المهارة مطلوبة للوظيفة
 */
@Entity(tableName = "skills")
public class Skill {

    @PrimaryKey(autoGenerate = true)
    private int id;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "category")
    private String category;

    @ColumnInfo(name = "is_required")
    private boolean isRequired;

    // Constructors
    public Skill() {
    }

    @Ignore
    public Skill(String name, String category, boolean isRequired) {
        this.name = name;
        this.category = category;
        this.isRequired = isRequired;
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public boolean isRequired() {
        return isRequired;
    }

    public void setRequired(boolean required) {
        isRequired = required;
    }

    @Override
    public String toString() {
        return "Skill{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category='" + category + '\'' +
                ", isRequired=" + isRequired +
                '}';
    }
}
