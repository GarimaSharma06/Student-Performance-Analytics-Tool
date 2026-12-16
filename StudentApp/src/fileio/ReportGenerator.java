package fileio;

import java.io.*;
import java.util.Map;
import model.Student;
import util.AppPaths;

/** Ek student ki report banata hai aur .txt file mein save karta hai. */
public class ReportGenerator {

    public static String buildReport(Student s) {
        StringBuilder r = new StringBuilder();
        r.append("===== STUDENT PERFORMANCE REPORT =====\n");
        r.append("Student ID: ").append(s.getId()).append("\n");
        r.append("Student Name: ").append(s.getName()).append("\n");

        r.append("\nSubject-wise Marks:\n");
        for (Map.Entry<String, Double> e : s.getMarks().entrySet()) {
            r.append(e.getKey()).append(": ").append(e.getValue()).append("/100\n");
        }

        r.append("\nTotal Marks: ").append(s.getTotalMarks());
        r.append("\nPercentage: ").append(String.format("%.2f", s.getPercentage())).append("%");
        r.append("\nGrade: ").append(s.getGrade());
        r.append("\nHighest Scoring Subject: ").append(s.getHighestSubject());
        r.append("\nLowest Scoring Subject: ").append(s.getLowestSubject());
        r.append("\n======================================\n");
        return r.toString();
    }

    // FileWriter = character stream. Return: file ka naam
    public static String saveReport(Student s) throws IOException {
        String fileName = AppPaths.data("Report_" + s.getId() + ".txt");
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(buildReport(s));
        }
        return fileName;
    }
}
