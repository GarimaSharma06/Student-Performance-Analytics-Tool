package ui;

import concurrency.BulkReportExporter;
import dao.StudentDAO;
import fileio.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import model.Student;
import service.PerformanceAnalyzer;
import util.AppPaths;
import util.InputHelper;
import util.Validator;

/** UI layer: menu dikhana aur user se baat karna. SQL yahan nahi, DAO mein hai. */
public class StudentMenu {

    // Custom functional interface: har menu option ek aisa action hai
    @FunctionalInterface
    private interface Action {
        void run() throws SQLException, IOException, InterruptedException;
    }

    private record MenuItem(String title, Action action) { }

    private final StudentDAO dao = new StudentDAO();
    private final InputHelper input = new InputHelper();
    private final List<MenuItem> menu = new ArrayList<>();

    public StudentMenu() {
        // this::addStudent = method reference (switch-case ki zaroorat nahi)
        menu.add(new MenuItem("Add Student", this::addStudent));
        menu.add(new MenuItem("Generate Student Report", this::generateReport));
        menu.add(new MenuItem("Display Student Rankings", this::showRankings));
        menu.add(new MenuItem("Display Class Analytics", this::showAnalytics));
        menu.add(new MenuItem("Search Student", this::searchStudent));
        menu.add(new MenuItem("Update Student Marks", this::updateMarks));
        menu.add(new MenuItem("Delete Student", this::deleteStudent));
        menu.add(new MenuItem("Download Marks (CSV)", this::exportMarksCsv));
        menu.add(new MenuItem("Download Result Sheet (CSV)", this::exportResultsCsv));
        menu.add(new MenuItem("Import Students from CSV", this::importCsv));
        menu.add(new MenuItem("Update Marks from Text File", this::updateFromTextFile));
        menu.add(new MenuItem("Generate All Reports (Threads)", this::allReports));
        menu.add(new MenuItem("Backup to .dat File", this::backup));
        menu.add(new MenuItem("Restore from .dat File", this::restore));
    }

    public void start() {
        while (true) {
            System.out.println("\n======================================");
            System.out.println(" STUDENT PERFORMANCE ANALYTICS TOOL");
            System.out.println("======================================");
            for (int i = 0; i < menu.size(); i++) {
                System.out.println((i + 1) + ". " + menu.get(i).title());
            }
            System.out.println("0. Exit");

            int choice = input.readInt("Enter your choice: ");
            if (choice == 0) {
                System.out.println("Thank you for using the system!");
                return;
            }
            if (choice < 1 || choice > menu.size()) {
                System.out.println("Invalid choice! Please try again.");
                continue;
            }
            // Exception handling ek hi jagah: error aaye to program band nahi hota
            try {
                menu.get(choice - 1).action().run();
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File error: " + e.getMessage());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Kaam beech mein ruk gaya.");
            }
        }
    }

    // ID poochho aur student lao; na mile to message + null
    private Student askStudent() throws SQLException {
        Student s = dao.findById(input.readInt("Enter Student ID: "));
        if (s == null) System.out.println("Student not found!");
        return s;
    }

    private void addStudent() throws SQLException {
        int id = input.readInt("Enter Student ID: ");
        if (dao.findById(id) != null) {
            System.out.println("Student ID already exists!");
            return;
        }
        String name = input.readLine("Enter Student Name: ");
        if (!Validator.isValidText(name)) {
            System.out.println("Name khali ya 100 characters se lamba nahi ho sakta.");
            return;
        }
        Student s = new Student(id, name);
        int n = input.readPositiveInt("Enter number of subjects: ");

        while (s.getMarks().size() < n) {
            String subject = input.readLine("Enter subject name: ");
            if (!Validator.isValidText(subject) || s.findSubject(subject) != null) {
                System.out.println("Invalid or duplicate subject. Try again.");
                continue;
            }
            s.addMarks(subject, input.readMarks(subject));
        }
        dao.add(s);
        System.out.println("Student added successfully!");
    }

    private void searchStudent() throws SQLException {
        Student s = askStudent();
        if (s != null) System.out.println("\n" + ReportGenerator.buildReport(s));
    }

    private void generateReport() throws SQLException, IOException {
        Student s = askStudent();
        if (s == null) return;
        System.out.println("\n" + ReportGenerator.buildReport(s));
        System.out.println("Report saved: " + ReportGenerator.saveReport(s));
    }

    private void updateMarks() throws SQLException {
        Student s = askStudent();
        if (s == null) return;
        System.out.println("Available Subjects: " + s.getMarks().keySet());
        String subject = s.findSubject(input.readLine("Enter subject to update: "));
        if (subject == null) {
            System.out.println("Subject not found!");
            return;
        }
        s.addMarks(subject, input.readMarks(subject));
        dao.update(s);
        System.out.printf("Updated! New Percentage: %.2f%%, Grade: %s%n",
                s.getPercentage(), s.getGrade());
    }

    private void deleteStudent() throws SQLException {
        Student s = askStudent();
        if (s == null) return;
        String confirm = input.readLine("Delete " + s.getName() + "? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            dao.delete(s.getId());
            System.out.println("Student deleted successfully!");
        } else {
            System.out.println("Deletion cancelled.");
        }
    }

    // Saare students lao; khali ho to message
    private List<Student> allStudents() throws SQLException {
        List<Student> list = dao.findAll();
        if (list.isEmpty()) System.out.println("No student records found.");
        return list;
    }

    private void showRankings() throws SQLException {
        List<Student> list = allStudents();
        if (list.isEmpty()) return;

        System.out.printf("%-6s %-20s %-12s %-6s%n", "Rank", "Name", "Percentage", "Grade");
        int rank = 1;
        for (Student s : PerformanceAnalyzer.getRankings(list)) {
            System.out.printf("%-6d %-20s %-12.2f %-6s%n",
                    rank++, s.getName(), s.getPercentage(), s.getGrade());
        }
    }

    private void showAnalytics() throws SQLException {
        List<Student> list = allStudents();
        if (list.isEmpty()) return;

        System.out.println("Total Students: " + list.size());
        System.out.printf("Class Average: %.2f%%%n", PerformanceAnalyzer.getClassAverage(list));
        PerformanceAnalyzer.printSubjectStatistics(list);
    }

    private void exportMarksCsv() throws SQLException, IOException {
        List<Student> list = allStudents();
        if (list.isEmpty()) return;
        String file = AppPaths.data("marks.csv");
        CsvManager.exportMarks(list, file);
        System.out.println("CSV ready: " + file);
    }

    private void exportResultsCsv() throws SQLException, IOException {
        List<Student> list = allStudents();
        if (list.isEmpty()) return;
        String file = AppPaths.data("results.csv");
        CsvManager.exportResults(PerformanceAnalyzer.getRankings(list), file);
        System.out.println("CSV ready: " + file);
    }

    private void importCsv() throws SQLException, IOException {
        String file = input.readLine("CSV file ka path (jaise data/sample_students.csv): ");
        List<String> errors = new ArrayList<>();
        List<Student> list = CsvManager.importMarks(AppPaths.resolve(file), errors);
        errors.forEach(System.out::println);          // method reference
        saveNewStudents(list);
    }

    // Jo ID pehle se database mein hai use skip karo (data overwrite na ho)
    private void saveNewStudents(List<Student> list) throws SQLException {
        int added = 0;
        for (Student s : list) {
            if (dao.findById(s.getId()) != null) {
                System.out.println("ID " + s.getId() + " pehle se hai, skip kiya.");
            } else {
                dao.add(s);
                added++;
            }
        }
        System.out.println(added + " students added.");
    }

    private void updateFromTextFile() throws SQLException, IOException {
        String file = input.readLine("Text file ka path (jaise data/sample_marks.txt): ");
        int count = 0;
        for (MarksFileReader.MarksEntry e : MarksFileReader.read(AppPaths.resolve(file))) {
            Student s = dao.findById(e.id());
            if (s == null) {
                System.out.println("ID " + e.id() + " nahi mila, skip kiya.");
                continue;
            }
            s.addMarks(e.subject(), e.marks());
            dao.update(s);
            count++;
        }
        System.out.println(count + " entries updated.");
    }

    private void allReports() throws SQLException, InterruptedException {
        List<Student> list = allStudents();
        if (list.isEmpty()) return;
        System.out.println(BulkReportExporter.export(list) + " reports 'data' folder mein save hui.");
    }

    private void backup() throws SQLException, IOException {
        String file = AppPaths.data("student_data.dat");
        BackupManager.save(dao.findAll(), file);
        System.out.println("Backup saved: " + file);
    }

    private void restore() throws SQLException, IOException {
        saveNewStudents(BackupManager.load(AppPaths.data("student_data.dat")));
    }
}
