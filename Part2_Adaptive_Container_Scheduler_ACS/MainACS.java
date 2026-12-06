import java.util.ArrayList;
import java.util.List;

/**
 * Standalone Runner for Part 2: Adaptive Container Scheduler (ACS).
 * Demonstrates the 3-Tier Multi-Level Feedback architecture:
 * 1. Tier 1: Round Robin for interactive containers
 * 2. Tier 2: Demotion to Non-Preemptive Priority for batch tasks
 * 3. Tier 3: Aging mechanism to prevent starvation
 */
public class MainACS {

    public static void main(String[] args) {
        System.out.println("==========================================================================================");
        System.out.println(" PART 2: ADAPTIVE CONTAINER SCHEDULER (ACS) SIMULATION");
        System.out.println(" Tier 1 (Round Robin) -> Tier 2 (Batch Demotion) -> Tier 3 (Aging Starvation Prevention)");
        System.out.println("==========================================================================================\n");

        AcsScheduler acs = new AcsScheduler();

        // 1. Assignment Test Case 1: Q = 3, CS = 0
        List<Process> tc1 = new ArrayList<>();
        tc1.add(new Process("P1", 0, 4, 2));
        tc1.add(new Process("P2", 1, 7, 3));
        tc1.add(new Process("P3", 3, 2, 1));

        System.out.println(">>> 1. Running Test Case 1 (Q = 3, CS = 0):");
        SimulationResult res1 = acs.schedule(tc1, 3, 0, 4);
        System.out.println(res1.getProcessMetricsTable());
        System.out.println(res1.getGanttChartString());
        System.out.println();

        // 2. Assignment Test Case 2: Q = 3, CS = 1, Aging = 4
        List<Process> tc2 = new ArrayList<>();
        tc2.add(new Process("P1", 0, 5, 4));
        tc2.add(new Process("P2", 1, 6, 2));
        tc2.add(new Process("P3", 4, 4, 3));

        System.out.println(">>> 2. Running Test Case 2 (Q = 3, CS = 1, Aging Interval = 4):");
        SimulationResult res2 = acs.schedule(tc2, 3, 1, 4);
        System.out.println(res2.getProcessMetricsTable());
        System.out.println(res2.getGanttChartString());
    }
}
