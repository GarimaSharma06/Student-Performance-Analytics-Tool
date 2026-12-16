package util;

import java.util.Scanner;
import java.util.function.Function;//ek input ko dusre mei convert krne
import java.util.function.Predicate;// condition check krne ke liye

/** Keyboard input lene ke saare methods. */
public class InputHelper {

    private final Scanner sc = new Scanner(System.in);

    public String readLine(String message) {
        System.out.print(message);
        if (!sc.hasNextLine()) {          // input band ho gaya (Ctrl+D / Ctrl+Z)
            System.out.println();
            System.exit(0);
        }
        return sc.nextLine().trim();
    }

    /**
     * GENERIC method: int ho ya double, ek hi loop.
     * parser = String ko number banata hai, rule = value sahi hai ya nahi.
     * T extends Number = bounded type (sirf numbers allowed).
     */
    private <T extends Number> T readNumber(String message, Function<String, T> parser,
                                            Predicate<T> rule, String error) {
        while (true) {
            try {
                T value = parser.apply(readLine(message));
                if (rule.test(value)) return value;
            } catch (NumberFormatException e) {
                // galat input: neeche error dikha kar dobara poochenge
            }
            System.out.println(error);
        }
    }

    public int readInt(String message) {
        return readNumber(message, Integer::parseInt, n -> true, "Enter a valid integer.");
    }

    public int readPositiveInt(String message) {
        return readNumber(message, Integer::parseInt, n -> n > 0, "Enter a number greater than 0.");
    }

    public double readMarks(String subject) {
        return readNumber("Enter marks for " + subject + ": ", Double::parseDouble,
                Validator::isValidMarks, "Marks must be a number between 0 and 100.");
    }
}
