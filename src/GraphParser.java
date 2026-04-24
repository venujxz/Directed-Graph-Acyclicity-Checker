
/**
 * Student ID: w2149607/20240244
 * Name:       Venuja Hansith
 * Module:     5SENG003W Algorithms – Coursework 2025/26
 */

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class GraphParser {

    public static DirectedGraph parse(String filePath) throws IOException {
        DirectedGraph graph = new DirectedGraph();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Skip blank lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // Split the line by whitespace to see how many tokens there are
                String[] parts = line.split("\\s+");

                // If this is the first real line and it only has one number,
                // that's the vertex count header We pre-register all those vertices so isolated
                // ones (with no edges) still show up.

                if (firstLine && parts.length == 1) {
                    int declaredVertexCount = Integer.parseInt(parts[0]);
                    for (int i = 0; i < declaredVertexCount; i++) {
                        graph.addVertex(i);
                    }
                    firstLine = false;
                    continue; // move on to reading edges
                }

                firstLine = false;

                // At this point we expect an edge line with exactly two numbers.
                // Anything else means the file is formatted incorrectly.
                if (parts.length != 2) {
                    throw new IllegalArgumentException(
                            "Expected edge line 'u v', got: " + line);
                }
                int from = Integer.parseInt(parts[0]);
                int to = Integer.parseInt(parts[1]);

                // addEdge will create the vertices automatically if they don't exist yet
                graph.addEdge(from, to);
            }

            // If nothing was loaded at all, the file is effectively empty
            if (graph.vertexCount() == 0) {
                throw new IllegalArgumentException(
                        "File is empty or contains only comments.");
            }
        }

        return graph;
    }
}