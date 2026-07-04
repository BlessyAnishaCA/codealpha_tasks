import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * GradeTracker.java  — CodeAlpha Task 1: Student Grade Tracker
 * ─────────────────────────────────────────────────────────────
 * Console-based Java program to:
 *   • Add students and their grades
 *   • Calculate average, highest, lowest scores
 *   • Display a full summary report
 *
 * Usage:  javac *.java && java GradeTracker
 */
public class GradeTracker {

    // ── Colours for terminal output ───────────────────────────────────
    static final String RESET  = "\033[0m";
    static final String BOLD   = "\033[1m";
    static final String RED    = "\033[31m";
    static final String GREEN  = "\033[32m";
    static final String YELLOW = "\033[33m";
    static final String CYAN   = "\033[36m";
    static final String BLUE   = "\033[34m";
    static final String PURPLE = "\033[35m";

    // ── Data store ────────────────────────────────────────────────────
    static List<Student> students = new ArrayList<>();
    static Scanner scanner = new Scanner(System.in);

    // ─────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        printBanner();
        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addStudent();
                case "2" -> addGradesToStudent();
                case "3" -> viewAllStudents();
                case "4" -> printSummaryReport();
                case "5" -> searchStudent();
                case "6" -> deleteStudent();
                case "7" -> { running = false; printBye(); }
                default  -> print(RED + "  Invalid option. Please enter 1–7." + RESET);
            }
        }
        scanner.close();
    }

    // ══════════════════════════════════════════════════════════════════
    // MENU & BANNER
    // ══════════════════════════════════════════════════════════════════

    static void printBanner() {
        System.out.println();
        System.out.println(BOLD + CYAN +
            "  ╔══════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + CYAN +
            "  ║      🎓 Student Grade Tracker v1.0           ║" + RESET);
        System.out.println(BOLD + CYAN +
            "  ║         CodeAlpha Java Internship Task        ║" + RESET);
        System.out.println(BOLD + CYAN +
            "  ╚══════════════════════════════════════════════╝" + RESET);
        System.out.println();
    }

    static void printMenu() {
        System.out.println();
        System.out.println(BOLD + "  ┌─────────────────────────────┐" + RESET);
        System.out.println(BOLD + "  │         MAIN MENU           │" + RESET);
        System.out.println(BOLD + "  ├─────────────────────────────┤" + RESET);
        System.out.println("  │  " + GREEN  + "1" + RESET + "  Add New Student            │");
        System.out.println("  │  " + GREEN  + "2" + RESET + "  Add Grades to Student      │");
        System.out.println("  │  " + YELLOW + "3" + RESET + "  View All Students          │");
        System.out.println("  │  " + YELLOW + "4" + RESET + "  Full Summary Report        │");
        System.out.println("  │  " + CYAN   + "5" + RESET + "  Search Student             │");
        System.out.println("  │  " + RED    + "6" + RESET + "  Delete Student             │");
        System.out.println("  │  " + PURPLE + "7" + RESET + "  Exit                       │");
        System.out.println(BOLD + "  └─────────────────────────────┘" + RESET);
        System.out.print("  Enter choice: ");
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 1 — Add Student
    // ══════════════════════════════════════════════════════════════════

    static void addStudent() {
        System.out.print("\n  Enter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) { print(RED + "  Name cannot be empty." + RESET); return; }

        // Check for duplicate
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) {
                print(RED + "  Student '" + name + "' already exists." + RESET);
                return;
            }
        }

        students.add(new Student(name));
        print(GREEN + "  ✅ Student '" + name + "' added successfully!" + RESET);
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 2 — Add Grades
    // ══════════════════════════════════════════════════════════════════

    static void addGradesToStudent() {
        if (students.isEmpty()) { print(RED + "  No students found. Add a student first." + RESET); return; }

        System.out.print("\n  Enter student name: ");
        String name = scanner.nextLine().trim();
        Student student = findStudent(name);

        if (student == null) { print(RED + "  Student not found." + RESET); return; }

        System.out.print("  How many grades to add? ");
        int count;
        try { count = Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { print(RED + "  Invalid number." + RESET); return; }

        for (int i = 1; i <= count; i++) {
            System.out.print("  Enter grade " + i + " (0–100): ");
            try {
                double grade = Double.parseDouble(scanner.nextLine().trim());
                student.addGrade(grade);
                print(GREEN + "  ✅ Grade " + grade + " added." + RESET);
            } catch (NumberFormatException e) {
                print(RED + "  Invalid grade — skipped." + RESET);
            } catch (IllegalArgumentException e) {
                print(RED + "  " + e.getMessage() + " — skipped." + RESET);
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 3 — View All Students
    // ══════════════════════════════════════════════════════════════════

    static void viewAllStudents() {
        if (students.isEmpty()) { print(RED + "\n  No students found." + RESET); return; }

        System.out.println();
        printLine('─', 60);
        System.out.printf(BOLD + "  %-20s %-10s %-10s %-10s %-6s%n" + RESET,
                "NAME", "AVERAGE", "HIGHEST", "LOWEST", "GRADE");
        printLine('─', 60);

        for (Student s : students) {
            String letter = Student.getLetterGrade(s.getAverage());
            String status = s.isPassing() ? GREEN + "PASS" + RESET : RED + "FAIL" + RESET;
            String gradeColour = gradeColour(s.getAverage());

            System.out.printf("  %-20s " + gradeColour + "%-10.2f" + RESET +
                    " %-10.2f %-10.2f %s (%s)%n",
                    s.getName(),
                    s.getAverage(),
                    s.getHighest(),
                    s.getLowest(),
                    letter,
                    status
            );
        }
        printLine('─', 60);
        System.out.println("  Total students: " + BOLD + students.size() + RESET);
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 4 — Full Summary Report
    // ══════════════════════════════════════════════════════════════════

    static void printSummaryReport() {
        if (students.isEmpty()) { print(RED + "\n  No students found." + RESET); return; }

        // Class-wide stats
        double classTotal = 0, classHigh = Double.MIN_VALUE, classLow = Double.MAX_VALUE;
        Student topStudent = null, bottomStudent = null;
        int passing = 0, failing = 0;

        for (Student s : students) {
            double avg = s.getAverage();
            classTotal += avg;
            if (avg > classHigh) { classHigh = avg; topStudent = s; }
            if (avg < classLow)  { classLow  = avg; bottomStudent = s; }
            if (s.isPassing()) passing++; else failing++;
        }
        double classAvg = classTotal / students.size();

        System.out.println();
        System.out.println(BOLD + CYAN + "  ╔══════════════════════════════════════════════╗" + RESET);
        System.out.println(BOLD + CYAN + "  ║           📊 FULL SUMMARY REPORT             ║" + RESET);
        System.out.println(BOLD + CYAN + "  ╚══════════════════════════════════════════════╝" + RESET);

        // Per-student detail
        for (Student s : students) {
            System.out.println();
            System.out.println(BOLD + "  Student : " + CYAN + s.getName() + RESET);
            System.out.println("  Grades  : " + s.getGrades());
            System.out.printf ("  Average : " + gradeColour(s.getAverage()) + "%.2f" + RESET + " (%s)%n",
                    s.getAverage(), Student.getLetterGrade(s.getAverage()));
            System.out.printf ("  Highest : " + GREEN  + "%.2f%n" + RESET, s.getHighest());
            System.out.printf ("  Lowest  : " + RED    + "%.2f%n" + RESET, s.getLowest());
            System.out.println("  Status  : " + (s.isPassing() ? GREEN + "✅ PASS" : RED + "❌ FAIL") + RESET);
            printLine('·', 50);
        }

        // Class summary
        System.out.println();
        System.out.println(BOLD + "  ── CLASS STATISTICS ──────────────────────────" + RESET);
        System.out.printf ("  Total Students  : %d%n", students.size());
        System.out.printf ("  Class Average   : " + gradeColour(classAvg) + "%.2f (%s)%n" + RESET,
                classAvg, Student.getLetterGrade(classAvg));
        System.out.printf ("  Highest Average : " + GREEN + "%.2f — %s%n" + RESET,
                classHigh, topStudent != null ? topStudent.getName() : "N/A");
        System.out.printf ("  Lowest Average  : " + RED + "%.2f — %s%n" + RESET,
                classLow, bottomStudent != null ? bottomStudent.getName() : "N/A");
        System.out.printf ("  Passing         : " + GREEN + "%d students%n" + RESET, passing);
        System.out.printf ("  Failing         : " + RED   + "%d students%n" + RESET, failing);

        // Grade distribution
        System.out.println();
        System.out.println(BOLD + "  ── GRADE DISTRIBUTION ────────────────────────" + RESET);
        printGradeBar("A (90–100)", countGrade(90, 100));
        printGradeBar("B (80–89) ", countGrade(80, 89));
        printGradeBar("C (70–79) ", countGrade(70, 79));
        printGradeBar("D (60–69) ", countGrade(60, 69));
        printGradeBar("F (0–59)  ", countGrade(0,  59));
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 5 — Search Student
    // ══════════════════════════════════════════════════════════════════

    static void searchStudent() {
        System.out.print("\n  Enter student name to search: ");
        String name = scanner.nextLine().trim();
        Student s = findStudent(name);

        if (s == null) { print(RED + "  Student not found." + RESET); return; }

        System.out.println();
        System.out.println(BOLD + "  ── Student Found ──────────────────────────────" + RESET);
        System.out.println("  Name    : " + BOLD + CYAN + s.getName() + RESET);
        System.out.println("  Grades  : " + s.getGrades());
        System.out.printf ("  Average : " + gradeColour(s.getAverage()) + "%.2f (%s)%n" + RESET,
                s.getAverage(), Student.getLetterGrade(s.getAverage()));
        System.out.printf ("  Highest : " + GREEN + "%.2f%n" + RESET, s.getHighest());
        System.out.printf ("  Lowest  : " + RED   + "%.2f%n" + RESET, s.getLowest());
        System.out.println("  Status  : " + (s.isPassing() ? GREEN + "✅ PASS" : RED + "❌ FAIL") + RESET);
    }

    // ══════════════════════════════════════════════════════════════════
    // OPTION 6 — Delete Student
    // ══════════════════════════════════════════════════════════════════

    static void deleteStudent() {
        System.out.print("\n  Enter student name to delete: ");
        String name = scanner.nextLine().trim();
        Student s = findStudent(name);

        if (s == null) { print(RED + "  Student not found." + RESET); return; }

        System.out.print("  Are you sure you want to delete '" + name + "'? (yes/no): ");
        String confirm = scanner.nextLine().trim();
        if (confirm.equalsIgnoreCase("yes")) {
            students.remove(s);
            print(GREEN + "  ✅ Student '" + name + "' deleted." + RESET);
        } else {
            print(YELLOW + "  Cancelled." + RESET);
        }
    }

    // ══════════════════════════════════════════════════════════════════
    // HELPERS
    // ══════════════════════════════════════════════════════════════════

    static Student findStudent(String name) {
        for (Student s : students)
            if (s.getName().equalsIgnoreCase(name)) return s;
        return null;
    }

    static void print(String msg) { System.out.println("\n" + msg); }

    static void printLine(char c, int n) {
        System.out.println("  " + String.valueOf(c).repeat(n));
    }

    static String gradeColour(double avg) {
        if (avg >= 80) return GREEN;
        if (avg >= 60) return YELLOW;
        return RED;
    }

    static long countGrade(double min, double max) {
        return students.stream()
                .filter(s -> s.getAverage() >= min && s.getAverage() <= max)
                .count();
    }

    static void printGradeBar(String label, long count) {
        String bar = "█".repeat((int) count * 3);
        System.out.printf("  %s │ %s %d%n", label, bar.isEmpty() ? "" : CYAN + bar + RESET, count);
    }

    static void printBye() {
        System.out.println();
        System.out.println(BOLD + GREEN + "  Thank you for using Student Grade Tracker!" + RESET);
        System.out.println(BOLD + GREEN + "  — CodeAlpha Internship Project" + RESET);
        System.out.println();
    }
}
