
public class Process {

    private int processId;
    private String name;

    private int arrivalTime;
    private int burstTime;
    private int priority;

    private int remainingTime;
    private int completionTime;
    private int waitingTime;
    private int turnaroundTime;

    private ProcessState state;

    public Process(int processId, String name,
                   int arrivalTime, int burstTime, int priority) {

        this.processId = processId;
        this.name = name;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;

        this.remainingTime = burstTime;
        this.state = ProcessState.NEW;
    }

    public void reset() {
        remainingTime = burstTime;
        completionTime = 0;
        waitingTime = 0;
        turnaroundTime = 0;
        state = ProcessState.NEW;
    }

    public int getProcessId() {
        return processId;
    }

    public String getName() {
        return name;
    }

    public int getArrivalTime() {
        return arrivalTime;
    }

    public int getBurstTime() {
        return burstTime;
    }

    public int getPriority() {
        return priority;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    public void setRemainingTime(int remainingTime) {
        this.remainingTime = remainingTime;
    }

    public int getCompletionTime() {
        return completionTime;
    }

    public void setCompletionTime(int completionTime) {
        this.completionTime = completionTime;
    }

    public int getWaitingTime() {
        return waitingTime;
    }

    public void setWaitingTime(int waitingTime) {
        this.waitingTime = waitingTime;
    }

    public int getTurnaroundTime() {
        return turnaroundTime;
    }

    public void setTurnaroundTime(int turnaroundTime) {
        this.turnaroundTime = turnaroundTime;
    }

    public ProcessState getState() {
        return state;
    }

    public void setState(ProcessState state) {
        this.state = state;
    }
}
