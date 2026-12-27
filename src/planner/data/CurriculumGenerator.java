package planner.data;

import edu.princeton.cs.algs4.Out;
import planner.graph.CourseGraph;
import planner.model.Course;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CurriculumGenerator {

    public static CourseGraph generateDAG(int courseCount, int edgeCount, long seed) {
        CourseGraph graph = new CourseGraph();
        List<String> codes = new ArrayList<>(courseCount);

        for (int i = 0; i < courseCount; i++) {
            String code = String.format("CS%03d", 100 + i);
            codes.add(code);
            int credits = 3 + (i % 4);
            graph.addCourse(new Course(code, "Module " + (i + 1), credits));
        }

        Random rng = new Random(seed);
        int added = 0;
        int attempts = 0;
        int maxAttempts = edgeCount * 20 + 100;

        while (added < edgeCount && attempts < maxAttempts) {
            attempts++;
            int u = rng.nextInt(courseCount);
            int v = rng.nextInt(courseCount);
            if (u < v) {
                try {
                    int before = graph.prerequisiteCount();
                    graph.addPrerequisite(codes.get(u), codes.get(v));
                    if (graph.prerequisiteCount() > before) {
                        added++;
                    }
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return graph;
    }

    public static void writeCsvDataset(String filePath, int courseCount, int edgeCount, long seed) {
        CourseGraph graph = generateDAG(courseCount, edgeCount, seed);
        Out out = new Out(filePath);
        out.println("# COURSES");
        for (Course c : graph.getAllCoursesSorted()) {
            out.println(c.getCode() + ";" + c.getTitle() + ";" + c.getCredits());
        }
        out.println("# PREREQUISITES");
        for (String line : graph.adjacencySummary()) {
            if (!line.endsWith("(none)")) {
                String[] parts = line.split(" -> ");
                String prereq = parts[0].trim();
                String[] targets = parts[1].split(",");
                for (String t : targets) {
                    out.println(prereq + ";" + t.trim());
                }
            }
        }
        out.close();
    }
}
