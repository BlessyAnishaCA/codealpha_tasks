import java.util.ArrayList;
import java.util.List;

/**
 * Student.java
 * Represents a single student with name and list of grades.
 */
public class Student {

    private String name;
    private List<Double> grades;

    public Student(String name) {
        this.name   = name;
        this.grades = new ArrayList<>();
    }

    // ── Getters ──────────────────────────────────────────────────────
    public String getName() { return name; }

    public List<Double> getGrades() { return grades; }

    // ── Grade operations ─────────────────────────────────────────────
    public void addGrade(double grade) {
        if (grade < 0 || grade > 100)
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        grades.add(grade);
    }

    public double getAverage() {
        if (grades.isEmpty()) return 0.0;
        double sum = 0;
        for (double g : grades) sum += g;
        return sum / grades.size();
    }

    public double getHighest() {
        if (grades.isEmpty()) return 0.0;
        double max = grades.get(0);
        for (double g : grades) if (g > max) max = g;
        return max;
    }

    public double getLowest() {
        if (grades.isEmpty()) return 0.0;
        double min = grades.get(0);
        for (double g : grades) if (g < min) min = g;
        return min;
    }

    // ── Letter grade helper ───────────────────────────────────────────
    public static String getLetterGrade(double avg) {
        if (avg >= 90) return "A";
        if (avg >= 80) return "B";
        if (avg >= 70) return "C";
        if (avg >= 60) return "D";
        return "F";
    }

    // ── Pass/Fail ─────────────────────────────────────────────────────
    public boolean isPassing() {
        return getAverage() >= 50.0;
    }

    @Override
    public String toString() {
        return String.format("Student[name=%s, grades=%s, avg=%.2f]",
                name, grades, getAverage());
    }
}
