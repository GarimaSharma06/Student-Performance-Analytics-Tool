package fileio;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import model.Student;
import util.Validator;

/**
 * CSV export / import. CSV file Excel mein seedha khulti hai.
 * Character streams use hui hain (text file hai).
 */
public class CsvManager {

    private static final String HEADER = "id,name,subject,marks";

    // Har row = ek student ka ek subject. Is file ko wapas import bhi kar sakte hain.
    public static void exportMarks(List<Student> students, String fileName) throws IOException {
        try (PrintWriter out = writer(fileName)) {
            out.println(HEADER);
            for (Student s : students) {
                for (Map.Entry<String, Double> e : s.getMarks().entrySet()) {
                    out.println(s.getId() + "," + escape(s.getName()) + ","
                            + escape(e.getKey()) + "," + e.getValue());
                }
            }
            check(out, fileName);
        }
    }

    // Result sheet: list jis order mein aayegi wahi rank hogi
    public static void exportResults(List<Student> ranked, String fileName) throws IOException {
        try (PrintWriter out = writer(fileName)) {
            out.println("rank,id,name,total,percentage,grade");
            int rank = 1;
            for (Student s : ranked) {
                out.println(rank++ + "," + s.getId() + "," + escape(s.getName()) + ","
                        + s.getTotalMarks() + ","
                        + String.format(Locale.US, "%.2f", s.getPercentage()) + ","
                        + s.getGrade());
            }
            check(out, fileName);
        }
    }

    // CSV padho; galat rows skip karke unka line number 'errors' mein daalo
    public static List<Student> importMarks(String fileName, List<String> errors) throws IOException {
        Map<Integer, Student> map = new LinkedHashMap<>();

        try (BufferedReader in = new BufferedReader(
                new InputStreamReader(new FileInputStream(fileName), StandardCharsets.UTF_8))) {

            String header = in.readLine();
            // Excel kabhi file ke start mein invisible BOM character lagata hai
            if (header == null || !header.replace("﻿", "").trim().equalsIgnoreCase(HEADER)) {
                throw new IOException("Pehli line '" + HEADER + "' honi chahiye");
            }

            String line;
            int lineNo = 1;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;

                List<String> col = parseLine(line);
                try {
                    int id = Integer.parseInt(col.get(0).trim());
                    String name = col.get(1).trim();
                    String subject = col.get(2).trim();
                    double marks = Double.parseDouble(col.get(3).trim());

                    if (!Validator.isValidText(name) || !Validator.isValidText(subject)
                            || !Validator.isValidMarks(marks)) {
                        errors.add("Line " + lineNo + ": naam/subject/marks sahi nahi");
                        continue;
                    }
                    Student s = map.computeIfAbsent(id, k -> new Student(k, name));
                    if (!s.getName().equals(name)) {
                        errors.add("Line " + lineNo + ": ID " + id + " ke do alag naam hain");
                        continue;
                    }
                    s.addMarks(subject, marks);
                } catch (NumberFormatException | IndexOutOfBoundsException e) {
                    errors.add("Line " + lineNo + ": format galat hai");
                }
            }
        }
        return new ArrayList<>(map.values());
    }

    private static PrintWriter writer(String fileName) throws IOException {
        return new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(fileName), StandardCharsets.UTF_8));
    }

    // PrintWriter exception throw nahi karta, isliye khud check karna padta hai
    private static void check(PrintWriter out, String fileName) throws IOException {
        if (out.checkError()) throw new IOException("File likhne mein problem: " + fileName);
    }

    // Value mein comma ya quote ho to use "..." mein band karo
    private static String escape(String value) {
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    // Ek CSV line ko columns mein todna (quotes ke andar wala comma ignore)
    private static List<String> parseLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');      // "" matlab ek quote
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        result.add(current.toString());
        return result;
    }
}
