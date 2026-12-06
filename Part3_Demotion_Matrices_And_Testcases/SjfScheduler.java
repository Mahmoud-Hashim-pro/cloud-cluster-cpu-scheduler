import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Preemptive Shortest-Job First (SJF) / Shortest Remaining Time First (SRTF):
 * - The process with the shortest remaining burst time is always scheduled.
 * - If a newly arrived process has a remaining burst strictly smaller than the currently
 *   executing process, the running process is preempted.
 * - Context switching (CS) overhead is accounted for whenever the CPU switches tasks.
 */
public class SjfScheduler implements Scheduler {

    @Override
    public String getName() {
        return "Preemptive Shortest-Job First (SJF)";
    }

    @Override
    public SimulationResult schedule(List<Process> inputProcesses, int quantum, int contextSwitch, int agingInterval) {
        List<Process> processes = new ArrayList<>();
        for (Process p : inputProcesses) {
            processes.add(p.copy());
        }

        List<Process> unvisited = new ArrayList<>(processes);
        unvisited.sort(Comparator.comparingInt(Process::getArrivalTime));

        List<Process> readyQueue = new ArrayList<>();
        List<Process> completed = new ArrayList<>();
        List<TimeStepSnapshot> snapshots = new ArrayList<>();
        List<GanttSegment> ganttSegments = new ArrayList<>();

        int t = 0;
        Process running = null;
        Process lastProcessOnCpu = null;
        int csRemaining = 0;
        Process nextProc = null;
        String csDescription = "";

        while (completed.size() < processes.size()) {
            // 1. Check newly arrived tasks at time t
            List<Process> newlyArrived = new ArrayList<>();
            for (Process p : unvisited) {
                if (p.getArrivalTime() == t) {
                    newlyArrived.add(p);
                }
            }
            for (Process p : newlyArrived) {
                readyQueue.add(p);
                unvisited.remove(p);
            }

            // Ready queue display string
            String readyStr = formatReadyQueue(readyQueue);

            // 2. Preemption check if a process is running
            if (running != null && !readyQueue.isEmpty()) {
                readyQueue.sort(Comparator.comparingInt(Process::getRemainingTime)
                        .thenComparingInt(Process::getArrivalTime)
                        .thenComparing(Process::getName));

                Process shortestReady = readyQueue.get(0);
                if (shortestReady.getRemainingTime() < running.getRemainingTime()) {
                    // Preemption occurs!
                    Process preempted = running;
                    readyQueue.remove(0);
                    readyQueue.add(preempted);
                    running = null;

                    if (contextSwitch > 0) {
                        csRemaining = contextSwitch;
                        nextProc = shortestReady;
                        csDescription = "Preemption: Context switch saves " + preempted.getName() + " and loads " + shortestReady.getName();

                        snapshots.add(new TimeStepSnapshot(t, "CS", csDescription, formatReadyQueue(readyQueue), "Preempted " + preempted.getName()));
                        addGanttUnit(ganttSegments, "CS", t, true, false);

                        csRemaining--;
                        if (csRemaining == 0) {
                            running = nextProc;
                            if (running.getStartTime() == -1) {
                                running.setStartTime(t + 1);
                            }
                        }
                        t++;
                        continue;
                    } else {
                        running = shortestReady;
                        if (running.getStartTime() == -1) {
                            running.setStartTime(t);
                        }
                    }
                }
            }

            // 3. Handle active Context Switch
            if (csRemaining > 0) {
                snapshots.add(new TimeStepSnapshot(t, "CS", csDescription, readyStr, ""));
                addGanttUnit(ganttSegments, "CS", t, true, false);

                csRemaining--;
                if (csRemaining == 0) {
                    running = nextProc;
                    if (running != null && running.getStartTime() == -1) {
                        running.setStartTime(t + 1);
                    }
                }
                t++;
                continue;
            }

            // 4. If CPU is idle, select shortest job from ready queue
            if (running == null) {
                if (!readyQueue.isEmpty()) {
                    readyQueue.sort(Comparator.comparingInt(Process::getRemainingTime)
                            .thenComparingInt(Process::getArrivalTime)
                            .thenComparing(Process::getName));

                    Process candidate = readyQueue.remove(0);
                    // Only incur context switch overhead when switching from a different running process
                    boolean needsContextSwitch = (contextSwitch > 0 && lastProcessOnCpu != null && lastProcessOnCpu != candidate);
                    if (needsContextSwitch) {
                        csRemaining = contextSwitch;
                        nextProc = candidate;
                        csDescription = "Context switch loads " + candidate.getName();

                        snapshots.add(new TimeStepSnapshot(t, "CS", csDescription, formatReadyQueue(readyQueue), ""));
                        addGanttUnit(ganttSegments, "CS", t, true, false);

                        csRemaining--;
                        if (csRemaining == 0) {
                            running = nextProc;
                            if (running != null && running.getStartTime() == -1) {
                                running.setStartTime(t + 1);
                            }
                        }
                        t++;
                        continue;
                    } else {
                        running = candidate;
                        if (running.getStartTime() == -1) {
                            running.setStartTime(t);
                        }
                    }
                }
            }

            // 5. Execute running process
            if (running != null) {
                String action = "Running " + running.getName() + " (remaining: " + running.getRemainingTime() + ")";
                snapshots.add(new TimeStepSnapshot(t, running.getName(), action, formatReadyQueue(readyQueue), ""));
                addGanttUnit(ganttSegments, running.getName(), t, false, false);

                lastProcessOnCpu = running;
                running.decrementRemainingTime();
                t++;

                if (running.getRemainingTime() == 0) {
                    running.setFinishTime(t);
                    completed.add(running);
                    running = null;
                }
            } else {
                // CPU is Idle
                lastProcessOnCpu = null;
                snapshots.add(new TimeStepSnapshot(t, "IDLE", "CPU Idle", readyStr, ""));
                addGanttUnit(ganttSegments, "IDLE", t, false, true);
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

    private String formatReadyQueue(List<Process> queue) {
        if (queue.isEmpty()) {
            return "[Empty]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < queue.size(); i++) {
            Process p = queue.get(i);
            sb.append(p.getName()).append("(remaining: ").append(p.getRemainingTime()).append(")");
            if (i < queue.size() - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private void addGanttUnit(List<GanttSegment> segments, String name, int t,
                              boolean isCS, boolean isIdle) {
        if (!segments.isEmpty()) {
            GanttSegment last = segments.get(segments.size() - 1);
            if (last.getProcessName().equals(name) && last.isContextSwitch() == isCS &&
                last.isIdle() == isIdle && last.getEndTime() == t) {
                last.setEndTime(t + 1);
                return;
            }
        }
        segments.add(new GanttSegment(name, t, t + 1, isCS, isIdle, 0));
    }
}
