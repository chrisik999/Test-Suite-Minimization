package de.uni_passau.fim.se2.sbse.suite_minimisation.crossover;

import de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes.TestSuiteChromosome;
import de.uni_passau.fim.se2.sbse.suite_minimisation.utils.Pair;

import java.util.Random;

public class TestSuiteCrossover implements Crossover<TestSuiteChromosome> {

    private final Random random;

    public TestSuiteCrossover(final Random random) {
        this.random = random;
    }

    @Override
    public Pair<TestSuiteChromosome> apply(final TestSuiteChromosome p1, final TestSuiteChromosome p2) {
        final boolean[] g1 = p1.getGenes();
        final boolean[] g2 = p2.getGenes();

        if (g1.length != g2.length)
            throw new IllegalArgumentException("Parents length mismatch");

        final boolean[] c1 = new boolean[g1.length];
        final boolean[] c2 = new boolean[g2.length];

        for (int i = 0; i < g1.length; i++) {
            if (random.nextBoolean()) {
                c1[i] = g1[i];
                c2[i] = g2[i];
            } else {
                c1[i] = g2[i];
                c2[i] = g1[i];
            }
        }

        ensureNonEmpty(c1);
        ensureNonEmpty(c2);

        return Pair.of(
                new TestSuiteChromosome(c1, p1.getMutation(), p1.getCrossover()),
                new TestSuiteChromosome(c2, p2.getMutation(), p2.getCrossover()));
    }

    private void ensureNonEmpty(final boolean[] genes) {
        for (boolean g : genes)
            if (g)
                return;
        genes[random.nextInt(genes.length)] = true;
    }
}
