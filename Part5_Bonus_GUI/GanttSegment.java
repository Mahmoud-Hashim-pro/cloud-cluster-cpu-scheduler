/**
 * Represents a single block in the Gantt chart timeline.
 */
public class GanttSegment {
    private String processName;
    private int startTime;
    private int endTime;
    private boolean isContextSwitch;
    private boolean isIdle;
    private int tier; // 1: Tier 1, 2: Tier 2, 0: SJF/None

    public GanttSegment(String processName, int startTime, int endTime, boolean isContextSwitch, boolean isIdle, int tier) {
        this.processName = processName;
        this.startTime = startTime;
        this.endTime = endTime;
        this.isContextSwitch = isContextSwitch;
        this.isIdle = isIdle;
        this.tier = tier;
    }

    public String getProcessName() {
        return processName;
    }

    public int getStartTime() {
        return startTime;
    }

    public int getEndTime() {
        return endTime;
    }

    public int getDuration() {
        return endTime - startTime;
    }

    public boolean isContextSwitch() {
        return isContextSwitch;
    }

    public boolean isIdle() {
        return isIdle;
    }

    public int getTier() {
        return tier;
    }

    public void setEndTime(int endTime) {
        this.endTime = endTime;
    }

    @Override
    public String toString() {
        return String.format("[%d-%d: %s%s]", startTime, endTime, processName, 
                isContextSwitch ? " (CS)" : (tier > 0 ? " (T" + tier + ")" : ""));
    }
}
