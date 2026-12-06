import java.util.ArrayList;
import java.util.List;

/**
 * Aggregates all simulation performance metrics, logs, and Gantt charts.
 */
public class SimulationResult {
    private String algorithmName;
    private int quantum;
    private int contextSwitch;
    private int agingInterval;
    private List<Process> processes;
    private List<TimeStepSnapshot> snapshots;
    private List<GanttSegment> ganttSegments;
    private int totalTime;
    private int cpuBusyTime;
    private int totalContextSwitchTime;
    private int idleTime;
    private double averageWaitingTime;
    private double averageTurnaroundTime;
    private double averageResponseTime;
    private double cpuUtilization;
    private double throughput;

    public SimulationResult(String algorithmName, int quantum, int contextSwitch, int agingInterval,
                            List<Process> processes, List<TimeStepSnapshot> snapshots, 
                            List<GanttSegment> ganttSegments) {
        this.algorithmName = algorithmName;
        this.quantum = quantum;
        this.contextSwitch = contextSwitch;
        this.agingInterval = agingInterval;
        this.processes = processes != null ? processes : new ArrayList<>();
        this.snapshots = snapshots != null ? snapshots : new ArrayList<>();
        this.ganttSegments = ganttSegments != null ? ganttSegments : new ArrayList<>();
        computeMetrics();
    }

    private void computeMetrics() {
        if (processes.isEmpty()) {
            return;
        }

        double totalWait = 0;
        double totalTurnaround = 0;
        double totalResponse = 0;
        int maxFinish = 0;

        for (Process p : processes) {
            totalWait += p.getWaitingTime();
            totalTurnaround += p.getTurnaroundTime();
            totalResponse += Math.max(0, p.getResponseTime());
            if (p.getFinishTime() > maxFinish) {
                maxFinish = p.getFinishTime();
            }
        }

        this.totalTime = maxFinish;
        this.averageWaitingTime = totalWait / processes.size();
        this.averageTurnaroundTime = totalTurnaround / processes.size();
        this.averageResponseTime = totalResponse / processes.size();

        int busy = 0;
        int cs = 0;
        int idle = 0;
        for (GanttSegment seg : ganttSegments) {
            int duration = seg.getDuration();
            if (seg.isContextSwitch()) {
                cs += duration;
            } else if (seg.isIdle()) {
                idle += duration;
            } else {
                busy += duration;
            }
        }
        this.cpuBusyTime = busy;
        this.totalContextSwitchTime = cs;
        this.idleTime = idle;

        if (totalTime > 0) {
            this.cpuUtilization = (double) busy / totalTime * 100.0;
            this.throughput = (double) processes.size() / totalTime;
        } else {
            this.cpuUtilization = 0.0;
            this.throughput = 0.0;
        }
    }

    // Getters
    public String getAlgorithmName() { return algorithmName; }
    public int getQuantum() { return quantum; }
    public int getContextSwitch() { return contextSwitch; }
    public int getAgingInterval() { return agingInterval; }
    public List<Process> getProcesses() { return processes; }
    public List<TimeStepSnapshot> getSnapshots() { return snapshots; }
    public List<GanttSegment> getGanttSegments() { return ganttSegments; }
    public int getTotalTime() { return totalTime; }
    public int getCpuBusyTime() { return cpuBusyTime; }
    public int getTotalContextSwitchTime() { return totalContextSwitchTime; }
    public int getIdleTime() { return idleTime; }
    public double getAverageWaitingTime() { return averageWaitingTime; }
    public double getAverageTurnaroundTime() { return averageTurnaroundTime; }
    public double getAverageResponseTime() { return averageResponseTime; }
    public double getCpuUtilization() { return cpuUtilization; }
    public double getThroughput() { return throughput; }

    public String getProcessMetricsTable() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-8s | %-12s | %-10s | %-16s | %-12s | %-15s | %-12s | %-12s\n",
                "Process", "Arrival Time", "Burst Time", "Initial Priority", "Response Time", "Finish Time", "Turnaround", "Waiting Time"));
        sb.append("-".repeat(108)).append("\n");
        for (Process p : processes) {
            sb.append(String.format("%-8s | %-12d | %-10d | %-16d | %-12d | %-15d | %-12d | %-12d\n",
                    p.getName(), p.getArrivalTime(), p.getBurstTime(), p.getInitialPriority(),
                    p.getResponseTime(), p.getFinishTime(), p.getTurnaroundTime(), p.getWaitingTime()));
        }
        sb.append("-".repeat(108)).append("\n");
        sb.append(String.format("Average Turnaround Time: %.2f time units\n", averageTurnaroundTime));
        sb.append(String.format("Average Waiting Time:    %.2f time units\n", averageWaitingTime));
        sb.append(String.format("Average Response Time:   %.2f time units\n", averageResponseTime));
        sb.append(String.format("CPU Utilization:         %.2f%%\n", cpuUtilization));
        sb.append(String.format("Throughput:              %.4f processes/unit\n", throughput));
        return sb.toString();
    }

    public String getGanttChartString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Gantt Chart:\n");
        sb.append("|");
        for (GanttSegment seg : ganttSegments) {
            String label = seg.isContextSwitch() ? "CS" : (seg.isIdle() ? "IDLE" : seg.getProcessName());
            sb.append(String.format(" %-4s |", label));
        }
        sb.append("\n");
        if (!ganttSegments.isEmpty()) {
            sb.append(ganttSegments.get(0).getStartTime());
            for (GanttSegment seg : ganttSegments) {
                sb.append(String.format("%7d", seg.getEndTime()));
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}
