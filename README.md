# CS241: Operating System – 1 | Assignment 2
## Cloud-Cluster CPU Scheduling Simulator & Comprehensive Analysis

**Faculty:** Faculty of Computers and Artificial Intelligence, Cairo University  
**Teaching Assistant:** Eng. Randa Aymen  
**Group:** Group 6  
**Team Member Student IDs:**
- `20246094`
- `20246121`
- `20246155`
- `20246040`
- `20246095`

---

## Folder Organization (Mapped to Assignment Grading Criteria)

To avoid any misunderstanding and make evaluation effortless for the grading team, every part of the assignment has been structured into its own dedicated, self-contained directory:

```text
cloud-cluster-cpu-scheduler/
│
├── Part1_Preemptive_SJF/
│   ├── Preemptive Shortest-Job First (SJF / SRTF) scheduler
│   ├── Context switching (CS) integration
│   ├── MainSJF.java (Standalone runner)
│   └── README.md
│
├── Part2_Adaptive_Container_Scheduler_ACS/
│   ├── The 3-Tier Multi-Level Feedback Container Scheduler
│   ├── Tier 1 (Round Robin) -> Tier 2 (Batch Demotion) -> Tier 3 (Aging)
│   ├── MainACS.java (Standalone runner)
│   └── README.md
│
├── Part3_Demotion_Matrices_And_Testcases/
│   ├── Requirement 2 implementation
│   ├── Full time-step heuristic demotion matrices for Test Cases 1 & 2
│   ├── Step-by-step aging calculations & ready queue snapshots
│   ├── Effectiveness metrics (Waiting, Turnaround, Response, CPU Util)
│   ├── MainDemotionMatrix.java (Standalone runner)
│   └── README.md
│
├── Part4_Report_And_Analysis/
│   ├── A2_Report_Scheduling_G6.pdf (Official 5-page PDF Report for Requirement 3)
│   ├── figures/ (High-res 300 DPI charts: CS vs Q, CPU util vs Response, SJF vs ACS)
│   ├── generate_report_charts.py (Matplotlib chart generation script)
│   ├── generate_pdf_report.py (ReportLab PDF compilation script)
│   └── README.md
│
├── Part5_Bonus_GUI/
│   ├── [BONUS FEATURE - 1 MARK] Full Java Swing GUI
│   ├── Visual custom-painted 2D Gantt chart timeline with CS blocks
│   ├── Interactive process management & preset loaders
│   ├── Real-time demotion matrix inspector & sensitivity grid
│   ├── MainGUI.java (Standalone GUI launcher)
│   └── README.md
│
├── docs/
│   └── part1_sjf_code_guide.html (Interactive line-by-line code guide for Part 1)
│
├── CS241-Assignment2-Scheduling.pdf (Original Assignment Specification)
├── A2_Report_Scheduling_G6.pdf (Official Report copy at root for quick access)
├── Main.java (Unified Master CLI & GUI launcher)
├── *.java (Complete root source files for `javac *.java` execution)
├── .gitignore
└── README.md (This guide)
```

---

## Quick Start & Verification

### 1. Compile & Run Everything from the Root Directory
```bash
# Compile all source files at root
javac *.java

# Launch the Bonus GUI
java Main

# Or run Test Cases directly in the console:
java Main --test1    # Runs Assignment Test Case 1 (Q=3, CS=0)
java Main --test2    # Runs Assignment Test Case 2 (Q=3, CS=1, Aging=4)
java Main --all      # Runs all benchmarks & comparison against SJF
```

### 2. Run Individual Parts Independently
Each part folder is 100% self-contained and can be compiled and run on its own:
- **Part 1 (Preemptive SJF):**
  ```bash
  cd Part1_Preemptive_SJF
  javac *.java
  java MainSJF
  ```
- **Part 2 (ACS Scheduler):**
  ```bash
  cd Part2_Adaptive_Container_Scheduler_ACS
  javac *.java
  java MainACS
  ```
- **Part 3 (Demotion Matrices & Metrics):**
  ```bash
  cd Part3_Demotion_Matrices_And_Testcases
  javac *.java
  java MainDemotionMatrix
  ```
- **Part 5 (Bonus GUI):**
  ```bash
  cd Part5_Bonus_GUI
  javac *.java
  java MainGUI
  ```

---

## Specification Test Case Results Summary

### Test Case 1 ($Q=3, CS=0$):
| Process | Arrival Time | Burst Time | Priority | Response Time | Finish Time | Turnaround Time | Waiting Time |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **P1** | 0 | 4 | 2 | 0 | 9 | 9 | 5 |
| **P2** | 1 | 7 | 3 | 2 | 13 | 12 | 5 |
| **P3** | 3 | 2 | 1 | 3 | 8 | 5 | 3 |

- **Average Turnaround Time:** $(9 + 12 + 5)/3 = \mathbf{8.67}$ time units
- **Average Waiting Time:** $(5 + 5 + 3)/3 = \mathbf{4.33}$ time units
- **CPU Utilization:** $\mathbf{100.00\%}$

### Test Case 2 ($Q=3, CS=1$, Aging Interval = 4):
| Process | Arrival Time | Burst Time | Priority | Response Time | Finish Time | Turnaround Time | Waiting Time |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **P1** | 0 | 5 | 4 | 0 | 18 | 18 | 13 |
| **P2** | 1 | 6 | 2 | 3 | 15 | 14 | 8 |
| **P3** | 4 | 4 | 3 | 4 | 20 | 16 | 12 |

- **Average Turnaround Time:** $(18 + 14 + 16)/3 = \mathbf{16.00}$ time units
- **Average Waiting Time:** $(13 + 8 + 12)/3 = \mathbf{11.00}$ time units
- **CPU Utilization:** $15/20 = \mathbf{75.00\%}$ (5 time units spent in context switching)
