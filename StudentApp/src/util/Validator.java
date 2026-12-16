package util;

/** Validation ke rules ek jagah, taaki console aur file import dono same rule use karein. */
public class Validator {
//static->bina objt ke call kr skte 
    public static boolean isValidMarks(double marks) {
        return marks >= 0 && marks <= 100;       // NaN bhi yahan false hota hai
    }

    // Database column VARCHAR(100) hai
    public static boolean isValidText(String text) {
        return text != null && !text.trim().isEmpty() && text.trim().length() <= 100;
    }
}
