import java.util.ArrayList;

public class PreemptiveSRJ {
    ArrayList<Process> processes;
    int contextSwitch;
    public ArrayList<String> timeline = new ArrayList<>();

    public PreemptiveSRJ(ArrayList<Process> processes, int contextSwitch) {
        this.processes = processes;
        this.contextSwitch = contextSwitch;
    }

    private Process shortestProcess(ArrayList<Process> readyList) {
        Process shortest = null;

        for (Process p : readyList) {
            if (shortest == null) {
                shortest = p;
            } else if (p.remainingTime < shortest.remainingTime) {
                shortest = p;
            } else if (p.remainingTime == shortest.remainingTime && p.arrivalTime < shortest.arrivalTime) {
                shortest = p;
            }
        }
        return shortest;
    }

    public void run() {
        ArrayList<Process> readyList = new ArrayList<>();
        int time = 0;
        int completed = 0;
        int n = processes.size();

        Process current = null;
        Process lastProcess = null;
        int csRemaining = 0;

        while (completed < n) {
            for (Process p : processes) {
                if (p.arrivalTime == time) {
                    readyList.add(p);
                }
            }

            if (csRemaining > 0) {
                System.out.println("Time " + time + ": Context Switch");
                timeline.add("CS");
                csRemaining--;
                time++;
                continue;
            }

            if (current != null) {
                Process shortest = shortestProcess(readyList);
                if (shortest != null && shortest.remainingTime < current.remainingTime) {
                    readyList.add(current);
                    current = null;
                    if (contextSwitch > 0) {
                        System.out.println("Time " + time + ": Context Switch");
                        timeline.add("CS");
                        csRemaining = contextSwitch - 1;
                        lastProcess = null;
                        time++;
                        continue;
                    }
                }
            }

            if (current == null) {
                Process shortest = shortestProcess(readyList);
                if (shortest == null) {
                    System.out.println("Time " + time + ": Idle CPU");
                    timeline.add("IDLE");
                    lastProcess = null;
                    time++;
                    continue;
                }

                if (lastProcess != null && shortest != lastProcess && contextSwitch > 0) {
                    System.out.println("Time " + time + ": Context Switch");
                    timeline.add("CS");
                    csRemaining = contextSwitch - 1;
                    lastProcess = null;
                    time++;
                    continue;
                }

                current = shortest;
                readyList.remove(shortest);
            }

            System.out.println("Time " + time + ": " + current.process);
            timeline.add(current.process);

            if (current.firstStartTime == -1) {
                current.firstStartTime = time;
            }

            current.remainingTime--;

            if (current.remainingTime == 0) {
                current.finishTime = time + 1;
                current.calculateMetrics();
                completed++;
                lastProcess = current;
                current = null;
            }

            time++;
        }

        printResults();
    }

    private void printResults() {
        double totalWaiting = 0;
        double totalTurnaround = 0;

        System.out.println();
        System.out.println("Preemptive SJF Results ");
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