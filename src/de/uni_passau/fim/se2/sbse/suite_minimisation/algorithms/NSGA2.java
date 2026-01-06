package de.uni_passau.fim.se2.sbse.suite_minimisation.algorithms;

import de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes.Chromosome;
import de.uni_passau.fim.se2.sbse.suite_minimisation.chromosomes.ChromosomeGenerator;
import de.uni_passau.fim.se2.sbse.suite_minimisation.fitness_functions.FitnessFunction;
import de.uni_passau.fim.se2.sbse.suite_minimisation.fitness_functions.MaximizingFitnessFunction;
import de.uni_passau.fim.se2.sbse.suite_minimisation.fitness_functions.MinimizingFitnessFunction;
import de.uni_passau.fim.se2.sbse.suite_minimisation.mutation.Mutation;
import de.uni_passau.fim.se2.sbse.suite_minimisation.crossover.Crossover;
import de.uni_passau.fim.se2.sbse.suite_minimisation.selection.BinaryTournamentSelection;
import de.uni_passau.fim.se2.sbse.suite_minimisation.stopping_conditions.StoppingCondition;
import de.uni_passau.fim.se2.sbse.suite_minimisation.utils.Pair;

import java.util.*;

public class NSGA2<C extends Chromosome<C>> implements GeneticAlgorithm<C> {

    private final Random random;
    private final StoppingCondition stoppingCondition;
    private final ChromosomeGenerator<C> generator;
    private final Mutation<C> mutation;
    private final Crossover<C> crossover;
    private final FitnessFunction<C> cov;
    private final FitnessFunction<C> size;
    private final int populationSize;

    public NSGA2(final Random random,
            final StoppingCondition stoppingCondition,
            final ChromosomeGenerator<C> generator,
            final Mutation<C> mutation,
            final Crossover<C> crossover,
            final MaximizingFitnessFunction<C> coverage,
            final MinimizingFitnessFunction<C> size,
            final int populationSize) {
        this.random = random;
        this.stoppingCondition = stoppingCondition;
        this.generator = generator;
        this.mutation = mutation;
        this.crossover = crossover;
        this.cov = coverage;
        this.size = size;
        this.populationSize = populationSize;
    }

    @Override
    public List<C> findSolution() {
        notifySearchStarted();

        // Initialize population
        List<C> population = new ArrayList<>(populationSize);
        for (int i = 0; i < populationSize; i++) {
            final C c = generator.get();
            cov.applyAsDouble(c);
            size.applyAsDouble(c);
            notifyFitnessEvaluation();
            population.add(c);
        }

        while (!searchMustStop()) {
            // Parent selection: tournament using rank+crowding comparator
            final Map<C, Integer> rank = new IdentityHashMap<>();
            final Map<C, Double> crowd = new IdentityHashMap<>();
            final List<List<C>> fronts = fastNonDominatedSort(population, rank);
            for (List<C> f : fronts)
                computeCrowdingDistance(f, crowd);

            final Comparator<C> crowdComparator = (a, b) -> {
                // Comparator should return >0 if 'a' is better than 'b'
                final int ra = rank.getOrDefault(a, Integer.MAX_VALUE);
                final int rb = rank.getOrDefault(b, Integer.MAX_VALUE);
                if (ra != rb)
                    return Integer.compare(rb, ra); // smaller rank is better
                final double ca = crowd.getOrDefault(a, 0.0);
                final double cb = crowd.getOrDefault(b, 0.0);
                return Double.compare(ca, cb); // larger crowding is better
            };

            final BinaryTournamentSelection<C> selection = new BinaryTournamentSelection<>(crowdComparator, random);

            // Variation to create offspring population
            final List<C> offspring = new ArrayList<>(populationSize);
            while (offspring.size() < populationSize && !searchMustStop()) {
                final C p1 = selection.apply(population);
                final C p2 = selection.apply(population);
                Pair<C> children = p1.crossover(p2);
                C c1 = mutation.apply(children.getFst());
                C c2 = mutation.apply(children.getSnd());

                // Evaluate children (one evaluation per chromosome)
                cov.applyAsDouble(c1);
                size.applyAsDouble(c1);
                notifyFitnessEvaluation();
                offspring.add(c1);
                if (offspring.size() >= populationSize || searchMustStop())
                    break;

                cov.applyAsDouble(c2);
                size.applyAsDouble(c2);
                notifyFitnessEvaluation();
                offspring.add(c2);
            }

            // Combine and select next generation via elitism using fronts + crowding
            final List<C> combined = new ArrayList<>(populationSize + offspring.size());
            combined.addAll(population);
            combined.addAll(offspring);

            final Map<C, Integer> rankAll = new IdentityHashMap<>();
            final List<List<C>> frontsAll = fastNonDominatedSort(combined, rankAll);
            population = new ArrayList<>(populationSize);
            for (List<C> front : frontsAll) {
                if (population.size() + front.size() <= populationSize) {
                    population.addAll(front);
                } else {
                    final Map<C, Double> crowdFront = new IdentityHashMap<>();
                    computeCrowdingDistance(front, crowdFront);
                    // Sort by crowding distance descending
                    front.sort((a, b) -> Double.compare(crowdFront.get(b), crowdFront.get(a)));
                    for (C ind : front) {
                        if (population.size() < populationSize)
                            population.add(ind);
                        else
                            break;
                    }
                    break;
                }
            }
        }

        // Return first front of final population
        final Map<C, Integer> rank = new IdentityHashMap<>();
        final List<List<C>> fronts = fastNonDominatedSort(population, rank);
        return fronts.isEmpty() ? population : fronts.get(0);
    }

    @Override
    public StoppingCondition getStoppingCondition() {
        return stoppingCondition;
    }

    private List<List<C>> fastNonDominatedSort(final List<C> pop, final Map<C, Integer> outRank) {
        final int n = pop.size();
        final List<Set<Integer>> S = new ArrayList<>(n);
        final int[] nDom = new int[n];
        final List<List<C>> fronts = new ArrayList<>();
        fronts.add(new ArrayList<>());

        // Map individuals to indices using identity to avoid issues with equals()
        final IdentityHashMap<C, Integer> idxMap = new IdentityHashMap<>();
        for (int i = 0; i < n; i++) {
            idxMap.put(pop.get(i), i);
        }

        for (int i = 0; i < n; i++)
            S.add(new HashSet<>());

        for (int p = 0; p < n; p++) {
            int np = 0;
            for (int q = 0; q < n; q++) {
                if (p == q)
                    continue;
                final C cp = pop.get(p);
                final C cq = pop.get(q);
                if (dominates(cp, cq)) {
                    S.get(p).add(q);
                } else if (dominates(cq, cp)) {
                    np++;
                }
            }
            nDom[p] = np;
            if (np == 0) {
                outRank.put(pop.get(p), 0);
                fronts.get(0).add(pop.get(p));
            }
        }

        int i = 0;
        while (i < fronts.size()) {
            final List<C> next = new ArrayList<>();
            for (C ind : fronts.get(i)) {
                final int pIndex = idxMap.get(ind);
                for (int q : S.get(pIndex)) {
                    nDom[q]--;
                    if (nDom[q] == 0) {
                        outRank.put(pop.get(q), i + 1);
                        if (!next.contains(pop.get(q)))
                            next.add(pop.get(q));
                    }
                }
            }
            if (!next.isEmpty())
                fronts.add(next);
            i++;
        }
        return fronts;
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

    private void computeCrowdingDistance(final List<C> front, final Map<C, Double> out) {
        if (front.isEmpty())
            return;
        final int m = front.size();
        for (C c : front)
            out.put(c, 0.0);

        // Objective 1: coverage (maximize)
        final List<C> byCov = new ArrayList<>(front);
        byCov.sort(Comparator.comparingDouble(cov::applyAsDouble));
        out.put(byCov.get(0), Double.POSITIVE_INFINITY);
        out.put(byCov.get(byCov.size() - 1), Double.POSITIVE_INFINITY);
        final double minCov = cov.applyAsDouble(byCov.get(0));
        final double maxCov = cov.applyAsDouble(byCov.get(byCov.size() - 1));
        final double covRange = Math.max(1e-12, maxCov - minCov);
        for (int i = 1; i < m - 1; i++) {
            final double prev = cov.applyAsDouble(byCov.get(i - 1));
            final double next = cov.applyAsDouble(byCov.get(i + 1));
            out.put(byCov.get(i), out.get(byCov.get(i)) + (next - prev) / covRange);
        }

        // Objective 2: size (minimize) -> invert to maximize spacing
        final List<C> bySize = new ArrayList<>(front);
        bySize.sort(Comparator.comparingDouble(size::applyAsDouble));
        out.put(bySize.get(0), Double.POSITIVE_INFINITY);
        out.put(bySize.get(bySize.size() - 1), Double.POSITIVE_INFINITY);
        final double minSize = size.applyAsDouble(bySize.get(0));
        final double maxSize = size.applyAsDouble(bySize.get(bySize.size() - 1));
        final double sizeRange = Math.max(1e-12, maxSize - minSize);
        for (int i2 = 1; i2 < m - 1; i2++) {
            final double prev = size.applyAsDouble(bySize.get(i2 - 1));
            final double next = size.applyAsDouble(bySize.get(i2 + 1));
            out.put(bySize.get(i2), out.get(bySize.get(i2)) + (next - prev) / sizeRange);
        }
    }

    @Override
    public String toString() {
        return "NSGA-II";
    }
}
