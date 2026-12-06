import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Adaptive Container Scheduler (ACS):
 * - Tier 1 (Round Robin): Static quantum Q for fast interactive response.
 * - Tier 2 (Demotion): Non-Preemptive Priority queue for CPU-bound batch tasks.
 * - Tier 3 (Aging): Periodically increases priority of waiting Tier 2 tasks to prevent starvation.
 * - Context switching (CS) is accurately accounted for across state transitions.
 */
public class AcsScheduler implements Scheduler {

    @Override
    public String getName() {
        return "Adaptive Container Scheduler (ACS)";
    }

    @Override
    public SimulationResult schedule(List<Process> inputProcesses, int quantum, int contextSwitch, int agingInterval) {
        // Clone processes so input remains untouched
        List<Process> processes = new ArrayList<>();
        for (Process p : inputProcesses) {
            processes.add(p.copy());
        }

        List<Process> unvisited = new ArrayList<>(processes);
        unvisited.sort(Comparator.comparingInt(Process::getArrivalTime));

        List<Process> tier1 = new ArrayList<>();
        List<Process> tier2 = new ArrayList<>();
        List<Process> completed = new ArrayList<>();
        List<TimeStepSnapshot> snapshots = new ArrayList<>();
        List<GanttSegment> ganttSegments = new ArrayList<>();

        int t = 0;
        Process running = null;
        Process lastProcessOnCpu = null;
        int runningTier = 0;
        int quantumUsed = 0;

        int csRemaining = 0;
        Process nextProc = null;
        int nextTier = 0;
        String csDescription = "";

        while (completed.size() < processes.size()) {
            // 1. Process newly arrived tasks at time t
            List<Process> newlyArrived = new ArrayList<>();
            for (Process p : unvisited) {
                if (p.getArrivalTime() == t) {
                    newlyArrived.add(p);
                }
            }
            for (Process p : newlyArrived) {
                p.setCurrentTier(1);
                tier1.add(p);
                unvisited.remove(p);
            }

            // 2. Update Aging for processes in Tier 2
            StringBuilder agingNotes = new StringBuilder();
            for (Process p : tier2) {
                int waitTime = t - p.getTier2EntryTime();
                int aging = (agingInterval > 0) ? (waitTime / agingInterval) : 0;
                p.setEffectivePriority(p.getInitialPriority() - aging);
            }

            // Prepare snapshot strings
            String t1Str = formatTierQueue("Tier 1", tier1);
            String t2Str = formatTierQueue("Tier 2", tier2);

            // 3. Handle active Context Switch
            if (csRemaining > 0) {
                snapshots.add(new TimeStepSnapshot(t, "CS", csDescription, t1Str, t2Str, agingNotes.toString()));
                addGanttUnit(ganttSegments, "CS", t, true, false, 0);

                csRemaining--;
                if (csRemaining == 0) {
                    running = nextProc;
                    runningTier = nextTier;
                    quantumUsed = 0;
                    if (running != null && running.getStartTime() == -1) {
                        running.setStartTime(t + 1);
                    }
                }
                t++;
                continue;
            }

            // 4. If CPU is idle / ready for next task, select one
            if (running == null) {
                Process candidate = null;
                int candidateTier = 0;

                if (!tier1.isEmpty()) {
                    candidate = tier1.remove(0);
                    candidateTier = 1;
                } else if (!tier2.isEmpty()) {
                    // In Tier 2, select process with highest priority (lowest numerical value)
                    // Tie-breaker: earlier arrival time, then name
                    tier2.sort(Comparator.comparingInt(Process::getEffectivePriority)
                            .thenComparingInt(Process::getArrivalTime)
                            .thenComparing(Process::getName));

                    // Build aging explanation note when selecting from Tier 2
                    for (Process p : tier2) {
                        int w = t - p.getTier2EntryTime();
                        int ag = (agingInterval > 0) ? (w / agingInterval) : 0;
                        agingNotes.append(String.format("%s: Waited %d units (T=%d to T=%d). Aging: [%d/%d]=%d. Effective Priority = %d - %d = %d. ",
                                p.getName(), w, p.getTier2EntryTime(), t, w, agingInterval, ag,
                                p.getInitialPriority(), ag, p.getEffectivePriority()));
                    }

                    candidate = tier2.remove(0);
                    candidateTier = 2;
                }

                if (candidate != null) {
                    // Only incur context switch overhead when switching from a different running process
                    boolean needsContextSwitch = (contextSwitch > 0 && lastProcessOnCpu != null && lastProcessOnCpu != candidate);
                    if (needsContextSwitch) {
                        csRemaining = contextSwitch;
                        nextProc = candidate;
                        nextTier = candidateTier;
                        csDescription = "Context switch loads " + candidate.getName();

                        snapshots.add(new TimeStepSnapshot(t, "CS", csDescription, t1Str, t2Str, agingNotes.toString()));
                        addGanttUnit(ganttSegments, "CS", t, true, false, 0);

                        csRemaining--;
                        if (csRemaining == 0) {
                            running = nextProc;
                            runningTier = nextTier;
                            quantumUsed = 0;
                            if (running != null && running.getStartTime() == -1) {
                                running.setStartTime(t + 1);
                            }
                        }
                        t++;
                        continue;
                    } else {
                        running = candidate;
                        runningTier = candidateTier;
                        quantumUsed = 0;
                        if (running.getStartTime() == -1) {
                            running.setStartTime(t);
                        }
                    }
                }
            }

            // 5. Execute running process
            if (running != null) {
                String action = "Running " + running.getName() + " (remaining: " + running.getRemainingTime() + ")";
                snapshots.add(new TimeStepSnapshot(t, running.getName(), action, t1Str, t2Str, agingNotes.toString()));
                addGanttUnit(ganttSegments, running.getName(), t, false, false, runningTier);

                lastProcessOnCpu = running;
                running.decrementRemainingTime();
                quantumUsed++;
                t++;

                // Check termination or quantum expiration
                if (running.getRemainingTime() == 0) {
                    running.setFinishTime(t);
                    completed.add(running);
                    running = null;
                    runningTier = 0;
                    quantumUsed = 0;
                } else if (runningTier == 1 && quantumUsed == quantum) {
                    // Demote to Tier 2 (Batch Queue)
                    running.setTier2EntryTime(t);
                    running.setCurrentTier(2);
                    tier2.add(running);
                    running = null;
                    runningTier = 0;
                    quantumUsed = 0;
                }
            } else {
                // CPU is Idle
                lastProcessOnCpu = null;
                snapshots.add(new TimeStepSnapshot(t, "IDLE", "CPU Idle", t1Str, t2Str, ""));
                addGanttUnit(ganttSegments, "IDLE", t, false, true, 0);
                t++;
            }
        }

        // Return sorted results matching original order
        List<Process> orderedProcesses = new ArrayList<>();
        for (Process orig : inputProcesses) {
            for (Process comp : completed) {
                if (comp.getName().equals(orig.getName())) {
                    orderedProcesses.add(comp);
                    break;
                }
            }
        }

        return new SimulationResult(getName(), quantum, contextSwitch, agingInterval,
                orderedProcesses, snapshots, ganttSegments);
    }

    private String formatTierQueue(String tierName, List<Process> queue) {
        if (queue.isEmpty()) {
            return tierName + ": [Empty]";
        }
        StringBuilder sb = new StringBuilder(tierName).append(": [");
        for (int i = 0; i < queue.size(); i++) {
            Process p = queue.get(i);
            sb.append(p.getName()).append(" (remaining: ").append(p.getRemainingTime())
              .append(", Priority: ").append(p.getEffectivePriority()).append(")");
            if (i < queue.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private void addGanttUnit(List<GanttSegment> segments, String name, int t,
                              boolean isCS, boolean isIdle, int tier) {
        if (!segments.isEmpty()) {
            GanttSegment last = segments.get(segments.size() - 1);
            if (last.getProcessName().equals(name) && last.isContextSwitch() == isCS &&
                last.isIdle() == isIdle && last.getTier() == tier && last.getEndTime() == t) {
                last.setEndTime(t + 1);
                return;
            }
        }
        segments.add(new GanttSegment(name, t, t + 1, isCS, isIdle, tier));
    }
}
