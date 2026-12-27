package planner.graph;

import edu.princeton.cs.algs4.Bag;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedCycle;
import edu.princeton.cs.algs4.HashST;
import edu.princeton.cs.algs4.Queue;
import planner.model.Course;
import planner.model.PrerequisiteEdge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CourseGraph {
    private final HashST<String, Course> coursesByCode;
    private final HashST<String, Integer> codeToIndex;
    private final List<String> indexToCode;
    private final List<PrerequisiteEdge> edges;
    private Digraph digraph;

    public CourseGraph() {
        this.coursesByCode = new HashST<>();
        this.codeToIndex = new HashST<>();
        this.indexToCode = new ArrayList<>();
        this.edges = new ArrayList<>();
        this.digraph = new Digraph(0);
    }

    public void addCourse(Course course) {
        String code = course.getCode();
        if (coursesByCode.contains(code)) {
            throw new IllegalArgumentException("Duplicate course code: " + code);
        }
        coursesByCode.put(code, course);
        rebuildGraph();
    }

    public boolean removeCourse(String code) {
        String normalized = code.trim().toUpperCase();
        if (!coursesByCode.contains(normalized)) {
            return false;
        }
        coursesByCode.delete(normalized);
        edges.removeIf(e -> e.getPrerequisiteCode().equals(normalized) || e.getCourseCode().equals(normalized));
        rebuildGraph();
        return true;
    }

    public void addPrerequisite(String prerequisiteCode, String courseCode) {
        PrerequisiteEdge edge = new PrerequisiteEdge(prerequisiteCode, courseCode);
        if (!coursesByCode.contains(edge.getPrerequisiteCode()) || !coursesByCode.contains(edge.getCourseCode())) {
            throw new IllegalArgumentException("Both courses must exist before adding a prerequisite.");
        }
        if (!edges.contains(edge)) {
            edges.add(edge);
            rebuildGraph();
        }
    }

    public boolean removePrerequisite(String prerequisiteCode, String courseCode) {
        PrerequisiteEdge target = new PrerequisiteEdge(prerequisiteCode, courseCode);
        boolean removed = edges.remove(target);
        if (removed) {
            rebuildGraph();
        }
        return removed;
    }

    // algs4 Digraph has no edge-removal API, so the graph is rebuilt from stored courses and edges.
    private void rebuildGraph() {
        List<String> codes = new ArrayList<>();
        for (String code : coursesByCode.keys()) {
            codes.add(code);
        }
        Collections.sort(codes);

        codeToIndex.clear();
        indexToCode.clear();
        for (int i = 0; i < codes.size(); i++) {
            String code = codes.get(i);
            codeToIndex.put(code, i);
            indexToCode.add(code);
        }

        Digraph updated = new Digraph(codes.size());
        for (PrerequisiteEdge edge : edges) {
            Integer u = codeToIndex.get(edge.getPrerequisiteCode());
            Integer v = codeToIndex.get(edge.getCourseCode());
            if (u != null && v != null) {
                updated.addEdge(u, v);
            }
        }
        this.digraph = updated;
    }

    public Digraph getDigraph() {
        return digraph;
    }

    public int courseCount() {
        return coursesByCode.size();
    }

    public int prerequisiteCount() {
        return edges.size();
    }

    public Course getCourse(String code) {
        String normalized = code.trim().toUpperCase();
        return coursesByCode.contains(normalized) ? coursesByCode.get(normalized) : null;
    }

    public List<Course> getAllCoursesSorted() {
        List<Course> list = new ArrayList<>();
        for (String code : coursesByCode.keys()) {
            list.add(coursesByCode.get(code));
        }
        Collections.sort(list);
        return list;
    }

    public List<String> getDirectPrerequisites(String courseCode) {
        String normalized = courseCode.trim().toUpperCase();
        if (!codeToIndex.contains(normalized)) {
            throw new IllegalArgumentException("Unknown course: " + normalized);
        }
        int targetIdx = codeToIndex.get(normalized);
        List<String> prereqs = new ArrayList<>();
        for (int v = 0; v < digraph.V(); v++) {
            for (int w : digraph.adj(v)) {
                if (w == targetIdx) {
                    prereqs.add(indexToCode.get(v));
                }
            }
        }
        Collections.sort(prereqs);
        return prereqs;
    }

    public Bag<String> getDependents(String courseCode) {
        String normalized = courseCode.trim().toUpperCase();
        if (!codeToIndex.contains(normalized)) {
            throw new IllegalArgumentException("Unknown course: " + normalized);
        }
        int idx = codeToIndex.get(normalized);
        Bag<String> deps = new Bag<>();
        for (int w : digraph.adj(idx)) {
            deps.add(indexToCode.get(w));
        }
        return deps;
    }

    public List<String> findCycle() {
        DirectedCycle finder = new DirectedCycle(digraph);
        if (!finder.hasCycle()) {
            return Collections.emptyList();
        }
        List<String> cycleCodes = new ArrayList<>();
        for (int v : finder.cycle()) {
            cycleCodes.add(indexToCode.get(v));
        }
        return cycleCodes;
    }

    public List<String> getEligibleCourses(Set<String> completedCodes) {
        Set<String> completed = new HashSet<>();
        for (String c : completedCodes) {
            completed.add(c.trim().toUpperCase());
        }

        List<String> eligible = new ArrayList<>();
        for (Course course : getAllCoursesSorted()) {
            String code = course.getCode();
            if (completed.contains(code)) {
                continue;
            }
            List<String> prereqs = getDirectPrerequisites(code);
            if (completed.containsAll(prereqs)) {
                eligible.add(code);
            }
        }
        return eligible;
    }

    public String codeAt(int vertex) {
        return indexToCode.get(vertex);
    }

    public Queue<String> adjacencySummary() {
        Queue<String> lines = new Queue<>();
        for (Course course : getAllCoursesSorted()) {
            String code = course.getCode();
            int v = codeToIndex.get(code);
            StringBuilder sb = new StringBuilder(code).append(" -> ");
            boolean first = true;
            for (int w : digraph.adj(v)) {
                if (!first) sb.append(", ");
                sb.append(indexToCode.get(w));
                first = false;
            }
            if (first) sb.append("(none)");
            lines.enqueue(sb.toString());
        }
        return lines;
    }
}
