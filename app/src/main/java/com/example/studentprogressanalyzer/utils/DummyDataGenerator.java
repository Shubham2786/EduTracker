package com.example.studentprogressanalyzer.utils;

import android.content.Context;
import com.example.studentprogressanalyzer.database.StudentDAO;
import com.example.studentprogressanalyzer.database.TestDAO;
import com.example.studentprogressanalyzer.database.AttendanceDAO;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.Test;
import com.example.studentprogressanalyzer.models.Score;
import com.example.studentprogressanalyzer.models.AttendanceRecord;
import java.util.Random;
import java.util.Calendar;
import java.text.SimpleDateFormat;
import java.util.Locale;

public class DummyDataGenerator {
    
    private static final String[] STUDENT_NAMES = {
        "Aarav Sharma", "Tanvi Iyer", "Rohan Kumar", "Meera Nair", "Aditya Verma",
        "Priya Deshpande", "Siddharth Patil", "Kavya Reddy", "Harshit Gupta", "Ishita Mukherjee",
        "Arjun Patel", "Ananya Singh", "Karan Mehta", "Diya Joshi", "Vivek Rao",
        "Sneha Kulkarni", "Rahul Desai", "Pooja Agarwal", "Nikhil Bhat", "Riya Kapoor",
        "Amit Shah", "Neha Pandey", "Varun Malhotra", "Shruti Saxena", "Manish Tiwari",
        "Anjali Mishra", "Kunal Jain", "Divya Shetty", "Akash Yadav", "Sakshi Bhatt",
        "Rohit Ghosh", "Nisha Pillai", "Gaurav Chopra", "Kritika Bansal", "Sanjay Menon",
        "Preeti Dubey", "Vishal Thakur", "Megha Nambiar", "Deepak Sinha", "Swati Rane"
    };
    
    private static final String[] YEARS = {"FY", "SY", "TY", "BTech"};
    private static final String[] DIVISIONS = {"A", "B", "C", "D"};
    private static final String[] BATCHES = {"1", "2", "3", "4"};
    
    private static final String[] CLASSES = {"10A", "10B", "10C"};
    private static final String[] SUBJECTS = {"Mathematics", "Science", "English", "Hindi", "Social Studies"};
    private static final String[] TEST_TYPES = {"Unit Test", "Mid Term", "Final Exam", "Quiz", "Assignment"};
    
    public static void generateDummyData(Context context) {
        StudentDAO studentDAO = new StudentDAO(context);
        TestDAO testDAO = new TestDAO(context);
        AttendanceDAO attendanceDAO = new AttendanceDAO(context);
        Random random = new Random();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        
        // Create 40 students across 4 years, 4 divisions, 4 batches
        long[] studentIds = new long[40];
        int studentIndex = 0;
        
        for (String year : YEARS) {
            for (String division : DIVISIONS) {
                for (String batch : BATCHES) {
                    if (studentIndex >= 40) break;
                    Student student = new Student();
                    student.setName(STUDENT_NAMES[studentIndex]);
                    student.setRollNumber(String.format("2023%02d%02d%03d", 
                        java.util.Arrays.asList(YEARS).indexOf(year) + 1,
                        division.charAt(0) - 'A' + 1,
                        Integer.parseInt(batch)));
                    student.setClassName(year + "-" + division);
                    student.setEmail(STUDENT_NAMES[studentIndex].toLowerCase().replace(" ", ".") + "@example.com");
                    student.setPhone("98" + String.format("%08d", 10000000 + studentIndex * 111111));
                    student.setAttendance(70 + random.nextInt(31));
                    student.setAcademicYear(year);
                    student.setDivision(division);
                    student.setBatch(batch);
                    studentIds[studentIndex++] = studentDAO.addStudent(student);
                }
            }
        }
        
        // Create tests for each subject
        long[] testIds = new long[15];
        int testIndex = 0;
        Calendar calendar = Calendar.getInstance();
        
        for (String subject : SUBJECTS) {
            for (int i = 0; i < 3; i++) {
                Test test = new Test();
                test.setTestName(TEST_TYPES[i] + " - " + subject);
                test.setSubject(subject);
                test.setClassName(CLASSES[random.nextInt(3)]);
                calendar.add(Calendar.DAY_OF_MONTH, -random.nextInt(60));
                test.setScheduledDate(dateFormat.format(calendar.getTime()));
                test.setMaxMarks(100);
                test.setStatus(Test.Status.COMPLETED);
                test.setTeacherId(1);
                testIds[testIndex++] = testDAO.scheduleTest(test);
            }
        }
        
        // Add random scores for each student and test
        for (long studentId : studentIds) {
            for (String subject : SUBJECTS) {
                for (int i = 0; i < 3; i++) {
                    Score score = new Score();
                    score.setStudentId((int) studentId);
                    score.setSubject(subject);
                    score.setScore(30 + random.nextInt(71)); // 30-100
                    score.setDate(dateFormat.format(Calendar.getInstance().getTime()));
                    score.setTestName(TEST_TYPES[i] + " - " + subject);
                    studentDAO.addScore(score);
                }
            }
        }
        
        // Add attendance records for last 30 days
        calendar = Calendar.getInstance();
        AttendanceRecord.Status[] statuses = {
            AttendanceRecord.Status.PRESENT, 
            AttendanceRecord.Status.PRESENT, 
            AttendanceRecord.Status.PRESENT, 
            AttendanceRecord.Status.ABSENT, 
            AttendanceRecord.Status.LATE
        }; // 60% present
        
        for (int day = 0; day < 30; day++) {
            calendar.add(Calendar.DAY_OF_MONTH, -1);
            String date = dateFormat.format(calendar.getTime());
            
            for (long studentId : studentIds) {
                AttendanceRecord record = new AttendanceRecord();
                record.setStudentId((int) studentId);
                record.setDate(date);
                record.setStatus(statuses[random.nextInt(statuses.length)]);
                record.setMarkedBy(1);
                attendanceDAO.addAttendance(record);
            }
        }
    }
}
