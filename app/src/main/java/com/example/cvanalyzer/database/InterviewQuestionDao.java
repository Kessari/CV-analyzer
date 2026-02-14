package com.example.cvanalyzer.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.cvanalyzer.models.InterviewQuestion;

import java.util.List;

@Dao
public interface InterviewQuestionDao {

    @Insert
    void insertQuestion(InterviewQuestion question);

    @Query("SELECT * FROM interview_questions WHERE job_id = :jobId")
    List<InterviewQuestion> getQuestionsForJob(int jobId);

    @Query("DELETE FROM interview_questions")
    void deleteAllInterviewQuestions();
}
