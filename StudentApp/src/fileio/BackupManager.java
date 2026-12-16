package fileio;

import java.io.*;
import java.util.*;
import model.Student;

/**
 * Binary backup (purana DataStorage). BYTE streams use hoti hain.
 * Format same rakha hai, isliye purani student_data.dat bhi restore ho jayegi.
 */
public class BackupManager {

    public static void save(List<Student> students, String fileName) throws IOException {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(new FileOutputStream(fileName)))) {

            out.writeInt(students.size());                 // total students
            for (Student s : students) {
                out.writeInt(s.getId());
                out.writeUTF(s.getName());
                out.writeInt(s.getMarks().size());         // total subjects
                for (Map.Entry<String, Double> e : s.getMarks().entrySet()) {
                    out.writeUTF(e.getKey());
                    out.writeDouble(e.getValue());
                }
            }
        }
    }

    public static List<Student> load(String fileName) throws IOException {
        List<Student> students = new ArrayList<>();

        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(new FileInputStream(fileName)))) {

            int total = in.readInt();
            for (int i = 0; i < total; i++) {              // jis order mein likha, usi mein padho
                Student s = new Student(in.readInt(), in.readUTF());
                int subjects = in.readInt();
                for (int j = 0; j < subjects; j++) {
                    s.addMarks(in.readUTF(), in.readDouble());
                }
                students.add(s);
            }
        }
        return students;
    }
}
