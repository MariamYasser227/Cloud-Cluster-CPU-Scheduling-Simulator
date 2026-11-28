# Cloud-Cluster CPU Scheduling Simulator

A Java-based simulator for CPU scheduling in a cloud-cluster style environment.  
The project compares two scheduling approaches:

- **Preemptive SJF (Shortest Job First)**
- **ACS (Adaptive Container Scheduler)**

It includes:

- Console-based input and simulation
- Swing GUI for interactive testing
- Gantt chart timeline visualization
- Process metrics:
  - Finish Time
  - Turnaround Time
  - Waiting Time
  - Response Time
- Context switch handling
- Idle CPU handling
- Step-by-step ACS tier logs

---

## Project Files

- `Main.java`  
  Console runner for entering processes and running both schedulers.

- `Process.java`  
  Represents a process and stores all scheduling metrics.

- `PreemptiveSRJ.java`  
  Implements **Preemptive SJF** scheduling.

- `ACS.java`  
  Implements **Adaptive Container Scheduler** with:
  - Tier 1 scheduling
  - Tier 2 scheduling
  - Quantum handling
  - Aging-based priority selection
  - Timeline and step logs

- `SchedulerGUI.java`  
  Graphical user interface for:
  - Adding/removing processes
  - Setting quantum and context switch
  - Running the simulation
  - Viewing results and Gantt chart

- `CS241_Assignment2_Report.pdf`  
  Project report and experiment results.

---

## How It Works

### 1) Input
Each process has:

- **Name**
- **Arrival Time**
- **Burst Time**
- **Priority**

The user also enters:

- **Quantum**
- **Context Switch**

### 2) Scheduling Algorithms

#### Preemptive SJF
At every time unit, the scheduler chooses the ready process with the **shortest remaining time**.  
If a shorter process arrives, the current one is preempted.

#### ACS
ACS works in two tiers:

- **Tier 1**: processes start here and get a **Round Robin** quantum
- **Tier 2**: processes that exceed their quantum move here
- Tier 2 selection is based on **priority with aging**

### 3) Output
The simulator prints:

- Timeline / Gantt chart
- Process completion times
- Waiting, turnaround, and response times
- Average waiting time
- Average turnaround time

---

## Requirements

- Java JDK 8 or later
- Swing support (included with standard Java)

---

## How to Run

### Console Version
Compile and run:

```bash
javac *.java
java Main
```

### GUI Version
Compile and run:

```bash
javac *.java
java SchedulerGUI
```

---

## Example Input

```text
Enter number of processes: 3
Enter Quantum: 3
Enter Context Switch: 1

Enter process name, arrival time, burst time, priority:
P1 0 4 2

Enter process name, arrival time, burst time, priority:
P2 1 7 3

Enter process name, arrival time, burst time, priority:
P3 3 2 1
```

---

## Notes

- The simulator uses fresh process copies for each scheduling algorithm.
- Context switch time is included in the timeline.
- The GUI includes sample test cases for quick checking.

---
