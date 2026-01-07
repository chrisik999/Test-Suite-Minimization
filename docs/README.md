# Test Suite Minimisation

A Java-based implementation of search-based software engineering techniques for minimizing test suites while preserving code coverage.

## Overview

This project implements multiple search algorithms to optimize test suites by reducing the number of test cases while maintaining code coverage. The primary goal is to minimize testing costs without sacrificing quality assurance.

## Features

- **Multiple Search Algorithms**:

  - Genetic Algorithm
  - NSGA-II (Non-dominated Sorting Genetic Algorithm II)
  - Random Search

- **Fitness Functions**:

  - Maximizing fitness functions
  - Minimizing fitness functions

- **Genetic Operators**:

  - Crossover for test suite chromosomes
  - Mutation for test suite chromosomes
  - Binary tournament selection

- **Coverage Analysis**:
  - Dynamic coverage tracking
  - Static coverage matrix loading
  - Support for multiple example classes

## Project Structure

```
src/
├── algorithms/           # Search algorithm implementations
├── chromosomes/          # Chromosome representations
├── crossover/           # Crossover operators
├── mutation/            # Mutation operators
├── selection/           # Selection strategies
├── fitness_functions/   # Fitness function implementations
├── stopping_conditions/ # Termination criteria
├── examples/            # Example classes for testing
└── utils/               # Utility classes

coverage_matrices/       # Pre-computed coverage matrices
test/                    # Unit tests
```

## Requirements

- Java 17 or higher
- Maven 3.x

## Dependencies

- **picocli** (4.7.6): Command-line interface
- **JUnit** (5.10.3): Testing framework
- **AssertJ** (3.26.3): Fluent assertions
- **Mockito** (5.12.0): Mocking framework
- **JaCoCo** (0.8.12): Code coverage

## Building the Project

```bash
mvn clean compile
```

## Running Tests

```bash
mvn test
```

## Usage

Run the test suite minimization with the following command:

```bash
java -jar target/Test-Suite-Minimisation-1.0.jar [OPTIONS] [algorithms...]
```

### Options

- `-c, --class <name>`: The name of the class under test (default: AddNumbers)
- `-p, --package <name>`: The package containing the class under test
- `-f, --max-evaluations <num>`: Maximum number of fitness evaluations (default: 1000)
- `-r, --repetitions <num>`: Number of search repetitions (default: 10)
- `-s, --seed <num>`: Use a fixed RNG seed for reproducibility

### Example

```bash
java -jar target/Test-Suite-Minimisation-1.0.jar -c Complex -f 2000 -r 20 GENETIC NSGA2
```

## Available Test Classes

The project includes several example classes with corresponding test suites:

- **AddNumbers**: Simple arithmetic operations
- **Complex**: Complex number operations
- **Lift**: Elevator simulation
- **Rational**: Rational number operations

## Coverage Matrices

Pre-computed coverage matrices are available in the `coverage_matrices/` directory for quick analysis without dynamic execution.

## Algorithm Details

### Genetic Algorithm

Single-objective optimization using genetic operators (selection, crossover, mutation) to evolve test suites.

### NSGA-II

Multi-objective optimization algorithm that handles multiple fitness objectives simultaneously using non-dominated sorting and crowding distance.

### Random Search

Baseline algorithm that randomly generates test suites for comparison purposes.

## Stopping Conditions

- Maximum fitness evaluations: Terminates after a specified number of fitness evaluations

## License

This project is part of the Software Engineering II course at the University of Passau.

## Authors

Developed as part of the Search-Based Software Engineering (SBSE) coursework.
