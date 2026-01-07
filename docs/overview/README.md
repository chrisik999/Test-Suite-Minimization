# Project Overview: Test Suite Minimisation

## Table of Contents

1. [System Architecture](#system-architecture)
2. [Core Concepts](#core-concepts)
3. [Execution Flow](#execution-flow)
4. [Algorithm Implementations](#algorithm-implementations)
5. [Component Interactions](#component-interactions)
6. [Data Flow Diagrams](#data-flow-diagrams)

---

## System Architecture

This project implements a **Search-Based Software Engineering (SBSE)** approach to minimize test suites while preserving code coverage. The architecture follows a modular design with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────────┐
│                        Main Entry Point                      │
│  - CLI Argument Parsing (picocli)                           │
│  - Coverage Matrix Loading                                   │
│  - Algorithm Orchestration                                   │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│                     Algorithm Builder                        │
│  - Creates Search Algorithms                                 │
│  - Initializes Fitness Functions                            │
│  - Sets Up Genetic Operators                                │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│                   Search Algorithms Layer                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │   Genetic    │  │    NSGA-II   │  │    Random    │     │
│  │  Algorithm   │  │              │  │    Search    │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│              Chromosome Representation Layer                 │
│  - TestSuiteChromosome: Boolean vector encoding             │
│  - ChromosomeGenerator: Creates random test suites          │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│                  Genetic Operators Layer                     │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐     │
│  │   Mutation   │  │  Crossover   │  │  Selection   │     │
│  └──────────────┘  └──────────────┘  └──────────────┘     │
└────────────────┬────────────────────────────────────────────┘
                 │
                 ▼
┌─────────────────────────────────────────────────────────────┐
│                 Fitness Evaluation Layer                     │
│  - Coverage Fitness Function (Maximize)                     │
│  - Size Fitness Function (Minimize)                         │
└─────────────────────────────────────────────────────────────┘
```

---

## Core Concepts

### 1. **Test Suite Minimisation Problem**

The goal is to find the smallest subset of test cases that maintains the same code coverage as the full test suite.

**Objective**: Minimize the number of test cases while maximizing code coverage.

This is a **multi-objective optimization problem**:

- **Objective 1**: Maximize coverage (higher is better)
- **Objective 2**: Minimize test suite size (smaller is better)

### 2. **Chromosome Encoding**

Test suites are encoded as **boolean vectors** (TestSuiteChromosome):

- Each gene represents a test case
- `true` = test case is included in the suite
- `false` = test case is excluded

**Example**:

```
Original test suite: [test1, test2, test3, test4, test5]
Chromosome:          [true, false, true, false, true]
Resulting suite:     [test1, test3, test5]
```

### 3. **Coverage Matrix**

A 2D boolean matrix that maps test cases to code coverage:

- **Rows**: Test cases
- **Columns**: Lines of code
- **Entry [i][j] = true**: Test case i covers line j

**Example**:

```
           Line1  Line2  Line3  Line4
test1      true   true   false  true
test2      false  true   true   false
test3      true   false  false  true
```

### 4. **Fitness Functions**

Two normalized fitness functions evaluate chromosome quality:

- **Coverage Fitness (Maximizing)**: Percentage of lines covered by selected test cases

  - Formula: `covered_lines / total_lines`
  - Range: [0.0, 1.0]

- **Size Fitness (Minimizing)**: Percentage of test cases selected
  - Formula: `selected_tests / total_tests`
  - Range: [0.0, 1.0]

---

## Execution Flow

### **High-Level Flow**

```
┌─────────────────────────────────────────────────────────────┐
│ 1. APPLICATION INITIALIZATION                                │
├─────────────────────────────────────────────────────────────┤
│ • Parse command-line arguments (class name, algorithms,     │
│   max evaluations, repetitions, seed)                       │
│ • Load or compute coverage matrix                           │
│ • Extract test case names                                   │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│ 2. ALGORITHM BUILDER INITIALIZATION                          │
├─────────────────────────────────────────────────────────────┤
│ • Create fitness functions (coverage, size)                 │
│ • Set up stopping condition (MaxFitnessEvaluations)         │
│ • Configure genetic operators (mutation, crossover,         │
│   selection)                                                 │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│ 3. ALGORITHM EXECUTION LOOP                                  │
├─────────────────────────────────────────────────────────────┤
│ FOR each algorithm type:                                     │
│   FOR each repetition (default: 10):                        │
│     • Run search algorithm                                  │
│     • Obtain Pareto front (non-dominated solutions)         │
│     • Compute hypervolume metric                            │
│     • Collect statistics (coverage, size, test names)       │
└──────────────────────┬──────────────────────────────────────┘
                       │
                       ▼
┌─────────────────────────────────────────────────────────────┐
│ 4. RESULTS AGGREGATION AND REPORTING                         │
├─────────────────────────────────────────────────────────────┤
│ • Aggregate results across repetitions                      │
│ • Calculate statistics (mean, min, max, std deviation)      │
│ • Display algorithm performance comparison                  │
│ • Report best test suites found                             │
└─────────────────────────────────────────────────────────────┘
```

### **Detailed Coverage Matrix Loading Flow**

```
START: setCoverageMatrixAndTestCaseNames()
    │
    ├─→ Try loading from static file (coverage_matrices/)
    │   │
    │   ├─→ SUCCESS: Parse file, populate coverageMatrix & testCases
    │   │
    │   └─→ FAIL: Continue to dynamic computation
    │
    ├─→ Try dynamic coverage computation
    │   │
    │   ├─→ Create CoverageTracker instance
    │   │
    │   ├─→ Load class under test and test suite dynamically
    │   │
    │   ├─→ Execute tests with coverage instrumentation
    │   │
    │   └─→ SUCCESS: Populate coverageMatrix & testCases
    │
    └─→ FALLBACK: Use default baseline coverage (70%)
```

---

## Algorithm Implementations

### **1. Random Search**

**Purpose**: Baseline algorithm for comparison

**Flow**:

```
1. Initialize: notifySearchStarted()
2. WHILE not searchMustStop():
   a. Generate random chromosome
   b. Evaluate coverage fitness
   c. Evaluate size fitness
   d. notifyFitnessEvaluation()
   e. Add to sampled population
3. Extract first Pareto front from sampled population
4. Return non-dominated solutions
```

**Key Characteristics**:

- No learning or evolution
- Purely random sampling
- Serves as performance baseline
- Fast but inefficient

**Domination Check**: Solution A dominates B if:

- A has equal or better coverage AND equal or smaller size
- AND A is strictly better in at least one objective

---

### **2. Genetic Algorithm (Single-Objective)**

**Purpose**: Evolve population toward optimal solution using genetic operators

**Flow**:

```
1. Initialize population (random chromosomes)
2. Evaluate all chromosomes (coverage & size fitness)
3. WHILE not searchMustStop():
   a. SELECTION:
      - Binary tournament selection
      - Select two parents based on fitness
   b. CROSSOVER:
      - Apply uniform crossover
      - Create two offspring
   c. MUTATION:
      - Apply bit-flip mutation with probability
      - Ensure at least one test case selected
   d. EVALUATION:
      - Evaluate offspring fitness
      - notifyFitnessEvaluation()
   e. SURVIVAL:
      - Add offspring to population
      - (Implementation-specific population management)
4. Extract best solutions
5. Return final population/Pareto front
```

**Genetic Operators**:

- **Selection (Binary Tournament)**:

  - Randomly select two individuals
  - Compare fitness values
  - Winner proceeds to crossover

- **Crossover (Uniform)**:

  - For each gene position
  - Randomly choose parent to inherit from
  - Ensures valid offspring (at least one test selected)

- **Mutation (Bit-Flip)**:
  - For each gene
  - Flip with probability `mutationRate`
  - Constraint: ensure at least one test remains selected

---

### **3. NSGA-II (Non-dominated Sorting Genetic Algorithm II)**

**Purpose**: Multi-objective optimization preserving diverse Pareto-optimal solutions

**Flow**:

```
1. Initialize population
2. Evaluate all chromosomes (coverage & size)
3. WHILE not searchMustStop():
   a. NON-DOMINATED SORTING:
      - Partition population into Pareto fronts
      - Front 0: non-dominated solutions
      - Front 1: dominated only by Front 0
      - Continue hierarchically
   b. CROWDING DISTANCE:
      - For each front, compute crowding distance
      - Measures solution density in objective space
      - Preserves diversity
   c. PARENT SELECTION:
      - Binary tournament using rank+crowding comparator
      - Prefer lower rank (better front)
      - Break ties with higher crowding (more isolated)
   d. VARIATION (Crossover & Mutation):
      - Apply crossover to create offspring
      - Apply mutation to offspring
   e. EVALUATION:
      - Evaluate offspring fitness
      - notifyFitnessEvaluation()
   f. ENVIRONMENTAL SELECTION:
      - Combine parent and offspring populations
      - Sort into fronts
      - Select best individuals for next generation
      - Use crowding distance for tie-breaking
4. Return first Pareto front (best solutions)
```

**Key NSGA-II Concepts**:

- **Non-dominated Sorting**:

  - Ranks solutions by dominance level
  - Lower rank = better solution

- **Crowding Distance**:

  - Measures spacing between solutions in objective space
  - Higher distance = more isolated = preferred for diversity
  - Prevents convergence to single point

- **Rank+Crowding Comparator**:

  ```
  IF rank(A) < rank(B): A is better
  ELSE IF rank(A) == rank(B):
      IF crowding(A) > crowding(B): A is better
  ```

- **Environmental Selection**:
  - Population size maintenance
  - Elitism: best solutions always survive
  - Diversity preservation via crowding

---

## Component Interactions

### **1. Main → AlgorithmBuilder Interaction**

```java
// Main.call()
StoppingCondition stoppingCondition = MaxFitnessEvaluations.of(maxEvaluations);
this.algorithmBuilder = new AlgorithmBuilder(
    Randomness.random(),
    stoppingCondition,
    coverageMatrix
);
```

**Purpose**:

- Main provides coverage matrix and configuration
- AlgorithmBuilder creates configured search algorithms

---

### **2. AlgorithmBuilder → Algorithm Creation**

```java
// AlgorithmBuilder.buildAlgorithm()
switch (algorithmType) {
    case RANDOM_SEARCH:
        return new RandomSearch(stoppingCondition, generator, coverageFF, sizeFF);
    case GENETIC:
        return new GeneticAlgorithm(random, stoppingCondition, generator,
                                    mutation, crossover, selection, coverageFF, sizeFF);
    case NSGA2:
        return new NSGA2(random, stoppingCondition, generator,
                        mutation, crossover, coverageFF, sizeFF, populationSize);
}
```

**Purpose**:

- Factory pattern for algorithm instantiation
- Dependency injection of operators and fitness functions

---

### **3. Algorithm → Chromosome Generation**

```java
// Inside algorithm.findSolution()
final C chromosome = generator.get();
```

**ChromosomeGenerator Flow**:

```
1. Create boolean array of size = numberTestCases
2. For each gene:
   - Randomly set to true or false
3. Ensure at least one test case is selected
4. Return new TestSuiteChromosome(genes, mutation, crossover)
```

---

### **4. Fitness Function Evaluation**

```java
// Normalized Coverage Fitness
double coverage = coverageFF.applyAsDouble(chromosome);

// Calculation:
1. Extract selected test indices from chromosome
2. Determine which lines are covered by selected tests
3. Count covered lines
4. Return: covered_lines / total_lines
```

```java
// Normalized Size Fitness
double size = sizeFF.applyAsDouble(chromosome);

// Calculation:
1. Count selected test cases in chromosome
2. Return: selected_count / total_test_cases
```

---

### **5. Stopping Condition Check**

```java
// MaxFitnessEvaluations
while (!searchMustStop()) {
    // search continues
}

// Implementation:
boolean searchMustStop() {
    return evaluationsPerformed >= maxEvaluations;
}
```

**Purpose**:

- Controls search budget
- Ensures fair comparison between algorithms
- Notified on each fitness evaluation

---

## Data Flow Diagrams

### **Complete Search Execution Data Flow**

```
┌──────────────────────────────────────────────────────────────────┐
│                          INPUT DATA                               │
├──────────────────────────────────────────────────────────────────┤
│ • Command-line args: class name, algorithms, evaluations         │
│ • Coverage Matrix: boolean[testCases][lines]                     │
│ • Test Case Names: String[]                                      │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│                    ALGORITHM EXECUTION                            │
├──────────────────────────────────────────────────────────────────┤
│  Population: List<TestSuiteChromosome>                           │
│      │                                                            │
│      ├─→ Chromosome: boolean[testCases]                          │
│      │      │                                                     │
│      │      └─→ Fitness Evaluation                               │
│      │             │                                              │
│      │             ├─→ Coverage: double (0.0-1.0)                │
│      │             └─→ Size: double (0.0-1.0)                    │
│      │                                                            │
│      ├─→ Selection: Choose parents                               │
│      ├─→ Crossover: Create offspring                             │
│      └─→ Mutation: Modify genes                                  │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│                       SOLUTION EXTRACTION                         │
├──────────────────────────────────────────────────────────────────┤
│ Pareto Front: List<TestSuiteChromosome>                          │
│      │                                                            │
│      └─→ For each chromosome:                                    │
│           • Extract selected test indices                        │
│           • Map to test case names                               │
│           • Calculate coverage percentage                        │
│           • Calculate size percentage                            │
└────────────────────────┬─────────────────────────────────────────┘
                         │
                         ▼
┌──────────────────────────────────────────────────────────────────┐
│                         OUTPUT DATA                               │
├──────────────────────────────────────────────────────────────────┤
│ AlgorithmStats:                                                   │
│   • Algorithm name                                                │
│   • Repetition statistics                                        │
│   • Hypervolume metric                                           │
│   • Execution time                                               │
│                                                                   │
│ TestSuiteStats (per solution):                                   │
│   • Selected test case names: List<String>                       │
│   • Coverage achieved: double                                    │
│   • Suite size: double                                           │
└──────────────────────────────────────────────────────────────────┘
```

---

### **Genetic Operator Data Flow**

```
      PARENT 1              PARENT 2
     [T,F,T,F,T]          [F,T,F,T,F]
          │                     │
          └──────────┬──────────┘
                     ▼
              ┌─────────────┐
              │  CROSSOVER  │ (Uniform)
              └──────┬──────┘
                     │
          ┌──────────┴──────────┐
          ▼                     ▼
     OFFSPRING 1          OFFSPRING 2
     [T,T,T,T,T]          [F,F,F,F,F]
          │                     │
          ▼                     ▼
    ┌─────────────┐       ┌─────────────┐
    │  MUTATION   │       │  MUTATION   │ (Bit-flip)
    └──────┬──────┘       └──────┬──────┘
           │                     │
           ▼                     ▼
     [T,F,T,T,T]          [T,F,F,F,T]
           │                     │
           └──────────┬──────────┘
                      ▼
              ┌──────────────┐
              │  EVALUATION  │
              └──────┬───────┘
                     │
          ┌──────────┴──────────┐
          ▼                     ▼
    Coverage: 0.85          Coverage: 0.70
    Size: 0.60              Size: 0.40
```

---

## Summary

This test suite minimisation system implements a sophisticated multi-objective optimization framework with three distinct search strategies:

1. **Random Search**: Baseline random sampling
2. **Genetic Algorithm**: Evolutionary single-objective optimization
3. **NSGA-II**: Advanced multi-objective optimization with diversity preservation

The modular architecture separates concerns across layers (algorithms, chromosomes, operators, fitness functions), enabling:

- Easy algorithm comparison
- Extensible design for new algorithms
- Reusable genetic operators
- Flexible fitness function composition

The execution flow ensures fair comparison through:

- Controlled search budget (fitness evaluations)
- Multiple repetitions for statistical significance
- Standardized metrics (hypervolume, coverage, size)
- Consistent random seed management

The result is a comprehensive framework for empirical evaluation of search-based test suite minimisation techniques.
