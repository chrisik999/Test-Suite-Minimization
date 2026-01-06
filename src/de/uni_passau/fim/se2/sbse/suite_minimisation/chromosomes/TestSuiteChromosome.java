package de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes;

import de.uni_passau.fim.se2.sbse.suite_minimisation.crossover.Crossover;
import de.uni_passau.fim.se2.sbse.suite_minimisation.mutation.Mutation;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Chromosome representing a subset of test cases as a boolean vector.
 * Each gene indicates whether the corresponding test case is included.
 */
public class TestSuiteChromosome extends Chromosome<TestSuiteChromosome> {

    private final boolean[] genes;

    public TestSuiteChromosome(final boolean[] genes,
            final Mutation<TestSuiteChromosome> mutation,
            final Crossover<TestSuiteChromosome> crossover) {
        super(mutation, crossover);
        if (genes == null || genes.length == 0) {
            throw new IllegalArgumentException("Genes must be non-null and non-empty");
        }
        this.genes = Arrays.copyOf(genes, genes.length);
        ensureAtLeastOneSelected();
    }

    public TestSuiteChromosome(final TestSuiteChromosome other) {
        super(Objects.requireNonNull(other));
        this.genes = Arrays.copyOf(other.genes, other.genes.length);
    }

    private void ensureAtLeastOneSelected() {
        for (boolean g : genes) {
            if (g)
                return;
        }
        // If none selected, select first by default.
        genes[0] = true;
    }

    public int length() {
        return genes.length;
    }

    public boolean[] getGenes() {
        return Arrays.copyOf(genes, genes.length);
    }

    public void setGene(int index, boolean value) {
        genes[index] = value;
    }

    public boolean getGene(int index) {
        return genes[index];
    }

    public int selectedCount() {
        int c = 0;
        for (boolean g : genes)
            if (g)
                c++;
        return c;
    }

    public List<Integer> selectedIndices() {
        final List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < genes.length; i++) {
            if (genes[i])
                idx.add(i);
        }
        return idx;
    }

    @Override
    public TestSuiteChromosome copy() {
        return new TestSuiteChromosome(this);
    }

    @Override
    public TestSuiteChromosome self() {
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        TestSuiteChromosome that = (TestSuiteChromosome) o;
        return Arrays.equals(genes, that.genes);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(genes);
    }

    @Override
    public String toString() {
        return "TestSuiteChromosome{" + Arrays.toString(genes) + '}';
    }
}
