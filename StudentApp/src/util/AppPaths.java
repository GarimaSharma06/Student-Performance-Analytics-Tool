package util;

import java.io.File;

/**
 * Project folder dhoondhta hai (jahan db.properties rakhi hai),
 * taaki program kisi bhi folder se chalao to files mil jayein.
 */
public class AppPaths {

    private static final String CONFIG = "db.properties";

    // Pehle current folder aur uske upar, phir compiled classes ke folder aur uske upar
    public static File root() {
        File found = search(new File("").getAbsoluteFile());
        if (found != null) return found;
        try {
            File classes = new File(AppPaths.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI());
            found = search(classes);
            if (found != null) return found;
        } catch (Exception e) {
            // location nahi mili to neeche current folder return hoga
        }
        return new File("").getAbsoluteFile();
    }

    private static File search(File dir) {
        for (; dir != null; dir = dir.getParentFile()) {
            if (new File(dir, CONFIG).isFile()) return dir;
            File child = new File(dir, "StudentApp");      // ek folder bahar se chalaya ho
            if (new File(child, CONFIG).isFile()) return child;
        }
        return null;
    }

    public static File config() {
        return new File(root(), CONFIG);
    }

    // 'data' folder ke andar ki file ka poora path (folder na ho to ban jayega)
    public static String data(String fileName) {
        File dir = new File(root(), "data");
        dir.mkdirs();
        return new File(dir, fileName).getPath();
    }

    // User ka likha path: jaisa likha waisa na mile to project folder mein dhoondo
    public static String resolve(String path) {
        File f = new File(path);
        return (f.isAbsolute() || f.exists()) ? path : new File(root(), path).getPath();
    }
}
