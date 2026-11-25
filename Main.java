import java.util.ArrayList;
import java.util.Scanner;

public class Main {

    public static int readValidInt(Scanner scanner, int min) {
        while (true) {
            if (scanner.hasNextInt()) {
                int value = scanner.nextInt();

                if (value >= min) {
                    return value;
                }
            } else {
                scanner.next();
            }

            System.out.print(
                "Invalid input. Enter an integer >= " + min + ": "
            );
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter number of processes: ");
        int n = readValidInt(scanner, 1);

        System.out.print("Enter Quantum : ");
        int quantum = readValidInt(scanner, 1);

        System.out.print("Enter Context Switch : ");
        int contextSwitch = readValidInt(scanner, 0);

        ArrayList<Process> processes = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            System.out.println("Enter process name, arrival time, burst time, priority:");

            String name = scanner.next();
            int arrivalTime = readValidInt(scanner, 0);
            int burstTime = readValidInt(scanner, 1);
            int priority = readValidInt(scanner, 1);

            processes.add(new Process(name, arrivalTime, burstTime, priority));
        }

        ArrayList<Process> srjList = new ArrayList<>();
        ArrayList<Process> acsList = new ArrayList<>();

        for (Process p : processes) {
            srjList.add(new Process(p));
            acsList.add(new Process(p));
        }

        PreemptiveSRJ srj = new PreemptiveSRJ(srjList, contextSwitch);
        srj.run();

        ACS acs = new ACS(acsList, quantum, contextSwitch);
        acs.run();
    }
}