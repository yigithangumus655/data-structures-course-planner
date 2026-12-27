package planner.algo;

import edu.princeton.cs.algs4.DepthFirstOrder;
import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.DirectedCycle;
import planner.data.CurriculumGenerator;
import planner.graph.CourseGraph;

import java.util.ArrayList;
import java.util.List;

public class BenchmarkRunner {

    public static class BenchmarkResult {
        public final int courses;
        public final int prerequisites;
        public final double dfsMillis;
        public final double kahnMillis;
        public final boolean dfsValid;
        public final boolean kahnValid;

        public BenchmarkResult(int courses, int prerequisites, double dfsMillis, double kahnMillis,
                               boolean dfsValid, boolean kahnValid) {
            this.courses = courses;
            this.prerequisites = prerequisites;
            this.dfsMillis = dfsMillis;
            this.kahnMillis = kahnMillis;
            this.dfsValid = dfsValid;
            this.kahnValid = kahnValid;
        }
    }

    public static List<BenchmarkResult> runScalingBenchmark(int[] sizes, int runsPerSize) {
        List<BenchmarkResult> results = new ArrayList<>();
        long seed = 20261227L;

        for (int n : sizes) {
            int edgesTarget = Math.max(n * 2, n + 10);
            CourseGraph graph = CurriculumGenerator.generateDAG(n, edgesTarget, seed + n);
            Digraph g = graph.getDigraph();

            long dfsTotalNs = 0;
            long kahnTotalNs = 0;
            boolean dfsOk = true;
            boolean kahnOk = true;

            DirectedCycle warmupCycle = new DirectedCycle(g);
            if (!warmupCycle.hasCycle()) {
                new DepthFirstOrder(g).reversePost();
                new KahnTopologicalSort(g);
            }

            for (int r = 0; r < runsPerSize; r++) {
                long t0 = System.nanoTime();
                DirectedCycle dc = new DirectedCycle(g);
                List<Integer> dfsOrder = new ArrayList<>();
                if (!dc.hasCycle()) {
                    DepthFirstOrder dfo = new DepthFirstOrder(g);
                    for (int v : dfo.reversePost()) {
                        dfsOrder.add(v);
                    }
                } else {
                    dfsOk = false;
                }
                long t1 = System.nanoTime();
                dfsTotalNs += (t1 - t0);

                long t2 = System.nanoTime();
                KahnTopologicalSort kahn = new KahnTopologicalSort(g);
                long t3 = System.nanoTime();
                kahnTotalNs += (t3 - t2);

                if (!kahn.hasOrder() || dfsOrder.size() != g.V()) {
                    kahnOk = false;
                }
            }

            results.add(new BenchmarkResult(
                    n,
                    g.E(),
                    dfsTotalNs / (runsPerSize * 1_000_000.0),
                    kahnTotalNs / (runsPerSize * 1_000_000.0),
                    dfsOk,
                    kahnOk
            ));
        }
        return results;
    }
}
