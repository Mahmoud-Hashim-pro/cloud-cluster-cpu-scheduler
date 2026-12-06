# Part 4: Report & Experimental Analysis (Requirement 3)

This folder contains the complete, formal PDF report and the data analysis pipeline answering all questions in **Requirement 3**.

## Contents
1. **`A2_Report_Scheduling_G6.pdf`**:
   The formal 5-page submission report:
   - System architecture and detailed descriptions of Preemptive SJF and Adaptive Container Scheduler (ACS).
   - Complete scheduling analysis tables and time-step traces for Test Case 1 ($Q=3, CS=0$) and Test Case 2 ($Q=3, CS=1$, Aging Interval = 4).
   - High-resolution comparative graphs showing the relation between Context Switching ($CS$) and Quantum ($Q$) on Average Waiting Time and Turnaround Time.
   - Deep trade-off analysis of Tier 2 non-preemptive demotion (CPU Utilization vs. Response Time).
   - Preemptive SJF vs. ACS feature and performance comparison.
   - Bonus GUI documentation.
2. **`figures/`**:
   High-resolution (300 DPI) publication-grade charts:
   - `cs_q_waiting_time.png`: Relation of $CS$ and $Q$ on Average Waiting Time.
   - `cs_q_turnaround_time.png`: Relation of $CS$ and $Q$ on Average Turnaround Time.
   - `cpu_util_vs_response_time.png`: Trade-off between CPU Utilization and Response Time as $Q$ increases.
   - `sjf_vs_acs_comparison.png`: Bar chart comparison of SJF vs ACS across benchmarks.
3. **Python Generation Scripts**:
   - `generate_report_charts.py`: Generates the figures using Matplotlib.
   - `generate_pdf_report.py`: Builds the formal PDF report using ReportLab.
