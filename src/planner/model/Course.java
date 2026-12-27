package planner.model;

import java.util.Objects;

public class Course implements Comparable<Course> {
    private final String code;
    private String title;
    private int credits;

    public Course(String code, String title, int credits) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be empty.");
        }
        if (credits <= 0) {
            throw new IllegalArgumentException("Credits must be positive.");
        }
        this.code = code.trim().toUpperCase();
        this.title = (title == null || title.isBlank()) ? this.code : title.trim();
        this.credits = credits;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public int getCredits() {
        return credits;
    }

    public void setTitle(String title) {
        if (title != null && !title.isBlank()) {
            this.title = title.trim();
        }
    }

    public void setCredits(int credits) {
        if (credits > 0) {
            this.credits = credits;
        }
    }

    @Override
    public int compareTo(Course other) {
        return this.code.compareTo(other.code);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course course)) return false;
        return code.equals(course.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    @Override
    public String toString() {
        return code + " - " + title + " (" + credits + " ECTS)";
    }
}
