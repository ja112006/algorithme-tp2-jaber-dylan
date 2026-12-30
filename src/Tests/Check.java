package Tests;

/** Mini-framework d'assertions (aucune dépendance externe, pas besoin de JUnit). */
public class Check {
    private static int passed = 0;
    private static int failed = 0;

    public static void that(boolean condition, String message) {
        if (condition) {
            passed++;
        } else {
            failed++;
            System.out.println("  ÉCHEC : " + message);
        }
    }

    public static void equal(long expected, long actual, String message) {
        that(expected == actual, message + " (attendu " + expected + ", obtenu " + actual + ")");
    }

    public static void equal(double expected, double actual, double eps, String message) {
        that(Math.abs(expected - actual) <= eps, message + " (attendu " + expected + ", obtenu " + actual + ")");
    }

    public static void throwsIllegalArgument(Runnable r, String message) {
        try {
            r.run();
            that(false, message + " (exception attendue)");
        } catch (IllegalArgumentException e) {
            that(true, message);
        }
    }

    public static void section(String title) {
        System.out.println("== " + title);
    }

    public static int failures() { return failed; }

    public static int passes() { return passed; }
}
