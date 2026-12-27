package planner.test;

import edu.princeton.cs.algs4.StdOut;
import planner.algo.BenchmarkRunner;
import planner.algo.KahnTopologicalSort;
import planner.data.CurriculumGenerator;
import planner.graph.CourseGraph;
import planner.model.Course;

import java.util.List;
import java.util.Set;

public class CoursePlannerTest {

    public static void main(String[] args) {
        testValidDagAndEligibility();
        testCycleDetection();
        testEdgeAndCourseRemoval();
        testInvalidAndDuplicateInputs();
        testMinimumDatasetAndBenchmark();
        StdOut.println("All test cases passed.");
    }

    private static void testValidDagAndEligibility() {
        CourseGraph g = new CourseGraph();
        g.addCourse(new Course("CS101", "Intro to Programming", 6));
        g.addCourse(new Course("MATH101", "Calculus I", 6));
        g.addCourse(new Course("CS201", "Data Structures", 6));
        g.addCourse(new Course("CS301", "Algorithms", 6));

        g.addPrerequisite("CS101", "CS201");
        g.addPrerequisite("MATH101", "CS201");
        g.addPrerequisite("CS201", "CS301");

        KahnTopologicalSort kahn = new KahnTopologicalSort(g.getDigraph());
        assert kahn.hasOrder() && kahn.order().size() == 4 : "Expected valid topological order";

        List<String> eligibleAfterCs101 = g.getEligibleCourses(Set.of("CS101"));
        assert eligibleAfterCs101.contains("MATH101") && !eligibleAfterCs101.contains("CS201");

        List<String> eligibleAfterBoth = g.getEligibleCourses(Set.of("CS101", "MATH101"));
        assert eligibleAfterBoth.contains("CS201");
    }

    private static void testCycleDetection() {
        CourseGraph g = new CourseGraph();
        g.addCourse(new Course("A", "Course A", 3));
        g.addCourse(new Course("B", "Course B", 3));
        g.addPrerequisite("A", "B");
        g.addPrerequisite("B", "A");

        assert !g.findCycle().isEmpty() : "Expected cycle detection";
        KahnTopologicalSort kahn = new KahnTopologicalSort(g.getDigraph());
        assert !kahn.hasOrder() : "Kahn should report no valid order on cyclic graph";
    }

    private static void testEdgeAndCourseRemoval() {
        CourseGraph g = new CourseGraph();
        g.addCourse(new Course("C1", "One", 3));
        g.addCourse(new Course("C2", "Two", 3));
        g.addPrerequisite("C1", "C2");
        assert g.removePrerequisite("C1", "C2");
        assert g.prerequisiteCount() == 0;
        assert g.removeCourse("C2");
        assert g.courseCount() == 1;
    }

    private static void testInvalidAndDuplicateInputs() {
        CourseGraph g = new CourseGraph();
        g.addCourse(new Course("X1", "Base", 3));
        boolean duplicateThrown = false;
        try {
            g.addCourse(new Course("X1", "Dup", 3));
        } catch (IllegalArgumentException e) {
            duplicateThrown = true;
        }
        assert duplicateThrown : "Duplicate course should throw";
    }

    private static void testMinimumDatasetAndBenchmark() {
        CourseGraph g = CurriculumGenerator.generateDAG(30, 50, 99L);
        assert g.courseCount() == 30 && g.prerequisiteCount() >= 40;

        List<BenchmarkRunner.BenchmarkResult> results =
                BenchmarkRunner.runScalingBenchmark(new int[]{30, 100, 250}, 3);
        assert results.size() == 3;
    }
}
