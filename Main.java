import javax.swing.SwingUtilities;
import java.util.Arrays;
import java.util.List;

/**
 * Unified Master CLI & GUI Launcher for CS241 Assignment 2:
 * Cloud-Cluster CPU Scheduling Simulator.
 *
 * Usage:
 *   java Main          Launch the Bonus Swing GUI
 *   java Main --test1  Run Test Case 1 (Q=3, CS=0) with Demotion Matrix & SJF comparison
 *   java Main --test2  Run Test Case 2 (Q=3, CS=1, Aging=4) with Demotion Matrix & SJF comparison
 *   java Main --all    Run all 5 benchmark test cases & Q/CS sensitivity grid
 *   java Main --help   Show command-line usage
 */
public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            SwingUtilities.invokeLater(() -> {
                SimulatorGUI gui = new SimulatorGUI();
                gui.setVisible(true);
            });
            return;
        }

        String flag = args[0].trim().toLowerCase();
        switch (flag) {
            case "--test1":
                runDetailedTestCase(TestCases.getTestCase1());
                break;
            case "--test2":
                runDetailedTestCase(TestCases.getTestCase2());
                break;
            case "--all":
                runAllBenchmarks();
                break;
            case "--gui":
                SwingUtilities.invokeLater(() -> {
                    SimulatorGUI gui = new SimulatorGUI();
                    gui.setVisible(true);
                });
                break;
            case "--help":
            case "-h":
                printHelp();
                break;
            default:
                System.err.println("Unknown option: " + args[0]);
                printHelp();
                System.exit(1);
        }
    }

    private static void printHelp() {
        System.out.println("CS241 Assignment 2 - Cloud-Cluster CPU Scheduling Simulator");
        System.out.println("Usage:");
        System.out.println("  java Main           Launch Graphical User Interface (Swing GUI)");
        System.out.println("  java Main --test1   Run Assignment Test Case 1 (Q=3, CS=0)");
        System.out.println("  java Main --test2   Run Assignment Test Case 2 (Q=3, CS=1, Aging=4)");
        System.out.println("  java Main --all     Run all benchmarks, SJF vs ACS comparison & Q/CS sensitivity");
    }

    private static void runDetailedTestCase(TestCases.TestCaseData tc) {
        AcsScheduler acs = new AcsScheduler();
        SjfScheduler sjf = new SjfScheduler();

        System.out.println("====================================================================================================");
        System.out.println(" " + tc.title + " | Q=" + tc.quantum + ", CS=" + tc.contextSwitch + ", Aging=" + tc.agingInterval);
        System.out.println("====================================================================================================\n");

        System.out.println(">>> 1. ADAPTIVE CONTAINER SCHEDULER (ACS) - HEURISTIC DEMOTION MATRIX");
        SimulationResult acsRes = acs.schedule(tc.processes, tc.quantum, tc.contextSwitch, tc.agingInterval);
        System.out.printf("%-5s | %-6s | %-38s | %-38s | %-45s%n",
                "Time", "Task", "Action / Execution Details", "Tier 1 (Round Robin)", "Tier 2 (Batch Priority & Aging)");
        System.out.println("-".repeat(146));
        for (TimeStepSnapshot s : acsRes.getSnapshots()) {
            System.out.printf("%-5d | %-6s | %-38s | %-38s | %-45s%n",
                    s.getTime(), s.getActiveProcess(), s.getAction(), s.getTier1State(), s.getTier2State());
            if (!s.getNotes().isEmpty()) {
                System.out.println("      >> AGING NOTE: " + s.getNotes());
            }
        }
        System.out.println();
        System.out.print(acsRes.getProcessMetricsTable());
        System.out.println(acsRes.getGanttChartString());

        System.out.println("\n>>> 2. PREEMPTIVE SHORTEST-JOB FIRST (SJF / SRTF)");
        SimulationResult sjfRes = sjf.schedule(tc.processes, tc.quantum, tc.contextSwitch, tc.agingInterval);
        System.out.print(sjfRes.getProcessMetricsTable());
        System.out.println(sjfRes.getGanttChartString());
    }

    private static void runAllBenchmarks() {
        List<TestCases.TestCaseData> all = Arrays.asList(
                TestCases.getTestCase1(),
                TestCases.getTestCase2(),
                TestCases.getTestCase3_CloudMixed(),
                TestCases.getTestCase4_AgingStarvation(),
                TestCases.getTestCase5_PreemptionSensitivity()
        );

        for (TestCases.TestCaseData tc : all) {
            runDetailedTestCase(tc);
            System.out.println();
        }

        AcsScheduler acs = new AcsScheduler();
        SjfScheduler sjf = new SjfScheduler();
        System.out.println("====================================================================================================");
        System.out.println(" SUMMARY COMPARISON: PREEMPTIVE SJF vs ADAPTIVE CONTAINER SCHEDULER (ACS)");
        System.out.println("====================================================================================================");
        System.out.printf("%-44s | %-10s | %-10s | %-10s | %-10s | %-10s%n",
                "Benchmark", "Scheduler", "Avg TT", "Avg WT", "Avg RT", "CPU Util");
        System.out.println("-".repeat(108));
        for (TestCases.TestCaseData tc : all) {
            SimulationResult rA = acs.schedule(tc.processes, tc.quantum, tc.contextSwitch, tc.agingInterval);
            SimulationResult rS = sjf.schedule(tc.processes, tc.quantum, tc.contextSwitch, tc.agingInterval);
            System.out.printf("%-44s | %-10s | %-10.2f | %-10.2f | %-10.2f | %-9.2f%%%n",
                    tc.title, "ACS", rA.getAverageTurnaroundTime(), rA.getAverageWaitingTime(),
                    rA.getAverageResponseTime(), rA.getCpuUtilization());
            System.out.printf("%-44s | %-10s | %-10.2f | %-10.2f | %-10.2f | %-9.2f%%%n",
                    "", "SJF", rS.getAverageTurnaroundTime(), rS.getAverageWaitingTime(),
                    rS.getAverageResponseTime(), rS.getCpuUtilization());
            System.out.println("-".repeat(108));
        }
    }
}
