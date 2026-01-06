package de.uni_passau.fim.se2.sbse.suite_minimisation.algorithms;

import de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes.Chromosome;
import de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes.ChromosomeGenerator;
import de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes.TestSuiteChromosome;
import de.uni_passau.fim.se2.sbse.suite_minimisation.fitness_functions.FitnessFunction;
import de.uni_passau.fim.se2.sbse.suite_minimisation.fitness_functions.MaximizingFitnessFunction;
import de.uni_passau.fim.se2.sbse.suite_minimisation.fitness_functions.MinimizingFitnessFunction;
import de.uni_passau.fim.se2.sbse.suite_minimisation.stopping_conditions.StoppingCondition;

import java.util.ArrayList;
import java.util.List;

public class RandomSearch<C extends Chromosome<C>> implements GeneticAlgorithm<C> {

    private final StoppingCondition stoppingCondition;
    private final ChromosomeGenerator<C> generator;
    private final FitnessFunction<C> cov;
    private final FitnessFunction<C> size;

    public RandomSearch(final StoppingCondition stoppingCondition,
            final ChromosomeGenerator<C> generator,
            final MaximizingFitnessFunction<C> coverage,
            final MinimizingFitnessFunction<C> size) {
        this.stoppingCondition = stoppingCondition;
        this.generator = generator;
        this.cov = coverage;
        this.size = size;
    }

    @Override
    public List<C> findSolution() {
        notifySearchStarted();

        final List<C> sampled = new ArrayList<>();
        while (!searchMustStop()) {
            final C c = generator.get();
            // One fitness evaluation per sampled chromosome
            cov.applyAsDouble(c);
            size.applyAsDouble(c);
            notifyFitnessEvaluation();
            sampled.add(c);
        }

        return firstFront(sampled);
    }

    @Override
    public StoppingCondition getStoppingCondition() {
        return stoppingCondition;
    }

    private List<C> firstFront(final List<C> pop) {
        final List<C> front = new ArrayList<>();
        for (final C p : pop) {
            boolean dominated = false;
            for (final C q : pop) {
                if (p == q)
                    continue;
                if (dominates(q, p)) {
                    dominated = true;
                    break;
                }
            }
            if (!dominated)
                front.add(p);
        }
        return front;
    }

    private boolean dominates(final C a, final C b) {
        final double ca = cov.applyAsDouble(a);
        final double cb = cov.applyAsDouble(b);
        final double sa = size.applyAsDouble(a);
        final double sb = size.applyAsDouble(b);

        final boolean noWorse = (ca >= cb) && (sa <= sb);
        final boolean strictlyBetter = (ca > cb) || (sa < sb);
        return noWorse && strictlyBetter;
    }

    @Override
    public String toString() {
        return "RandomSearch";
    }
}
