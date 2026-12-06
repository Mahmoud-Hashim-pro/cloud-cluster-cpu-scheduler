/**
 * Standalone Runner for Part 3: Requirement 2 Heuristic Demotion Matrices.
 * Outputs time-step queue states, aging calculations, and effectiveness metrics.
 */
public class MainDemotionMatrix {

    public static void main(String[] args) {
        System.out.println("****************************************************************************************************");
        System.out.println(" REQUIREMENT 2: HEURISTIC DEMOTION MATRICES & EFFECTIVENESS MEASUREMENTS FOR EACH TIME STEP");
        System.out.println("****************************************************************************************************\n");

        runTestCase(TestCases.getTestCase1());
        System.out.println("\n\n");
        runTestCase(TestCases.getTestCase2());
    }

    private static void runTestCase(TestCases.TestCaseData tc) {
        System.out.println("====================================================================================================");
        System.out.println(" HEURISTIC DEMOTION MATRIX TRACE: " + tc.title);
        System.out.println(" Parameters: Quantum Q = " + tc.quantum + ", Context Switch CS = " + tc.contextSwitch + ", Aging Interval = " + tc.agingInterval);
        System.out.println("====================================================================================================");

        AcsScheduler acs = new AcsScheduler();
        SimulationResult res = acs.schedule(tc.processes, tc.quantum, tc.contextSwitch, tc.agingInterval);

        System.out.printf("%-5s | %-6s | %-38s | %-38s | %-45s\n",
                "Time", "Task", "Action / Execution Details", "Tier 1 (Round Robin)", "Tier 2 (Batch Priority & Aging)");
        System.out.println("-".repeat(146));

        for (TimeStepSnapshot s : res.getSnapshots()) {
            System.out.printf("%-5d | %-6s | %-38s | %-38s | %-45s\n",
                    s.getTime(), s.getActiveProcess(), s.getAction(), s.getTier1State(), s.getTier2State());
            if (!s.getNotes().isEmpty()) {
                System.out.println("      >> AGING NOTE: " + s.getNotes());
            }
        }

        System.out.println("\n--- SCHEDULER EFFECTIVENESS METRICS (Requirement 2) ---");
        System.out.print(res.getProcessMetricsTable());
        System.out.println();
        System.out.println(res.getGanttChartString());
    }
}
