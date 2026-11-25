public class Process {
    String process;
    int arrivalTime;
    int burstTime;
    int priority;

    int remainingTime;
    int firstStartTime;
    int finishTime;
    int tier2EnterTime;

    int turnaroundTime;
    int waitingTime;
    int responseTime;

    public Process(String process, int arrivalTime, int burstTime, int priority) {
        this.process = process;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
        this.remainingTime = burstTime;
        this.firstStartTime = -1;
        this.finishTime = 0;
        this.tier2EnterTime = -1;
    }

    public Process(Process other) {
        this.process = other.process;
        this.arrivalTime = other.arrivalTime;
        this.burstTime = other.burstTime;
        this.priority = other.priority;
        this.remainingTime = other.burstTime;
        this.firstStartTime = -1;
        this.finishTime = 0;
        this.tier2EnterTime = -1;
    }

    public void calculateMetrics() {
        this.turnaroundTime = this.finishTime - this.arrivalTime;
        this.waitingTime = this.turnaroundTime - this.burstTime;
        this.responseTime = this.firstStartTime - this.arrivalTime;
    }
}