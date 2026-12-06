import java.util.ArrayList;
import java.util.List;

/**
 * Provides benchmark test cases including the assignment specifications and custom cloud workloads.
 */
public class TestCases {

    public static class TestCaseData {
        public String title;
        public List<Process> processes;
        public int quantum;
        public int contextSwitch;
        public int agingInterval;

        public TestCaseData(String title, List<Process> processes, int quantum, int contextSwitch, int agingInterval) {
            this.title = title;
            this.processes = processes;
            this.quantum = quantum;
            this.contextSwitch = contextSwitch;
            this.agingInterval = agingInterval;
        }
    }

    public static TestCaseData getTestCase1() {
        List<Process> procs = new ArrayList<>();
        procs.add(new Process("P1", 0, 4, 2));
        procs.add(new Process("P2", 1, 7, 3));
        procs.add(new Process("P3", 3, 2, 1));
        return new TestCaseData("Test Case 1 (Q=3, CS=0)", procs, 3, 0, 4);
    }

    public static TestCaseData getTestCase2() {
        List<Process> procs = new ArrayList<>();
        procs.add(new Process("P1", 0, 5, 4));
        procs.add(new Process("P2", 1, 6, 2));
        procs.add(new Process("P3", 4, 4, 3));
        return new TestCaseData("Test Case 2 (Q=3, CS=1, Aging=4)", procs, 3, 1, 4);
    }

    public static TestCaseData getTestCase3_CloudMixed() {
        List<Process> procs = new ArrayList<>();
        procs.add(new Process("C1-Web", 0, 3, 2));        // Interactive web request
        procs.add(new Process("C2-PyTorch", 1, 10, 4));    // Heavy ML batch job
        procs.add(new Process("C3-API", 2, 2, 1));        // Low latency API call
        procs.add(new Process("C4-DBBackup", 4, 8, 5));   // Heavy backup batch job
        procs.add(new Process("C5-Metrics", 6, 3, 3));    // Periodic telemetry task
        return new TestCaseData("Test Case 3: Mixed Cloud Workload (5 Containers)", procs, 3, 1, 4);
    }

    public static TestCaseData getTestCase4_AgingStarvation() {
        List<Process> procs = new ArrayList<>();
        procs.add(new Process("Batch-LowPri", 0, 8, 9));  // Very low initial priority
        procs.add(new Process("Job-A", 1, 4, 3));
        procs.add(new Process("Job-B", 2, 5, 2));
        procs.add(new Process("Job-C", 5, 6, 1));
        return new TestCaseData("Test Case 4: Starvation Prevention via Aging", procs, 3, 1, 3);
    }

    public static TestCaseData getTestCase5_PreemptionSensitivity() {
        List<Process> procs = new ArrayList<>();
        procs.add(new Process("P1", 0, 8, 3));
        procs.add(new Process("P2", 2, 4, 1));
        procs.add(new Process("P3", 4, 2, 2));
        procs.add(new Process("P4", 5, 1, 1));
        return new TestCaseData("Test Case 5: Frequent Preemption Sensitivity", procs, 2, 1, 4);
    }
}
