package de.uni_passau.fim.se2.sbse.suite_minimisation.utils;

import de.uni_passau.fim.se2.sbse.suite_minimisation.fitness_functions.FitnessFunction;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.*;

public class Utils {

    /**
     * Parses a coverage matrix from a string.
     *
     * @param matrixFile the string representation of the coverage matrix
     * @return the parsed coverage matrix
     * @throws IOException if the supplied file could not be read
     */
    public static boolean[][] parseCoverageMatrix(File matrixFile) throws IOException {
        List<String> matrix = Files.readAllLines(matrixFile.toPath());

        // Remove outer brackets (Java 17 compatible)
        if (!matrix.isEmpty()) {
            matrix.remove(0);
        }
        if (!matrix.isEmpty()) {
            matrix.remove(matrix.size() - 1);
        }

        // Initialize 2D boolean array
        boolean[][] parsedMatrix = new boolean[matrix.size()][];

        for (int i = 0; i < matrix.size(); i++) {
            // Remove any remaining brackets and split by comma
            String[] values = matrix.get(i).replace("[", "").replace("]", "").split(", ");
            parsedMatrix[i] = new boolean[values.length];
            for (int j = 0; j < values.length; j++) {
                // Parse "true" or "false" as boolean
                parsedMatrix[i][j] = Boolean.parseBoolean(values[j]);
            }
        }

        return parsedMatrix;
    }

    /**
     * Computes the hyper-volume of the given Pareto {@code front}, using the given
     * fitness
     * functions {@code f1} and {@code f2}, and {@code r1} and {@code r2} as
     * coordinates of the
     * reference point. The fitness functions must produce normalized results
     * between 0 and 1.
     *
     * @param front the front for which to compute the hyper-volume
     * @param f1    the first fitness function
     * @param f2    the second fitness function
     * @param r1    reference coordinate for {@code f1}
     * @param r2    reference coordinate for {@code f2}
     * @return the hyper volume of the given front w.r.t. the reference point
     * @apiNote The function uses ugly raw types because it seems the type system
     *          doesn't want to
     *          let me express this in any other way :(
     * @implSpec In the implementation of this method you might need to cast or use
     *           raw types, too.
     */
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public static double computeHyperVolume(
            final List front,
            final FitnessFunction f1,
            final FitnessFunction f2,
            final double r1,
            final double r2)
            throws IllegalArgumentException {
        if (front == null || f1 == null || f2 == null) {
            throw new IllegalArgumentException("Arguments must not be null");
        }
        if (front.isEmpty())
            return 0.0;

        // We assume f1 is coverage (maximize) with ref r1=0, and f2 is size (minimize)
        // with ref r2=1.
        // Transform to maximization space relative to origin (0,0): x = f1(c) - r1, y =
        // (r2 - f2(c)).
        final List<double[]> pts = new ArrayList<>(front.size());
        for (Object o : front) {
            final Object c = o;
            final double x = Math.max(0.0, f1.applyAsDouble(c) - r1);
            final double y = Math.max(0.0, r2 - f2.applyAsDouble(c));
            if (Double.isNaN(x) || Double.isNaN(y))
                continue;
            pts.add(new double[] { x, y });
        }

        if (pts.isEmpty())
            return 0.0;

        // Clamp to [0,1] in case of numerical drift
        for (double[] p : pts) {
            p[0] = Math.max(0.0, Math.min(1.0, p[0]));
            p[1] = Math.max(0.0, Math.min(1.0, p[1]));
        }

        // Sort by x ascending
        pts.sort(Comparator.comparingDouble(a -> a[0]));

        // Compute union area under step function via right-to-left sweep with reference
        // (0,0)
        double hv = 0.0;
        double nextX = 1.0;
        double maxY = 0.0;
        for (int i = pts.size() - 1; i >= 0; i--) {
            double x = pts.get(i)[0];
            double y = pts.get(i)[1];
            if (x > nextX)
                x = nextX; // ensure monotone
            if (x < 0)
                x = 0;
            hv += (nextX - x) * maxY;
            if (y > maxY)
                maxY = y;
            nextX = x;
        }
        hv += (nextX - 0.0) * maxY;

        // Bound to [0,1]
        if (hv < 0.0)
            hv = 0.0;
        if (hv > 1.0)
            hv = 1.0;
        return hv;
    }
}
