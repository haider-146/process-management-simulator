import java.util.Scanner;

public class Main {

    private static Scanner scanner = new Scanner(System.in);

    private static ProcessManager manager = new ProcessManager();

    public static void main(String[] args) {

        int choice;

        System.out.println("========================================");
        System.out.println("     PROCESS MANAGEMENT SIMULATOR");
        System.out.println("          Operating Systems Lab");
        System.out.println("========================================");

        do {

            System.out.println("\n============== MAIN MENU ==============");
            System.out.println("1. Create New Process");
            System.out.println("2. Display All Processes");
            System.out.println("3. Terminate a Process");
            System.out.println("4. Run CPU Scheduling");
            System.out.println("5. Reset All Processes");
            System.out.println("0. Exit");
            System.out.println("=======================================");

            choice = readInteger("Enter your choice: ");

            switch (choice) {

                case 1:
                    createNewProcess();
                    break;

                case 2:
                    manager.displayProcesses();
                    break;

                case 3:
                    int id = readInteger("Enter Process ID to terminate: ");
                    manager.terminateProcess(id);
                    break;

                case 4:
                    runScheduling();
                    break;

                case 5:
                    manager.resetAllProcesses();
                    break;

                case 0:
                    System.out.println("\nExiting Simulator...");
                    System.out.println("Thank you for using our simulator!");
                    break;

                default:
                    System.out.println("\nInvalid choice. Try again.");
            }

        } while (choice != 0);

        scanner.close();
    }

    private static void createNewProcess() {

        System.out.println("\n========== CREATE NEW PROCESS ==========");

        System.out.print("Enter Process Name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Process name cannot be empty.");
            return;
        }

        int arrival = readInteger("Enter Arrival Time: ");
        int burst = readInteger("Enter Burst Time: ");
        int priority = readInteger("Enter Priority: ");

        if (arrival < 0 || burst <= 0 || priority <= 0) {
            System.out.println("Invalid values. Arrival must be >= 0, " +
                    "burst and priority must be > 0.");
            return;
        }

        manager.createProcess(name, arrival, burst, priority);
    }

    private static void runScheduling() {

        if (manager.getProcesses().isEmpty()) {
            System.out.println("\nCreate processes before scheduling.");
            return;
        }

        System.out.println("\n========== SCHEDULING ALGORITHMS ==========");
        System.out.println("1. First Come First Serve (FCFS)");
        System.out.println("2. Shortest Job First (SJF)");
        System.out.println("3. Shortest Remaining Time First (SRTF)");
        System.out.println("4. Priority Scheduling");
        System.out.println("5. Round Robin (RR)");

        int choice = readInteger("Select an algorithm: ");

        String algorithm;
        int quantum = 0;

        switch (choice) {

            case 1:
                algorithm = "FCFS";
                break;

            case 2:
                algorithm = "SJF";
                break;

            case 3:
                algorithm = "SRTF";
                break;

            case 4:
                algorithm = "Priority";
                break;

            case 5:
                algorithm = "RR";

                quantum = readInteger("Enter Time Quantum: ");

                if (quantum <= 0) {
                    System.out.println("Time quantum must be positive.");
                    return;
                }

                break;

            default:
                System.out.println("Invalid scheduling choice.");
                return;
        }

        Scheduler.run(
            manager.getProcesses(),
            algorithm,
            quantum
        );
    }

    private static int readInteger(String message) {

        while (true) {

            System.out.print(message);

            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            }

            catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }
}