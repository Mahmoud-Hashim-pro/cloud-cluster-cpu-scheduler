# Part 5: Bonus Graphical User Interface (GUI)

This folder contains the complete, standalone **Graphical User Interface (GUI)** fulfilling the **Assignment 2 Bonus Requirement (1 mark)**.

## Key Features
1. **Interactive Process Queue Editor:**
   - Add custom processes with Arrival Time, Burst Time, and Priority.
   - Remove or clear processes with one click.
   - Load preconfigured benchmarks instantly (Test Case 1, Test Case 2, Mixed Cloud workload, Starvation test case).
2. **Algorithm & Parameter Controls:**
   - Choose between **Adaptive Container Scheduler (ACS)**, **Preemptive Shortest-Job First (SJF)**, or **Side-by-Side Comparison**.
   - Interactive spinners for Quantum ($Q$), Context Switch ($CS$), and Aging Interval.
3. **Visual Gantt Timeline:**
   - Custom-painted 2D timeline with distinct color coding per process.
   - Clear red blocks highlighting Context Switch ($CS$) overhead.
   - Time boundary markers and legend.
4. **Step-by-Step Demotion Matrix Inspector:**
   - Shows the active process, action, Tier 1 queue, Tier 2 queue, and explicit mathematical aging calculations at each time step.
5. **Live Parameter Sensitivity Matrix:**
   - Computes a dynamic multi-parameter sensitivity table directly inside the GUI.
6. **Export Feature:**
   - Export execution traces, Gantt timelines, and metrics to text/csv files.

## How to Compile & Run
```bash
# 1. Compile
javac *.java

# 2. Run
java MainGUI
```
*(Or simply `java SimulatorGUI`)*
