
/**
 * Student ID: w2149607/20240244
 * Name:       Venuja Hansith
 * Module:     5SENG003W Algorithms – Coursework 2025/26
 */

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class AcyclicityChecker {

    public static class Result {
        public final boolean acyclic;
        public final List<Integer> cycle;

        private Result(boolean acyclic, List<Integer> cycle) {
            this.acyclic = acyclic;
            this.cycle = cycle;
        }
    }

    public static Result check(DirectedGraph graph, boolean verbose) {

        int totalVertices = graph.vertexCount();

        Deque<Integer> sinkQueue = new ArrayDeque<>();

        for (int v : graph.getVertices()) {
            if (graph.getOutgoing(v).isEmpty()) {
                sinkQueue.add(v);
            }
        }

        if (verbose) {
            System.out.println("=== Sink Elimination Algorithm ===");
            System.out.println("Graph has " + totalVertices + " vertices.");
            System.out.println("Initial sinks: " + sinkQueue);
            System.out.println();
        }

        int step = 1;

        // Keep track of the order in which sinks are eliminated
        List<Integer> eliminationOrder = new ArrayList<>();

        while (!sinkQueue.isEmpty()) {
            int sink = sinkQueue.poll();

            if (!graph.getVertices().contains(sink)) {
                continue;
            }

            if (verbose) {
                System.out.println("Step " + step + ": Eliminating sink " + sink);
            }

            // Remove the sink and get back any vertices that became sinks as a result
            List<Integer> newSinks = graph.removeVertex(sink);

            if (verbose && !newSinks.isEmpty()) {
                System.out.println("         -> New sinks revealed: " + newSinks);
            }

            // Add any newly created sinks to the queue so we process them next
            for (int ns : newSinks) {
                sinkQueue.add(ns);
            }

            eliminationOrder.add(sink);
            step++;
        }

        if (graph.isEmpty()) {
            if (verbose) {
                System.out.println();
                System.out.println("Graph is empty after " + (step - 1)
                        + " eliminations. Result: ACYCLIC (yes)");
                System.out.println("Elimination order: " + eliminationOrder);
            }
            return new Result(true, null);

        } else {
            // If there are still vertices left but no sinks, those remaining vertices must
            // form one or more cycles (every one of them has at least one outgoing edge, so
            // they keep pointing at each other).
            if (verbose) {
                System.out.println();
                System.out.println("No more sinks but " + graph.vertexCount()
                        + " vertices remain. Result: CYCLIC (no)");
                System.out.println("Sinks eliminated before stopping: " + eliminationOrder);
                System.out.println("Remaining vertices: " + graph.getVertices());
            }

            // Since every remaining vertex has outgoing edges, we can just follow edges
            // from any starting vertex and we'll inevitably loop back.
            List<Integer> cycle = graph.findCycle();

            if (verbose) {
                System.out.println();
                System.out.println("=== Cycle Found ===");
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < cycle.size(); i++) {
                    sb.append(cycle.get(i));
                    if (i < cycle.size() - 1) {
                        sb.append(" -> ");
                    }
                }
                sb.append(" -> ").append(cycle.get(0)).append("  (back to start)");
                System.out.println(sb.toString());
            }

            return new Result(false, cycle);
        }
    }
}