/**
 * Represents the detailed heuristic demotion matrix and queue states at a single time step.
 */
public class TimeStepSnapshot {
    private int time;
    private String activeProcess;
    private String action;
    private String tier1State;
    private String tier2State;
    private String readyQueueState; // For SJF
    private String notes;

    public TimeStepSnapshot(int time, String activeProcess, String action, 
                            String tier1State, String tier2State, String notes) {
        this.time = time;
        this.activeProcess = activeProcess;
        this.action = action;
        this.tier1State = tier1State;
        this.tier2State = tier2State;
        this.readyQueueState = "";
        this.notes = notes != null ? notes : "";
    }

    public TimeStepSnapshot(int time, String activeProcess, String action, String readyQueueState, String notes) {
        this.time = time;
        this.activeProcess = activeProcess;
        this.action = action;
        this.tier1State = "";
        this.tier2State = "";
        this.readyQueueState = readyQueueState;
        this.notes = notes != null ? notes : "";
    }

    public int getTime() {
        return time;
    }

    public String getActiveProcess() {
        return activeProcess;
    }

    public String getAction() {
        return action;
    }

    public String getTier1State() {
        return tier1State;
    }

    public String getTier2State() {
        return tier2State;
    }

    public String getReadyQueueState() {
        return readyQueueState;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Time: %2d | Active: %-4s | %s", time, activeProcess, action));
        if (!tier1State.isEmpty()) {
            sb.append("\n        ").append(tier1State);
        }
        if (!tier2State.isEmpty()) {
            sb.append("\n        ").append(tier2State);
        }
        if (!readyQueueState.isEmpty()) {
            sb.append("\n        Ready: ").append(readyQueueState);
        }
        if (!notes.isEmpty()) {
            sb.append("\n        Notes: ").append(notes);
        }
        return sb.toString();
    }
}
