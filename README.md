# University Course Planner

Data Structures individual term project (Project 4) implemented in Java using Princeton `algs4`.

## Requirements
- JDK 17+
- Princeton `algs4.jar` placed in `libs/algs4.jar`

## Build and Run
```bash
mkdir -p out
javac -cp .:libs/algs4.jar -d out $(find src -name "*.java")
java -ea -cp out:libs/algs4.jar planner.test.CoursePlannerTest
java -cp out:libs/algs4.jar planner.app.CoursePlannerApp data/curriculum_30_50.csv
```

## Core Components
- `planner.graph.CourseGraph`: Graph wrapper over `algs4.Digraph` and `algs4.HashST`, with rebuild-based removal and cycle checks.
- `planner.algo.KahnTopologicalSort`: Independent queue-based topological sort (Kahn's algorithm).
- `planner.algo.BenchmarkRunner`: Scaling comparison between DFS reverse-postorder and Kahn's algorithm.
- `planner.data.CurriculumGenerator`: Synthetic DAG generator and CSV exporter.
