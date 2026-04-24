
/**
 * Student ID: w2149607/20240244
 * Name:       Venuja Hansith
 * Module:     5SENG003W Algorithms – Coursework 2025/26
 */

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

public class Benchmark {

    private static final int WARMUP_RUNS = 2;
    private static final int MEASURE_RUNS = 5;

    public static void main(String[] args) throws IOException {

        if (args.length != 1) {
            System.err.println("Usage: java Benchmark <benchmarks-directory>");
            System.exit(1);
        }

        String baseDir = args[0];
        int[] sizes = { 40, 80, 160, 320, 640, 1280, 2560, 5120, 10240 };

        // Print the table header
        System.out.printf("%-10s  %-10s  %-18s  %-12s%n",
                "Type", "N (vertices)", "Avg Time (ms)", "Ratio (x2N/xN)");
        System.out.println("-".repeat(58));

        // Track the previous time so we can compute the doubling ratio
        double prevAcyclic = -1;
        double prevCyclic = -1;

        for (int n : sizes) {
            // Measure average time for acyclic graphs of size n
            double acyclicTime = measureAvg(baseDir + "/acyclic", "a_" + n, n);
            // Measure average time for cyclic graphs of size n
            double cyclicTime = measureAvg(baseDir + "/cyclic", "c_" + n, n);

            // Calculate the ratio: how much longer did this size take compared
            // to the previous (half) size? This is the doubling ratio.
            String acyclicRatio = (prevAcyclic > 0)
                    ? String.format("%.2f", acyclicTime / prevAcyclic)
                    : "  --";
            String cyclicRatio = (prevCyclic > 0)
                    ? String.format("%.2f", cyclicTime / prevCyclic)
                    : "  --";

            // Print results for this size
            System.out.printf("%-10s  %-10d  %-18.4f  %-12s%n",
                    "acyclic", n, acyclicTime, acyclicRatio);
            System.out.printf("%-10s  %-10d  %-18.4f  %-12s%n",
                    "cyclic", n, cyclicTime, cyclicRatio);
            System.out.println();

            prevAcyclic = acyclicTime;
            prevCyclic = cyclicTime;
        }
    }

    private static double measureAvg(String dir, String prefix, int n) throws IOException {
        File folder = new File(dir);
        File[] files = folder.listFiles(
                (d, name) -> name.startsWith(prefix + "_") && name.endsWith(".txt"));

        if (files == null || files.length == 0) {
            System.err.println("Warning: no files found for prefix " + prefix + " in " + dir);
            return -1;
        }

        // Sort so results are consistent across runs
        Arrays.sort(files);
        double totalMs = 0;
        int count = 0;

        for (File f : files) {
            totalMs += timeFile(f.getPath());
            count++;
        }

        return (count > 0) ? (totalMs / count) : -1;
    }

    private static double timeFile(String path) throws IOException {
        for (int i = 0; i < WARMUP_RUNS; i++) {
            DirectedGraph g = GraphParser.parse(path);
            AcyclicityChecker.check(g, false);
        }

        long total = 0;
        for (int i = 0; i < MEASURE_RUNS; i++) {
            DirectedGraph g = GraphParser.parse(path);
            long start = System.nanoTime();
            AcyclicityChecker.check(g, false);
            long end = System.nanoTime();
            total += (end - start);
        }

        // Convert nanoseconds to milliseconds and return the average
        return (total / (double) MEASURE_RUNS) / 1_000_000.0;
    }
}