# Part 1: Preemptive Shortest-Job First (SJF / SRTF)

This folder contains the complete, self-contained implementation of the **Preemptive Shortest-Job First (SJF)** CPU scheduling algorithm (also known as Shortest Remaining Time First - SRTF).

## Features
- **Strict Preemption Rule:** Whenever a new task arrives with remaining burst strictly less than the currently running task, preemption is immediately triggered.
- **Accurate Context Switching (`CS`):** Accounts for CPU state save/restore overhead whenever tasks are preempted or switched.
- **Metrics Computation:** Calculates Response Time, Waiting Time, Turnaround Time, CPU Utilization, and Throughput.

## How to Compile & Run
```bash
# 1. Compile
javac *.java

# 2. Run
java MainSJF
```
