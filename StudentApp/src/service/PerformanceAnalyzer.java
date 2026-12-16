package service;

import java.util.*;
import model.Student;//student class access 

/**
 * Rankings aur statistics. Stream API use nahi kiya, sirf Collections + Lambda.
 * '? extends Student' = wildcard: Student ya uski child class ki koi bhi list.
 */
public class PerformanceAnalyzer {

    public static List<Student> getRankings(List<? extends Student> students) {
        List<Student> ranked = new ArrayList<>(students);   // original list safe rahe

        // Percentage zyada wala pehle; barabar ho to naam se
        ranked.sort(Comparator.comparingDouble(Student::getPercentage)  // method reference
                              .reversed()
                              .thenComparing(Student::getName));
        return ranked;
    }

    public static double getClassAverage(List<? extends Student> students) {
        if (students.isEmpty()) return 0;

        double total = 0;
        for (Student s : students) {
            total += s.getPercentage();
        }
        return total / students.size();
    }

    public static void printSubjectStatistics(List<? extends Student> students) {
        // subject -> us subject ke saare marks (TreeMap = A to Z order)
        Map<String, List<Double>> bySubject = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);

        for (Student s : students) {
            // lambda: map ke har (subject, mark) ke liye chalega
            s.getMarks().forEach((subject, mark) ->
                    bySubject.computeIfAbsent(subject, k -> new ArrayList<>()).add(mark));
        }//agr koi subject 1st tym aaya h to uske empty list bnakar marks add krega

        bySubject.forEach((subject, list) -> {
            double total = 0;
            for (double m : list) total += m;

            System.out.println("\nSubject: " + subject);
            System.out.printf("Average: %.2f%n", total / list.size());
            System.out.println("Highest: " + Collections.max(list));
            System.out.println("Lowest : " + Collections.min(list));
        });
    }
}
