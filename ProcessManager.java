
import java.util.ArrayList;
import java.util.List;

public class ProcessManager {

    private ArrayList<Process> processes = new ArrayList<>();

    private int nextProcessId = 1;

    // Create a new process
    public void createProcess(String name, int arrivalTime,
                              int burstTime, int priority) {

        Process process = new Process(
            nextProcessId++,
            name,
            arrivalTime,
            burstTime,
            priority
        );

        processes.add(process);

        System.out.println("\nProcess created successfully!");
        System.out.println("Assigned Process ID: " +
                           process.getProcessId());
    }

    // Display all processes
    public void displayProcesses() {

        if (processes.isEmpty()) {
            System.out.println("\nNo processes available.");
            return;
        }

        System.out.println("\n========== PROCESS TABLE ==========");

        System.out.printf("%-8s %-12s %-10s %-10s %-10s %-15s%n",
                "ID", "Name", "Arrival", "Burst",
                "Priority", "State");

        for (Process p : processes) {

            System.out.printf("%-8d %-12s %-10d %-10d %-10d %-15s%n",
                    p.getProcessId(),
                    p.getName(),
                    p.getArrivalTime(),
                    p.getBurstTime(),
                    p.getPriority(),
                    p.getState());
        }
    }

    // Terminate a process manually
    public void terminateProcess(int id) {

        for (Process p : processes) {

            if (p.getProcessId() == id) {

                if (p.getState() == ProcessState.TERMINATED) {
                    System.out.println("Process is already terminated.");
                    return;
                }

                p.setState(ProcessState.TERMINATED);
                p.setRemainingTime(0);

                System.out.println("Process P" + id +
                                   " terminated successfully.");
                return;
            }
        }

        System.out.println("Process not found.");
    }

    // Return all processes
    public List<Process> getProcesses() {
        return processes;
    }

    // Reset processes to their initial state
    public void resetAllProcesses() {

        for (Process p : processes) {
            p.reset();
        }

        System.out.println("\nAll processes have been reset.");
    }
}
