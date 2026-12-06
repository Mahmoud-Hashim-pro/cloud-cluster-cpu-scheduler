/**
 * Represents a process / container task in the Cloud-Cluster CPU Scheduling simulator.
 */
public class Process implements Cloneable {
    private String name;
    private int arrivalTime;
    private int burstTime;
    private int initialPriority;
    
    // Dynamic execution state
    private int remainingTime;
    private int effectivePriority;
    private int currentTier; // 1: Tier 1 (RR), 2: Tier 2 (Priority)
    private int tier2EntryTime;
    private int startTime; // First time scheduled on CPU
    private int finishTime;
    private int waitingTime;
    private int turnaroundTime;
    private int responseTime;

    public Process(String name, int arrivalTime, int burstTime, int initialPriority) {
        this.name = name;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.initialPriority = initialPriority;
        this.remainingTime = burstTime;
        this.effectivePriority = initialPriority;
        this.currentTier = 1;
        this.tier2EntryTime = -1;
        this.startTime = -1;
        this.finishTime = 0;
        this.waitingTime = 0;
        this.turnaroundTime = 0;
        this.responseTime = -1;
    }

    public Process(String name, int arrivalTime, int burstTime) {
        this(name, arrivalTime, burstTime, 0);
    }

    public Process copy() {
        Process p = new Process(this.name, this.arrivalTime, this.burstTime, this.initialPriority);
        p.remainingTime = this.burstTime;
        p.effectivePriority = this.initialPriority;
        p.currentTier = 1;
        p.tier2EntryTime = -1;
        p.startTime = -1;
        p.finishTime = 0;
        p.waitingTime = 0;
        p.turnaroundTime = 0;
        p.responseTime = -1;
        return p;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getInitialPriority() {
        return initialPriority;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }

    public void decrementRemainingTime() {
        if (this.remainingTime > 0) {
            this.remainingTime--;
        }
    }

    public int getEffectivePriority() {
        return effectivePriority;
    }

    public void setEffectivePriority(int effectivePriority) {
        this.effectivePriority = effectivePriority;
    }

    public int getCurrentTier() {
        return currentTier;
    }

    public void setCurrentTier(int currentTier) {
        this.currentTier = currentTier;
    }

    public int getTier2EntryTime() {
        return tier2EntryTime;
    }

    public void setTier2EntryTime(int tier2EntryTime) {
        this.tier2EntryTime = tier2EntryTime;
    }

    public int getStartTime() {
        return startTime;
    }

    public void setStartTime(int startTime) {
        this.startTime = startTime;
        if (this.responseTime == -1) {
            this.responseTime = startTime - this.arrivalTime;
        }
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
        this.turnaroundTime = finishTime - this.arrivalTime;
        this.waitingTime = this.turnaroundTime - this.burstTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public int getResponseTime() {
        return responseTime;
    }

    /**
     * Updates aging for a process waiting in Tier 2.
     * Formula: Effective Priority = Initial Priority - floor(WaitTime / agingInterval)
     */
    public void updateAging(int currentTime, int agingInterval) {
        if (currentTier == 2 && tier2EntryTime >= 0 && agingInterval > 0) {
            int waitTime = currentTime - tier2EntryTime;
            int aging = waitTime / agingInterval;
            this.effectivePriority = this.initialPriority - aging;
        }
    }

    @Override
    public String toString() {
        return name + " (remaining: " + remainingTime + ", Priority: " + effectivePriority + ")";
    }
}
