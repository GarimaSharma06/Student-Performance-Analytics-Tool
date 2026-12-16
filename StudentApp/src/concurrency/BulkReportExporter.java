package concurrency;

import fileio.ReportGenerator;
import java.io.IOException;
import java.util.List;
import model.Student;

/**
 * PRODUCER-CONSUMER: ek thread students queue mein daalta hai,
 * doosra thread nikaal kar unki report file banata hai.
 */
public class BulkReportExporter {

    public static int export(List<Student> students) throws InterruptedException {
        ReportQueue<Student> queue = new ReportQueue<>(3);
        int[] saved = {0};   // array isliye kyunki lambda ke andar local variable badal nahi sakte

        Thread producer = new Thread(() -> {
            try {
                for (Student s : students) {
                    queue.put(s);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                queue.close();   // consumer ko batao ki ab aur data nahi aayega
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                Student s;
                while ((s = queue.take()) != null) {
                    try {
                        ReportGenerator.saveReport(s);
                        saved[0]++;
                    } catch (IOException e) {
                        System.out.println("Report fail (ID " + s.getId() + "): " + e.getMessage());
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();
        producer.join();   // main thread dono ke khatam hone ka wait karta hai
        consumer.join();
        return saved[0];
    }
}
