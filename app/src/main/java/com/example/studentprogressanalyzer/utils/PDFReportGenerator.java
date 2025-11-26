package com.example.studentprogressanalyzer.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Environment;
import com.example.studentprogressanalyzer.database.TeacherNoteDAO;
import com.example.studentprogressanalyzer.models.Student;
import com.example.studentprogressanalyzer.models.TeacherNote;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PDFReportGenerator {
    private Context context;
    private TeacherNoteDAO noteDAO;

    public PDFReportGenerator(Context context) {
        this.context = context;
        this.noteDAO = new TeacherNoteDAO(context);
    }

    public String generateStudentReport(Student student) {
        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        
        // Title
        paint.setTextSize(24);
        paint.setColor(Color.BLACK);
        paint.setFakeBoldText(true);
        canvas.drawText("Student Progress Report", 50, 80, paint);
        
        // Student Info
        paint.setTextSize(16);
        paint.setFakeBoldText(false);
        int yPos = 130;
        
        canvas.drawText("Name: " + student.getName(), 50, yPos, paint);
        yPos += 30;
        canvas.drawText("Roll Number: " + student.getRollNumber(), 50, yPos, paint);
        yPos += 30;
        canvas.drawText("Class: " + student.getClassName(), 50, yPos, paint);
        yPos += 30;
        canvas.drawText("Email: " + (student.getEmail() != null ? student.getEmail() : "N/A"), 50, yPos, paint);
        yPos += 30;
        canvas.drawText("Phone: " + (student.getPhone() != null ? student.getPhone() : "N/A"), 50, yPos, paint);
        yPos += 50;
        
        // Academic Performance
        paint.setTextSize(18);
        paint.setFakeBoldText(true);
        canvas.drawText("Academic Performance", 50, yPos, paint);
        yPos += 40;
        
        paint.setTextSize(14);
        paint.setFakeBoldText(false);
        canvas.drawText("Average Score: " + String.format("%.1f%%", student.getAverageScore()), 50, yPos, paint);
        yPos += 25;
        canvas.drawText("Grade: " + student.getGrade(), 50, yPos, paint);
        yPos += 25;
        canvas.drawText("Total Tests: " + student.getTotalTests(), 50, yPos, paint);
        yPos += 25;
        canvas.drawText("Attendance: " + student.getAttendance() + "%", 50, yPos, paint);
        yPos += 25;
        canvas.drawText("Performance Trend: " + student.getPerformanceTrend(), 50, yPos, paint);
        yPos += 40;
        
        // AI Recommendation
        paint.setTextSize(18);
        paint.setFakeBoldText(true);
        canvas.drawText("AI Recommendation", 50, yPos, paint);
        yPos += 30;
        
        paint.setTextSize(12);
        paint.setFakeBoldText(false);
        String recommendation = student.getAIRecommendation();
        canvas.drawText(recommendation, 50, yPos, paint);
        yPos += 40;
        
        // Teacher Notes
        ArrayList<TeacherNote> notes = noteDAO.getStudentNotes(student.getId());
        if (!notes.isEmpty()) {
            paint.setTextSize(18);
            paint.setFakeBoldText(true);
            canvas.drawText("Teacher Remarks", 50, yPos, paint);
            yPos += 30;
            
            paint.setTextSize(12);
            paint.setFakeBoldText(false);
            
            for (TeacherNote note : notes) {
                if (yPos > 750) break; // Avoid overflow
                canvas.drawText("• " + note.getDate() + " - " + note.getNoteType().name(), 50, yPos, paint);
                yPos += 20;
                canvas.drawText("  " + note.getContent(), 70, yPos, paint);
                yPos += 30;
            }
        }
        
        // Footer
        paint.setTextSize(10);
        String footer = "Generated on: " + new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date());
        canvas.drawText(footer, 50, 800, paint);
        
        pdfDocument.finishPage(page);
        
        // Save PDF
        String fileName = "Report_" + student.getName().replaceAll(" ", "_") + "_" + 
                         new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date()) + ".pdf";
        
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File pdfFile = new File(downloadsDir, fileName);
        
        try {
            FileOutputStream fos = new FileOutputStream(pdfFile);
            pdfDocument.writeTo(fos);
            fos.close();
            pdfDocument.close();
            return pdfFile.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            pdfDocument.close();
            return null;
        }
    }
}