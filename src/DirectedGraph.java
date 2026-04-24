
/**
 * Student ID: w2149607/20240244
 * Name:       Venuja Hansith
 * Module:     5SENG003W Algorithms – Coursework 2025/26
 */

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DirectedGraph {

    private final Set<Integer> vertices;
    private final Map<Integer, Set<Integer>> outgoing;
    private final Map<Integer, Set<Integer>> incoming;

    public DirectedGraph() {
        vertices = new HashSet<>();
        outgoing = new HashMap<>();
        incoming = new HashMap<>();
    }

    public void addVertex(int v) {
        if (vertices.add(v)) {
            outgoing.put(v, new HashSet<>());
            incoming.put(v, new HashSet<>());
        }
    }

    public void addEdge(int from, int to) {
        addVertex(from);
        addVertex(to);
        outgoing.get(from).add(to);
        incoming.get(to).add(from);
    }

    // Returns all the vertices currently in the graph.
    public Set<Integer> getVertices() {
        return Collections.unmodifiableSet(vertices);
    }

    // Returns the set of vertices that v points to. If v doesn't exist, returns an
    // empty set.
    public Set<Integer> getOutgoing(int v) {
        Set<Integer> s = outgoing.get(v);
        return (s != null) ? s : Collections.emptySet();
    }

    // Returns the set of vertices that point to v. Same empty-set fallback as
    // above.
    public Set<Integer> getIncoming(int v) {
        Set<Integer> s = incoming.get(v);
        return (s != null) ? s : Collections.emptySet();
    }

    // True if we've removed every vertex.
    public boolean isEmpty() {
        return vertices.isEmpty();
    }

    // How many vertices are still in the graph.
    public int vertexCount() {
        return vertices.size();
    }

    public Integer findSink() {
        for (int v : vertices) {
            if (outgoing.get(v).isEmpty()) {
                return v;
            }
        }
        return null;
    }

    public List<Integer> removeVertex(int v) {
        List<Integer> newSinks = new ArrayList<>();

        // Disconnect v's outgoing edges.
        // For each vertex that v was pointing to, remove v from their incoming set.
        Set<Integer> outs = outgoing.remove(v);
        if (outs != null) {
            for (int successor : outs) {
                Set<Integer> inc = incoming.get(successor);
                if (inc != null) {
                    inc.remove(v);
                }
            }
        }

        // Disconnect v's incoming edges.
        // For each vertex that was pointing to v, remove v from their outgoing set.
        // Then check if that predecessor now has no outgoing edges — if so, it's a new
        // sink.
        Set<Integer> ins = incoming.remove(v);
        if (ins != null) {
            for (int predecessor : ins) {
                Set<Integer> out = outgoing.get(predecessor);
                if (out != null) {
                    out.remove(v);
                    if (out.isEmpty() && vertices.contains(predecessor)) {
                        newSinks.add(predecessor);
                    }
                }
            }
        }

        // Remove v from the graph entirely
        vertices.remove(v);
        return newSinks;
    }

    public List<Integer> findCycle() {
        // The path we're building as we walk through the graph
        List<Integer> path = new ArrayList<>();
        // Maps each vertex to its index in the path so we can detect a revisit
        // instantly
        Map<Integer, Integer> positionOnPath = new HashMap<>();

        // Start from any vertex that's still in the graph
        int current = vertices.iterator().next();

        // Keep walking until we revisit a vertex
        while (!positionOnPath.containsKey(current)) {
            positionOnPath.put(current, path.size());
            path.add(current);

            // Pick any outgoing neighbour that's still in the graph to continue the walk
            int next = -1;
            for (int neighbour : outgoing.get(current)) {
                if (vertices.contains(neighbour)) {
                    next = neighbour;
                    break;
                }
            }
            // next will never be -1 here because every remaining vertex has outgoing edges
            current = next;
        }

        // 'current' is the vertex where we closed the loop — extract the cycle
        int cycleStart = positionOnPath.get(current);
        return new ArrayList<>(path.subList(cycleStart, path.size()));
    }

    // A simple toString for debugging — prints the vertex count and all edges.
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("DirectedGraph{vertices=").append(vertices.size()).append(", edges=[");
        boolean first = true;
        for (int v : vertices) {
            for (int w : outgoing.get(v)) {
                if (!first)
                    sb.append(", ");
                sb.append(v).append("->").append(w);
                first = false;
            }
        }
        sb.append("]}");
        return sb.toString();
    }
}
