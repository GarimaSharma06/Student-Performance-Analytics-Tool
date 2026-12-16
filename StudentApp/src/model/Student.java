package model;

import java.util.*;

/**
 * MODEL class: ek student ka data aur uske result ke calculations.
 * Database ki 'students' + 'marks' table ki rows isi object mein convert hoti hain.
 */
public class Student {

    private final int id;
    private final String name;
    // LinkedHashMap: subjects usi order mein rehte hain jisme add kiye
    private final Map<String, Double> marks = new LinkedHashMap<>();

    public Student(int id, String name) {
        this.id = id;
        this.name = name;
    }

    // Subject pehle se ho (capital/small ignore karke) to marks update, warna naya add
    public void addMarks(String subject, double mark) {
        String existing = findSubject(subject);
        marks.put(existing != null ? existing : subject, mark);
    }

    // "java" likhne par bhi "Java" mil jayega; na mile to null
    public String findSubject(String subject) {
        for (String s : marks.keySet()) {
            if (s.equalsIgnoreCase(subject)) {
                return s;
            }
        }
        return null;
    }

    public int getId() { return id; }

    public String getName() { return name; }

    public Map<String, Double> getMarks() { return marks; }

    public double getTotalMarks() {
        double total = 0;
        for (double mark : marks.values()) {
            total += mark;
        }
        return total;
    }

    public double getPercentage() {
        return marks.isEmpty() ? 0 : getTotalMarks() / marks.size();
    }

    public String getGrade() {
        double p = getPercentage();
        if (p >= 90) return "A+";
        if (p >= 80) return "A";
        if (p >= 70) return "B";
        if (p >= 60) return "C";
        if (p >= 50) return "D";
        return "F";
    }

    // Map.Entry.comparingByValue() = marks ke hisaab se compare
    public String getHighestSubject() {
        if (marks.isEmpty()) return "-";
        return Collections.max(marks.entrySet(), Map.Entry.comparingByValue()).getKey();
    }

    public String getLowestSubject() {
        if (marks.isEmpty()) return "-";
        return Collections.min(marks.entrySet(), Map.Entry.comparingByValue()).getKey();
    }
}
