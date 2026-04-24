
/**
 * Student ID: w2149607/20240244
 * Name:       Venuja Hansith
 * Module:     5SENG003W Algorithms – Coursework 2025/26
 */

import java.io.IOException;
import java.util.Scanner;

public class Main {

    // A table of the benchmark files available in the project.
    // Each row has: [selection number, description, file path].
    // This is used by the interactive menu when no command-line argument is given.
    private static final String[][] FILES = {
            // # label path
            { "1", "Acyclic  –  40 vertices", "benchmarks/acyclic/a_40_0.txt" },
            { "2", "Acyclic  –  80 vertices", "benchmarks/acyclic/a_80_0.txt" },
            { "3", "Acyclic  – 160 vertices", "benchmarks/acyclic/a_160_0.txt" },
            { "4", "Acyclic  – 320 vertices", "benchmarks/acyclic/a_320_0.txt" },
            { "5", "Acyclic  – 640 vertices", "benchmarks/acyclic/a_640_0.txt" },
            { "6", "Acyclic  –  1280 vertices", "benchmarks/acyclic/a_1280_0.txt" },
            { "7", "Acyclic  –  2560 vertices", "benchmarks/acyclic/a_2560_0.txt" },
            { "8", "Acyclic  –  5120 vertices", "benchmarks/acyclic/a_5120_0.txt" },
            { "9", "Acyclic  – 10240 vertices", "benchmarks/acyclic/a_10240_0.txt" },
            { "10", "Cyclic   –  40 vertices", "benchmarks/cyclic/c_40_0.txt" },
            { "11", "Cyclic   –  80 vertices", "benchmarks/cyclic/c_80_0.txt" },
            { "12", "Cyclic   – 160 vertices", "benchmarks/cyclic/c_160_0.txt" },
            { "13", "Cyclic   – 320 vertices", "benchmarks/cyclic/c_320_0.txt" },
            { "14", "Cyclic   – 640 vertices", "benchmarks/cyclic/c_640_0.txt" },
            { "15", "Cyclic   –  1280 vertices", "benchmarks/cyclic/c_1280_0.txt" },
            { "16", "Cyclic   –  2560 vertices", "benchmarks/cyclic/c_2560_0.txt" },
            { "17", "Cyclic   –  5120 vertices", "benchmarks/cyclic/c_5120_0.txt" },
            { "18", "Cyclic   – 10240 vertices", "benchmarks/cyclic/c_10240_0.txt" },
    };

    public static void main(String[] args) {

        String filePath;

        if (args.length == 1) {
            // A file path was given directly on the command line — just use it.
            filePath = args[0];

        } else {
            // No argument was provided, so we show a nice interactive menu
            // and let the user pick a benchmark file by its number.
            System.out.println("============================================");
            System.out.println("  Sink Elimination – Acyclicity Checker");
            System.out.println("============================================");
            System.out.println("No input file given.  Choose a benchmark:\n");
            for (String[] row : FILES) {
                System.out.printf("  [%2s]  %s%n", row[0], row[1]);
            }
            try (Scanner sc = new Scanner(System.in)) {
                filePath = null;

                // Keep asking until we get a valid input
                while (filePath == null) {
                    System.out.println();
                    System.out.print("Enter file number (1-" + FILES.length + ") or a custom file path: ");
                    System.out.flush();

                    String input = sc.nextLine().trim();

                    // Don't accept blank input
                    if (input.isEmpty()) {
                        System.out.println("Invalid input. Please enter a file number or a valid file path.");
                        continue;
                    }

                    // First, try to match the input to one of the numbered benchmarks
                    for (String[] row : FILES) {
                        if (row[0].equals(input)) {
                            filePath = row[2];
                            break;
                        }
                    }

                    // If it matched a number, we're done
                    if (filePath != null) {
                        break;
                    }

                    // Otherwise, treat it as a custom file path — but check if it exists
                    java.io.File customFile = new java.io.File(input);
                    if (customFile.exists() && customFile.isFile()) {
                        filePath = input;
                        System.out.println("Using custom path: " + filePath);
                    } else {
                        System.out.println("Invalid input. \"" + input + "\" is not a valid file number or file path.");
                        System.out.println("Please try again.");
                    }
                }
            }
        }

        // The parser reads the file and builds a DirectedGraph from the edge pairs.
        DirectedGraph graph;
        try {
            graph = GraphParser.parse(filePath);
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            System.exit(1);
            return;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid file format: " + e.getMessage());
            System.exit(1);
            return;
        }

        // Print out basic info about what we loaded
        System.out.println();
        System.out.println("File: " + filePath);
        System.out.println("Vertices loaded: " + graph.vertexCount());
        System.out.println();

        // 'true' means verbose mode — it will print each step of the elimination.
        // The result tells us if the graph is acyclic and, if not, gives us a cycle.
        AcyclicityChecker.Result result = AcyclicityChecker.check(graph, true);

        // Print the final answer
        System.out.println();
        System.out.println("==============================");
        if (result.acyclic) {
            System.out.println("ANSWER: yes (the graph is acyclic)");
        } else {
            System.out.println("ANSWER: no  (the graph contains a cycle)");

            // Print the cycle
            System.out.print("CYCLE:  ");
            StringBuilder sb = new StringBuilder();
            for (int v : result.cycle) {
                sb.append(v).append(" -> ");
            }
            sb.append(result.cycle.get(0));
            System.out.println(sb.toString());
        }
        System.out.println("==============================");
    }
}