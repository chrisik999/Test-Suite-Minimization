package de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes;

import de.uni_passau.fim.se2.sbse.suite_minimisation.crossover.Crossover;
import de.uni_passau.fim.se2.sbse.suite_minimisation.mutation.Mutation;

import java.util.Random;

public class TestSuiteChromosomeGenerator implements ChromosomeGenerator<TestSuiteChromosome> {

    private final int numberTestCases;
    private final Random random;
    private final Mutation<TestSuiteChromosome> mutation;
    private final Crossover<TestSuiteChromosome> crossover;

    public TestSuiteChromosomeGenerator(final int numberTestCases,
            final Random random,
            final Mutation<TestSuiteChromosome> mutation,
            final Crossover<TestSuiteChromosome> crossover) {
        if (numberTestCases <= 0)
            throw new IllegalArgumentException("numberTestCases must be > 0");
        this.numberTestCases = numberTestCases;
        this.random = random;
        this.mutation = mutation;
        this.crossover = crossover;
    }

    @Override
    public TestSuiteChromosome get() {
        boolean[] genes = new boolean[numberTestCases];
        // Random non-empty subset: for each gene include with p=0.5, then ensure at
        // least one.
        boolean any = false;
            // Sample subset size k uniformly from 1..n to get a broad size distribution
            final int k = 1 + random.nextInt(numberTestCases);
            int selected = 0;
            while (selected < k) {
                int idx = random.nextInt(numberTestCases);
                if (!genes[idx]) {
                    genes[idx] = true;
                    selected++;
                }
            }
        return new TestSuiteChromosome(genes, mutation, crossover);
    }
}
