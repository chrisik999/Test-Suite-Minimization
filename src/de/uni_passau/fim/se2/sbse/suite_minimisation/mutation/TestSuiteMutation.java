package de.uni_passau.fim.se2.sbse.suite_minimisation.mutation;

import de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes.TestSuiteChromosome;

import java.util.Random;

public class TestSuiteMutation implements Mutation<TestSuiteChromosome> {

    private final Random random;
    private final double mutationRate; // per-gene flip probability

    public TestSuiteMutation(final Random random, final double mutationRate) {
        if (mutationRate < 0.0 || mutationRate > 1.0)
            throw new IllegalArgumentException("mutationRate must be in [0,1]");
        this.random = random;
        this.mutationRate = mutationRate;
    }

    @Override
    public TestSuiteChromosome apply(final TestSuiteChromosome parent) {
        final boolean[] genes = parent.getGenes();
        boolean any = false;
        for (int i = 0; i < genes.length; i++) {
            if (random.nextDouble() < mutationRate) {
                genes[i] = !genes[i];
            }
            any |= genes[i];
        }
        if (!any) {
            genes[random.nextInt(genes.length)] = true;
        }
        return new TestSuiteChromosome(genes, parent.getMutation(), parent.getCrossover());
    }
}
