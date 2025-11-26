package com.example.studentprogressanalyzer.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

public class Student implements Serializable {
    private int id;
    private String name;
    private String rollNumber;
    private String className;
    private String email;
    private String phone;
    private int attendance;
    private String academicYear;
    private String division;
    private String batch;
    private ArrayList<Integer> scores;
    private ArrayList<String> testDates;
    private ArrayList<String> testNames;
    private HashMap<String, ArrayList<Integer>> subjectScores;
    private double averageScore;
    private String grade;

    public Student() {
        this.scores = new ArrayList<>();
        this.testDates = new ArrayList<>();
        this.testNames = new ArrayList<>();
        this.subjectScores = new HashMap<>();
        this.attendance = 85;
    }

    public Student(int id, String name, String rollNumber, String className, String email, String phone) {
        this.id = id;
        this.name = name;
        this.rollNumber = rollNumber;
        this.className = className;
        this.email = email;
        this.phone = phone;
        this.scores = new ArrayList<>();
        this.testDates = new ArrayList<>();
        this.testNames = new ArrayList<>();
        this.subjectScores = new HashMap<>();
        this.attendance = 85;
    }

    public Student(String name, String rollNumber, String className, String email, String phone) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.className = className;
        this.email = email;
        this.phone = phone;
        this.scores = new ArrayList<>();
        this.testDates = new ArrayList<>();
        this.testNames = new ArrayList<>();
        this.subjectScores = new HashMap<>();
        this.attendance = 85;
    }

    public void addScore(int score, String date, String testName) {
        scores.add(score);
        testDates.add(date);
        testNames.add(testName);
        calculateAverage();
    }

    public void addSubjectScore(String subject, int score) {
        if (!subjectScores.containsKey(subject)) {
            subjectScores.put(subject, new ArrayList<>());
        }
        subjectScores.get(subject).add(score);
    }

    private void calculateAverage() {
        if (scores.isEmpty()) {
            averageScore = 0;
            grade = "N/A";
            return;
        }

        int sum = 0;
        for (int score : scores) {
            sum += score;
        }
        averageScore = (double) sum / scores.size();
        calculateGrade();
    }

    private void calculateGrade() {
        if (averageScore >= 90) {
            grade = "A+";
        } else if (averageScore >= 80) {
            grade = "A";
        } else if (averageScore >= 70) {
            grade = "B";
        } else if (averageScore >= 60) {
            grade = "C";
        } else if (averageScore >= 50) {
            grade = "D";
        } else {
            grade = "F";
        }
    }

    public String getPerformanceTrend() {
        if (scores.size() < 2) return "Insufficient Data";

        int lastThree = Math.min(3, scores.size());
        double recentAvg = 0;
        for (int i = scores.size() - lastThree; i < scores.size(); i++) {
            recentAvg += scores.get(i);
        }
        recentAvg /= lastThree;

        if (recentAvg > averageScore + 5) {
            return "Improving ↑";
        } else if (recentAvg < averageScore - 5) {
            return "Declining ↓";
        } else {
            return "Stable →";
        }
    }

    public double predictNextScore() {
        if (scores.size() < 2) return averageScore;

        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;
        int n = scores.size();

        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += scores.get(i);
            sumXY += i * scores.get(i);
            sumX2 += i * i;
        }

        double slope = (n * sumXY - sumX * sumY) / (n * sumX2 - sumX * sumX);
        double intercept = (sumY - slope * sumX) / n;

        return Math.min(100, Math.max(0, slope * n + intercept));
    }

    public String getAIRecommendation() {
        double trend = predictNextScore() - averageScore;

        if (averageScore >= 90) {
            return "Excellent performance! Keep maintaining consistency.";
        } else if (averageScore >= 80) {
            return "Great work! Focus on maintaining this momentum.";
        } else if (averageScore >= 70) {
            if (trend > 0) {
                return "Good progress! Keep working on weak areas.";
            } else {
                return "Performance is stable. Extra practice recommended.";
            }
        } else if (averageScore >= 60) {
            return "Needs improvement. Consider additional tutoring.";
        } else {
            return "Requires immediate attention and intervention.";
        }
    }

    public boolean isAtRisk() {
        return averageScore < 60 || attendance < 75 || getPerformanceTrend().equals("Declining ↓");
    }

    public String getRiskLevel() {
        if (averageScore < 50 || attendance < 60) {
            return "HIGH";
        } else if (averageScore < 60 || attendance < 75) {
            return "MEDIUM";
        } else if (getPerformanceTrend().equals("Declining ↓")) {
            return "LOW";
        }
        return "NONE";
    }

    public boolean hasLowAttendance() {
        return attendance < 75;
    }

    public boolean hasDecliningPerformance() {
        return getPerformanceTrend().equals("Declining ↓");
    }

    public int getHighestScore() {
        if (scores.isEmpty()) return 0;
        int max = scores.get(0);
        for (int score : scores) {
            if (score > max) max = score;
        }
        return max;
    }

    public int getLowestScore() {
        if (scores.isEmpty()) return 0;
        int min = scores.get(0);
        for (int score : scores) {
            if (score < min) min = score;
        }
        return min;
    }

    public double getSubjectAverage(String subject) {
        ArrayList<Integer> subScores = subjectScores.get(subject);
        if (subScores == null || subScores.isEmpty()) return 0;

        double sum = 0;
        for (int score : subScores) {
            sum += score;
        }
        return sum / subScores.size();
    }

    public void recalculateFromScores() {
        calculateAverage();
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public String getClassName() { return className; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public int getAttendance() { return attendance; }
    public String getAcademicYear() { return academicYear; }
    public String getDivision() { return division; }
    public String getBatch() { return batch; }
    public ArrayList<Integer> getScores() { return scores; }
    public ArrayList<String> getTestDates() { return testDates; }
    public ArrayList<String> getTestNames() { return testNames; }
    public HashMap<String, ArrayList<Integer>> getSubjectScores() { return subjectScores; }
    public double getAverageScore() { return averageScore; }
    public String getGrade() { return grade; }
    public int getTotalTests() { return scores.size(); }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setClassName(String className) { this.className = className; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAttendance(int attendance) { this.attendance = attendance; }
    public void setAcademicYear(String academicYear) { this.academicYear = academicYear; }
    public void setDivision(String division) { this.division = division; }
    public void setBatch(String batch) { this.batch = batch; }
    public void setScores(ArrayList<Integer> scores) {
        this.scores = scores;
        calculateAverage();
    }
    public void setTestDates(ArrayList<String> testDates) { this.testDates = testDates; }
    public void setTestNames(ArrayList<String> testNames) { this.testNames = testNames; }
    public void setSubjectScores(HashMap<String, ArrayList<Integer>> subjectScores) {
        this.subjectScores = subjectScores;
    }
}