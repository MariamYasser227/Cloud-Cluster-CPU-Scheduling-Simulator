import java.util.ArrayList;

public class ACS {
    ArrayList<Process> processes;
    int quantum;
    int contextSwitch;

    public ArrayList<String> timeline = new ArrayList<>();
    public StringBuilder stepLogs = new StringBuilder();

    public ACS(ArrayList<Process> processes, int quantum, int contextSwitch) {
        this.processes = processes;
        this.quantum = quantum;
        this.contextSwitch = contextSwitch;
    }

    private Process SelectTier2Process(ArrayList<Process> tier2, int currentTime) {
        Process best = null;
        int bestPriority = 0;

        for (Process p : tier2) {
            int aging = (currentTime - p.tier2EnterTime) / 4;
            int effectivePriority = p.priority - aging;

            if (best == null) {
                best = p;
                bestPriority = effectivePriority;
            } else if (effectivePriority < bestPriority) {
                best = p;
                bestPriority = effectivePriority;
            } else if (effectivePriority == bestPriority && p.tier2EnterTime < best.tier2EnterTime) {
                best = p;
                bestPriority = effectivePriority;
            }
        }
        return best;
    }

    private String formatTiersState(int time, String action, ArrayList<Process> tier1, ArrayList<Process> tier2) {
        StringBuilder sb = new StringBuilder();
        sb.append("Time ").append(time).append(" (").append(action).append("):\n");

        sb.append("  Tier 1: [");
        for (int i = 0; i < tier1.size(); i++) {
            Process p = tier1.get(i);
            sb.append(p.process).append(" (rem: ").append(p.remainingTime)
              .append(", Prio: ").append(p.priority).append(")");
            if (i < tier1.size() - 1) sb.append(", ");
        }
        sb.append("]\n");

        sb.append("  Tier 2: [");
        for (int i = 0; i < tier2.size(); i++) {
            Process p = tier2.get(i);
            int aging = (time - p.tier2EnterTime) / 4;
            int effPrio = p.priority - aging;
            sb.append(p.process).append(" (rem: ").append(p.remainingTime)
              .append(", EffPrio: ").append(effPrio).append(")");
            if (i < tier2.size() - 1) sb.append(", ");
        }
        sb.append("]\n\n");

        return sb.toString();
    }

    public void run() {
        ArrayList<Process> tier1 = new ArrayList<>();
        ArrayList<Process> tier2 = new ArrayList<>();

        int time = 0;
        int completed = 0;
        int n = processes.size();

        Process current = null;
        Process lastProcess = null;
        int csRemaining = 0;
        int quantumUsed = 0;
        boolean isFromTier2 = false;

        while (completed < n) {
            for (Process p : processes) {
                if (p.arrivalTime == time) {
                    tier1.add(p);
                }
            }

            if (csRemaining > 0) {
                String state = formatTiersState(time, "Context Switch", tier1, tier2);
                System.out.print(state);
                stepLogs.append(state);
                timeline.add("CS");
                csRemaining--;
                time++;
                continue;
            }

            if (current == null) {
                Process next = null;
                boolean nextFromTier2 = false;

                if (!tier1.isEmpty()) {
                    next = tier1.get(0);
                    nextFromTier2 = false;
                } else if (!tier2.isEmpty()) {
                    next = SelectTier2Process(tier2, time);
                    nextFromTier2 = true;
                } else {
                    String state = formatTiersState(time, "Idle CPU", tier1, tier2);
                    System.out.print(state);
                    stepLogs.append(state);
                    timeline.add("IDLE");
                    lastProcess = null;
                    time++;
                    continue;
                }

                if (lastProcess != null && next != lastProcess && contextSwitch > 0) {
                    String state = formatTiersState(time, "Context Switch", tier1, tier2);
                    System.out.print(state);
                    stepLogs.append(state);
                    timeline.add("CS");
                    csRemaining = contextSwitch - 1;
                    lastProcess = null;
                    time++;
                    continue;
                }

                current = next;
                isFromTier2 = nextFromTier2;
                quantumUsed = 0;

                if (isFromTier2) {
                    tier2.remove(current);
                } else {
                    tier1.remove(current);
                }
            }

            String state = formatTiersState(time, "Running: " + current.process, tier1, tier2);
            System.out.print(state);
            stepLogs.append(state);
            timeline.add(current.process);

            if (current.firstStartTime == -1) {
                current.firstStartTime = time;
            }

            current.remainingTime--;
            quantumUsed++;

            if (current.remainingTime == 0) {
                current.finishTime = time + 1;
                current.calculateMetrics();
                completed++;
                lastProcess = current;
                current = null;
                quantumUsed = 0;
            } else if (!isFromTier2 && quantumUsed == quantum) {
                current.tier2EnterTime = time + 1;
                tier2.add(current);
                lastProcess = current;
                current = null;
                quantumUsed = 0;
            }

            time++;
        }

        String finalState = formatTiersState(time, "All Processes Completed", tier1, tier2);
        System.out.print(finalState);
        stepLogs.append(finalState);

        printResults();
    }

    private void printResults() {
        double totalWaiting = 0;
        double totalTurnaround = 0;

        System.out.println();
        System.out.println("ACS Results ");
        for (Process p : processes) {
            System.out.println(p.process + " | Finish: " + p.finishTime
                    + " | Turnaround: " + p.turnaroundTime
                    + " | Waiting: " + p.waitingTime
                    + " | Response: " + p.responseTime);
            totalWaiting += p.waitingTime;
            totalTurnaround += p.turnaroundTime;
        }

        int n = processes.size();
        System.out.println("Average Waiting Time: " + (totalWaiting / n));
        System.out.println("Average Turnaround Time: " + (totalTurnaround / n));
    }
}