package com.english.learning.dto;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardStats {

    private long totalStudents;
    private long totalVocabulary;
    private long totalReadingMaterials;
    private long totalListeningMaterials;
    private long todayActiveStudents;
    private long todayCheckinStudents;
    private double averageReadingCompletion;
    private double averageListeningCompletion;
    private double averageVocabularyMastery;

    private List<Map<String, Object>> dailyActiveUsers;
    private List<Map<String, Object>> learningByLevel;
    private List<Map<String, Object>> testScoreDistribution;
}
