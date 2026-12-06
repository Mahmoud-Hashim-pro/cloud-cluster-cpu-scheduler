# Part 2: Adaptive Container Scheduler (ACS)

This folder contains the complete, self-contained implementation of the **Adaptive Container Scheduler (ACS)**.

## Architecture
- **Tier 1 (Round Robin):** New containers enter a Round Robin queue with static quantum `Q`. Designed to ensure fast response times for interactive services.
- **Tier 2 (Batch Demotion):** If a container consumes its full quantum `Q` without finishing, it is demoted to a Non-Preemptive Priority ready queue. Once scheduled, it runs without interruption until its burst completes, maximizing CPU throughput and eliminating preemption churn.
- **Tier 3 (Aging Starvation Prevention):** To prevent low-priority batch jobs from starving, their priority continuously increases while waiting in Tier 2:
  $$\text{Effective Priority} = \text{Initial Priority} - \lfloor \frac{\text{Wait Time}}{\text{Aging Interval}} \rfloor$$

## How to Compile & Run
```bash
# 1. Compile
javac *.java

# 2. Run
java MainACS
```
