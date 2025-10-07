# CVRP with Simulated Annealing

A Java implementation of the Capacitated Vehicle Routing Problem (CVRP) solver using Simulated Annealing metaheuristic.

## Prerequisites

Java 8 or higher
Command line terminal
## Quick Start

### Compile
```bash
javac -d bin src/cvrp/*.java
```

### Run
```bash
cd bin && java cvrp.Main
```

## Usage Options

**Standard testing** (reproducible results with fixed seed):
```bash
cd bin && java cvrp.Main
```

**Random instances** (different instances each run):
```bash
cd bin && java cvrp.Main --random
```

**Detailed validation** (shows route details):
```bash
cd bin && java cvrp.Main --validate