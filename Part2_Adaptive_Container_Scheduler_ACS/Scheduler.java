import java.util.List;

/**
 * Interface defining common scheduling behavior.
 */
public interface Scheduler {
    String getName();
    SimulationResult schedule(List<Process> inputProcesses, int quantum, int contextSwitch, int agingInterval);
}
