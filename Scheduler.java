import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Scheduler {

    // Public timeline segment so the GUI can draw it
    public static class ScheduleSegment {
        private final String processName;
        private final int startTime;
        private final int endTime;

        public ScheduleSegment(String processName, int startTime, int endTime) {
            this.processName = processName;
            this.startTime = startTime;
            this.endTime = endTime;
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
    }

    public static List<ScheduleSegment> run(
            List<Process> processes, String algorithm, int quantum) {

        ArrayList<Process> active = new ArrayList<>();

        for (Process p : processes) {
            if (p.getState() != ProcessState.TERMINATED) {
                p.reset();
                active.add(p);
            }
        }

        if (active.isEmpty()) {
            System.out.println("\nNo processes available for scheduling.");
            return new ArrayList<>();
        }

        active.sort(Comparator.comparingInt(Process::getArrivalTime)
                .thenComparingInt(Process::getProcessId));

        ArrayList<Process> readyQueue = new ArrayList<>();
        ArrayList<ScheduleSegment> timeline = new ArrayList<>();

        int currentTime = 0;
        int completed = 0;

        System.out.println("\nStarting " + algorithm + " Scheduling...");

        while (completed < active.size()) {

            for (Process p : active) {
                if (p.getState() == ProcessState.NEW &&
                        p.getArrivalTime() <= currentTime) {
                    p.setState(ProcessState.READY);
                    readyQueue.add(p);
                }
            }

            if (readyQueue.isEmpty()) {
                timeline.add(new ScheduleSegment(
                        "IDLE", currentTime, currentTime + 1));
                currentTime++;
                continue;
            }

            int selectedIndex = 0;

            if (algorithm.equals("SJF")) {
                for (int i = 1; i < readyQueue.size(); i++) {
                    if (readyQueue.get(i).getBurstTime() <
                            readyQueue.get(selectedIndex).getBurstTime()) {
                        selectedIndex = i;
                    }
                }
            } else if (algorithm.equals("SRTF")) {
                // Shortest REMAINING time first; ties go to the earlier
                // arrival, then the lower process ID
                for (int i = 1; i < readyQueue.size(); i++) {

                    Process candidate = readyQueue.get(i);
                    Process best = readyQueue.get(selectedIndex);

                    if (candidate.getRemainingTime() < best.getRemainingTime()
                            || (candidate.getRemainingTime() == best.getRemainingTime()
                            && (candidate.getArrivalTime() < best.getArrivalTime()
                            || (candidate.getArrivalTime() == best.getArrivalTime()
                            && candidate.getProcessId() < best.getProcessId())))) {
                        selectedIndex = i;
                    }
                }
            } else if (algorithm.equals("Priority")) {
                for (int i = 1; i < readyQueue.size(); i++) {
                    if (readyQueue.get(i).getPriority() <
                            readyQueue.get(selectedIndex).getPriority()) {
                        selectedIndex = i;
                    }
                }
            }

            Process current = readyQueue.remove(selectedIndex);
            current.setState(ProcessState.RUNNING);

            int startTime = currentTime;
            int executionTime;

            if (algorithm.equals("RR")) {
                executionTime = Math.min(
                        quantum, current.getRemainingTime());
            } else if (algorithm.equals("SRTF")) {
                // Preemptive: run only 1 time unit, then decide again
                executionTime = 1;
            } else {
                executionTime = current.getRemainingTime();
            }

            currentTime += executionTime;

            current.setRemainingTime(
                    current.getRemainingTime() - executionTime);

            // SRTF runs one unit at a time, so join consecutive units of the
            // same process into a single Gantt block
            ScheduleSegment last = timeline.isEmpty()
                    ? null : timeline.get(timeline.size() - 1);

            if (algorithm.equals("SRTF") && last != null
                    && last.getProcessName().equals(current.getName())
                    && last.getEndTime() == startTime) {

                timeline.remove(timeline.size() - 1);
                timeline.add(new ScheduleSegment(
                        current.getName(), last.getStartTime(), currentTime));

            } else {
                timeline.add(new ScheduleSegment(
                        current.getName(), startTime, currentTime));
            }

            if (current.getRemainingTime() == 0) {

                current.setState(ProcessState.TERMINATED);
                current.setCompletionTime(currentTime);

                int turnaround = currentTime - current.getArrivalTime();
                int waiting = turnaround - current.getBurstTime();

                current.setTurnaroundTime(turnaround);
                current.setWaitingTime(waiting);

                completed++;

            } else {

                for (Process p : active) {
                    if (p.getState() == ProcessState.NEW &&
                            p.getArrivalTime() <= currentTime) {
                        p.setState(ProcessState.READY);
                        readyQueue.add(p);
                    }
                }

                current.setState(ProcessState.READY);
                readyQueue.add(current);
            }
        }

        displayResults(active, timeline);

        return new ArrayList<>(timeline);
    }

    private static void displayResults(
            List<Process> processes,
            List<ScheduleSegment> timeline) {

        System.out.println("\n========== GANTT CHART ==========");

        for (ScheduleSegment s : timeline) {
            System.out.print("| " + s.getProcessName() + " ");
        }

        System.out.println("|");

        for (ScheduleSegment s : timeline) {
            System.out.printf("%-8d", s.getStartTime());
        }

        if (!timeline.isEmpty()) {
            System.out.println(
                    timeline.get(timeline.size() - 1).getEndTime());
        }

        System.out.println("\n========== SCHEDULING RESULTS ==========");

        System.out.printf("%-8s %-12s %-12s %-12s %-12s%n",
                "ID", "Name", "Completion", "Waiting", "Turnaround");

        double totalWaiting = 0;
        double totalTurnaround = 0;

        for (Process p : processes) {

            System.out.printf("%-8d %-12s %-12d %-12d %-12d%n",
                    p.getProcessId(),
                    p.getName(),
                    p.getCompletionTime(),
                    p.getWaitingTime(),
                    p.getTurnaroundTime());

            totalWaiting += p.getWaitingTime();
            totalTurnaround += p.getTurnaroundTime();
        }

        System.out.printf("%nAverage Waiting Time: %.2f%n",
                totalWaiting / processes.size());

        System.out.printf("Average Turnaround Time: %.2f%n",
                totalTurnaround / processes.size());

        System.out.println("\nScheduling completed successfully!");
    }
}