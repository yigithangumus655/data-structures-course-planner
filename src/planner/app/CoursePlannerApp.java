package planner.app;

import edu.princeton.cs.algs4.DepthFirstOrder;
import edu.princeton.cs.algs4.DirectedCycle;
import edu.princeton.cs.algs4.In;
import edu.princeton.cs.algs4.StdOut;
import planner.algo.BenchmarkRunner;
import planner.algo.KahnTopologicalSort;
import planner.data.CurriculumGenerator;
import planner.graph.CourseGraph;
import planner.model.Course;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class CoursePlannerApp {

    private final CourseGraph graph;

    public CoursePlannerApp() {
        this.graph = new CourseGraph();
    }

    public void loadFromFile(String path) {
        In in = new In(path);
        String section = "";
        while (in.hasNextLine()) {
            String line = in.nextLine().trim();
            if (line.isEmpty()) continue;
            if (line.startsWith("#")) {
                section = line;
                continue;
            }
            String[] parts = line.split(";");
            if ("# COURSES".equals(section) && parts.length >= 3) {
                graph.addCourse(new Course(parts[0], parts[1], Integer.parseInt(parts[2].trim())));
            } else if ("# PREREQUISITES".equals(section) && parts.length >= 2) {
                graph.addPrerequisite(parts[0], parts[1]);
            }
        }
    }

    private void printMenu() {
        StdOut.println("\n=== University Course Planner ===");
        StdOut.println("1. Load curriculum from file");
        StdOut.println("2. Generate synthetic curriculum CSV");
        StdOut.println("3. Add course");
        StdOut.println("4. Remove course");
        StdOut.println("5. Add prerequisite");
        StdOut.println("6. Remove prerequisite");
        StdOut.println("7. Show direct prerequisites of a course");
        StdOut.println("8. Show dependency graph (adjacency list)");
        StdOut.println("9. Check cycles");
        StdOut.println("10. Topological sort (DFS vs Kahn comparison)");
        StdOut.println("11. Check eligible courses from completed list");
        StdOut.println("12. Run scaling benchmark");
        StdOut.println("0. Exit");
        StdOut.print("Choice: ");
    }

    public void run(String[] args) {
        if (args.length > 0) {
            try {
                loadFromFile(args[0]);
                StdOut.println("Loaded dataset: " + graph.courseCount() + " courses, "
                        + graph.prerequisiteCount() + " prerequisites.");
            } catch (Exception e) {
                StdOut.println("Failed to load initial file: " + e.getMessage());
            }
        }

        Scanner scanner = new Scanner(System.in);
        while (true) {
            printMenu();
            String input = scanner.nextLine().trim();
            try {
                switch (input) {
                    case "1" -> {
                        StdOut.print("File path: ");
                        String path = scanner.nextLine().trim();
                        loadFromFile(path);
                        StdOut.println("Loaded " + graph.courseCount() + " courses.");
                    }
                    case "2" -> {
                        StdOut.print("Output CSV path: ");
                        String path = scanner.nextLine().trim();
                        StdOut.print("Course count (>=25): ");
                        int n = Integer.parseInt(scanner.nextLine().trim());
                        StdOut.print("Prerequisite count (>=40): ");
                        int m = Integer.parseInt(scanner.nextLine().trim());
                        CurriculumGenerator.writeCsvDataset(path, n, m, 42L);
                        StdOut.println("Wrote dataset to " + path);
                    }
                    case "3" -> {
                        StdOut.print("Code: ");
                        String code = scanner.nextLine();
                        StdOut.print("Title: ");
                        String title = scanner.nextLine();
                        StdOut.print("Credits: ");
                        int credits = Integer.parseInt(scanner.nextLine().trim());
                        graph.addCourse(new Course(code, title, credits));
                        StdOut.println("Course added.");
                    }
                    case "4" -> {
                        StdOut.print("Code to remove: ");
                        boolean removed = graph.removeCourse(scanner.nextLine());
                        StdOut.println(removed ? "Course removed." : "Course not found.");
                    }
                    case "5" -> {
                        StdOut.print("Prerequisite code: ");
                        String pre = scanner.nextLine();
                        StdOut.print("Course code: ");
                        String course = scanner.nextLine();
                        graph.addPrerequisite(pre, course);
                        StdOut.println("Prerequisite added.");
                    }
                    case "6" -> {
                        StdOut.print("Prerequisite code: ");
                        String pre = scanner.nextLine();
                        StdOut.print("Course code: ");
                        String course = scanner.nextLine();
                        boolean removed = graph.removePrerequisite(pre, course);
                        StdOut.println(removed ? "Prerequisite removed." : "Edge not found.");
                    }
                    case "7" -> {
                        StdOut.print("Course code: ");
                        List<String> prereqs = graph.getDirectPrerequisites(scanner.nextLine());
                        StdOut.println("Prerequisites: " + prereqs);
                    }
                    case "8" -> {
                        for (String line : graph.adjacencySummary()) {
                            StdOut.println(line);
                        }
                    }
                    case "9" -> {
                        List<String> cycle = graph.findCycle();
                        if (cycle.isEmpty()) {
                            StdOut.println("No circular prerequisites detected.");
                        } else {
                            StdOut.println("Cycle detected: " + String.join(" -> ", cycle));
                        }
                    }
                    case "10" -> compareTopologicalOrders();
                    case "11" -> {
                        StdOut.print("Completed course codes (comma-separated): ");
                        String raw = scanner.nextLine();
                        Set<String> completed = new HashSet<>();
                        for (String token : raw.split(",")) {
                            if (!token.isBlank()) completed.add(token.trim());
                        }
                        StdOut.println("Eligible courses: " + graph.getEligibleCourses(completed));
                    }
                    case "12" -> {
                        int[] sizes = {50, 150, 400, 1000};
                        List<BenchmarkRunner.BenchmarkResult> res = BenchmarkRunner.runScalingBenchmark(sizes, 5);
                        StdOut.printf("%-8s %-8s %-14s %-14s%n", "Courses", "Edges", "DFS (ms)", "Kahn (ms)");
                        for (BenchmarkRunner.BenchmarkResult r : res) {
                            StdOut.printf("%-8d %-8d %-14.4f %-14.4f%n", r.courses, r.prerequisites, r.dfsMillis, r.kahnMillis);
                        }
                    }
                    case "0" -> {
                        StdOut.println("Exiting.");
                        return;
                    }
                    default -> StdOut.println("Invalid option.");
                }
            } catch (Exception e) {
                StdOut.println("Error: " + e.getMessage());
            }
        }
    }

    private void compareTopologicalOrders() {
        DirectedCycle cycle = new DirectedCycle(graph.getDigraph());
        if (cycle.hasCycle()) {
            StdOut.println("Cannot compute topological order; cycle exists: " + graph.findCycle());
            return;
        }

        long t0 = System.nanoTime();
        DepthFirstOrder dfo = new DepthFirstOrder(graph.getDigraph());
        List<String> dfsOrder = new ArrayList<>();
        for (int v : dfo.reversePost()) {
            dfsOrder.add(graph.codeAt(v));
        }
        long t1 = System.nanoTime();

        long t2 = System.nanoTime();
        KahnTopologicalSort kahn = new KahnTopologicalSort(graph.getDigraph());
        List<String> kahnOrder = new ArrayList<>();
        for (int v : kahn.order()) {
            kahnOrder.add(graph.codeAt(v));
        }
        long t3 = System.nanoTime();

        StdOut.printf("DFS Reverse-Postorder (%.4f ms): %s%n", (t1 - t0) / 1_000_000.0, dfsOrder);
        StdOut.printf("Kahn Queue Sort       (%.4f ms): %s%n", (t3 - t2) / 1_000_000.0, kahnOrder);
    }

    public static void main(String[] args) {
        new CoursePlannerApp().run(args);
    }
}
