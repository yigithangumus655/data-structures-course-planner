package planner.model;

import java.util.Objects;

public class PrerequisiteEdge {
    private final String prerequisiteCode;
    private final String courseCode;

    public PrerequisiteEdge(String prerequisiteCode, String courseCode) {
        if (prerequisiteCode == null || courseCode == null) {
            throw new IllegalArgumentException("Course codes cannot be null.");
        }
        this.prerequisiteCode = prerequisiteCode.trim().toUpperCase();
        this.courseCode = courseCode.trim().toUpperCase();
        if (this.prerequisiteCode.equals(this.courseCode)) {
            throw new IllegalArgumentException("A course cannot be a prerequisite for itself: " + courseCode);
        }
    }

    public String getPrerequisiteCode() {
        return prerequisiteCode;
    }

    public String getCourseCode() {
        return courseCode;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PrerequisiteEdge that)) return false;
        return prerequisiteCode.equals(that.prerequisiteCode) && courseCode.equals(that.courseCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(prerequisiteCode, courseCode);
    }

    @Override
    public String toString() {
        return prerequisiteCode + " -> " + courseCode;
    }
}
