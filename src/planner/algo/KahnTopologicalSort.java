package planner.algo;

import edu.princeton.cs.algs4.Digraph;
import edu.princeton.cs.algs4.Queue;

import java.util.ArrayList;
import java.util.List;

public class KahnTopologicalSort {
    private final List<Integer> order;
    private final boolean isDAG;

    public KahnTopologicalSort(Digraph graph) {
        int vCount = graph.V();
        int[] inDegree = new int[vCount];

        for (int v = 0; v < vCount; v++) {
            for (int w : graph.adj(v)) {
                inDegree[w]++;
            }
        }

        Queue<Integer> readyQueue = new Queue<>();
        for (int v = 0; v < vCount; v++) {
            if (inDegree[v] == 0) {
                readyQueue.enqueue(v);
            }
        }

        List<Integer> result = new ArrayList<>(vCount);
        while (!readyQueue.isEmpty()) {
            int current = readyQueue.dequeue();
            result.add(current);

            for (int next : graph.adj(current)) {
                inDegree[next]--;
                if (inDegree[next] == 0) {
                    readyQueue.enqueue(next);
                }
            }
        }

        this.isDAG = (result.size() == vCount);
        this.order = this.isDAG ? result : List.of();
    }

    public boolean hasOrder() {
        return isDAG;
    }

    public List<Integer> order() {
        return order;
    }
}
