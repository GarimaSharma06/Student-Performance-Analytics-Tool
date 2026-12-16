package fileio;

import java.io.*;
import java.util.*;
import util.Validator;

/**
 * StreamTokenizer se text file ko word/number "tokens" mein padhta hai.
 * Har entry:  studentId "Subject Name" marks      Example:  101 "Java" 88
 */
public class MarksFileReader {

    // Ek entry ka data. record = chhoti data-only class (Java 16+)
    public record MarksEntry(int id, String subject, double marks) { }

    public static List<MarksEntry> read(String fileName) throws IOException {
        List<MarksEntry> list = new ArrayList<>();

        try (Reader reader = new BufferedReader(new FileReader(fileName))) {
            StreamTokenizer st = new StreamTokenizer(reader);

            while (st.nextToken() != StreamTokenizer.TT_EOF) {
                // 1) student id (number)
                if (st.ttype != StreamTokenizer.TT_NUMBER) throw error(st);
                int id = (int) st.nval;

                // 2) subject (quotes wala string ya single word)
                st.nextToken();
                if (st.ttype != '"' && st.ttype != StreamTokenizer.TT_WORD) throw error(st);
                String subject = st.sval;

                // 3) marks (number)
                st.nextToken();
                if (st.ttype != StreamTokenizer.TT_NUMBER
                        || !Validator.isValidMarks(st.nval)) throw error(st);

                if (!Validator.isValidText(subject)) throw error(st);
                list.add(new MarksEntry(id, subject, st.nval));
            }
        }
        return list;
    }

    private static IOException error(StreamTokenizer st) {
        return new IOException("Line " + st.lineno() + " ka format galat hai");
    }
}
