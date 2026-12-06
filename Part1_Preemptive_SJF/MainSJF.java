import java.util.ArrayList;
import java.util.List;

/**
 * Standalone Runner for Part 1: Preemptive Shortest-Job First (SJF / SRTF) Scheduling.
 * Evaluates SJF under different Context Switching (CS) values.
 */
public class MainSJF {

    public static void main(String[] args) {
        System.out.println("==========================================================================================");
        System.out.println(" PART 1: PREEMPTIVE SHORTEST-JOB FIRST (SJF / SRTF) SIMULATION");
        System.out.println(" Context switching (CS) is accounted for in all preemptions & dispatches.");
        System.out.println("==========================================================================================\n");

        SjfScheduler sjf = new SjfScheduler();

        // 1. Test Case 1 with CS = 0
        List<Process> tc1 = new ArrayList<>();
        tc1.add(new Process("P1", 0, 4, 2));
        tc1.add(new Process("P2", 1, 7, 3));
        tc1.add(new Process("P3", 3, 2, 1));

        System.out.println(">>> 1. Running Test Case 1 (CS = 0):");
        SimulationResult res1 = sjf.schedule(tc1, 3, 0, 4);
        System.out.println(res1.getProcessMetricsTable());
        System.out.println(res1.getGanttChartString());
        System.out.println();

        // 2. Test Case 1 with CS = 1 (Showing Preemption Penalty)
        System.out.println(">>> 2. Running Test Case 1 with Context Switch Overhead (CS = 1):");
        SimulationResult res1_cs1 = sjf.schedule(tc1, 3, 1, 4);
        System.out.println(res1_cs1.getProcessMetricsTable());
        System.out.println(res1_cs1.getGanttChartString());
        System.out.println();

        // 3. Test Case 2 with CS = 1
        List<Process> tc2 = new ArrayList<>();
        tc2.add(new Process("P1", 0, 5, 4));
        tc2.add(new Process("P2", 1, 6, 2));
        tc2.add(new Process("P3", 4, 4, 3));

        System.out.println(">>> 3. Running Test Case 2 (CS = 1):");
        SimulationResult res2 = sjf.schedule(tc2, 3, 1, 4);
        System.out.println(res2.getProcessMetricsTable());
        System.out.println(res2.getGanttChartString());
    }
}
