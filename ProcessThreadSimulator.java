import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

/* Reads process data from processes.txt and simulates each process as a thread.
 * Arrival time controls when each thread begins execution, and burst time controls
 * how long the thread sleeps to represent CPU execution. */
public class ProcessThreadSimulator {

    public static void main(String[] args) {
        ArrayList<Process> processes = new ArrayList<>();
        String filename = "processes.txt";

        /* File I/O: read all process rows from processes.txt.
         * The first line is treated as a header and skipped. */
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line = br.readLine(); // Skip header line

            while ((line = br.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");

                int pid = Integer.parseInt(parts[0]);
                int arrivalTime = Integer.parseInt(parts[1]);
                int burstTime = Integer.parseInt(parts[2]);
                int priority = Integer.parseInt(parts[3]);

                processes.add(new Process(pid, arrivalTime, burstTime, priority));
            }
        } catch (IOException e) {
            System.out.println("Error reading processes.txt: " + e.getMessage());
            return;
        }

        System.out.println("=== Thread-Based Process Simulation ===\n");

        /* Print all processes loaded from the input file before simulation begins. */
        System.out.println("Loaded Processes:");
        for (Process process : processes) {
            System.out.println(process);
        }

        System.out.println();

        long globalStartTime = System.currentTimeMillis();
        ArrayList<Thread> threads = new ArrayList<>();

        /* Create and start one Java thread for each process in the input file. */
        for (Process process : processes) {
            Thread thread = new Thread(new ProcessTask(process, globalStartTime));
            thread.setName("Process-" + process.getPid());
            threads.add(thread);
            thread.start();
        }

        /* Wait for every process thread to finish before ending the program. */
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Main thread was interrupted.");
            }
        }

        System.out.println("\nAll processes have finished executing.");
    }
}

/* Holds all input data for one process from processes.txt. */
class Process {
    private final int pid;
    private final int arrivalTime;
    private final int burstTime;
    private final int priority;

    public Process(int pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.priority = priority;
    }

    public int getPid() {
        return pid;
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

    /* Returns a readable version of the process data for terminal output. */
    @Override
    public String toString() {
        return "PID=" + pid
                + ", ArrivalTime=" + arrivalTime
                + ", BurstTime=" + burstTime
                + ", Priority=" + priority;
    }
}

/* Runnable task for one process.
 * Each ProcessTask waits until its arrival time, then sleeps for its burst time
 * to simulate CPU execution. */
class ProcessTask implements Runnable {
    private final Process process;
    private final long globalStartTime;

    public ProcessTask(Process process, long globalStartTime) {
        this.process = process;
        this.globalStartTime = globalStartTime;
    }

    /* Returns elapsed simulation time in seconds since the program started. */
    private double getCurrentTime() {
        return (System.currentTimeMillis() - globalStartTime) / 1000.0;
    }

    @Override
    public void run() {
        try {
            System.out.printf(
                    "[Process %d] Thread created at t=%.2fs "
                            + "(arrival=%d, burst=%d, priority=%d)%n",
                    process.getPid(),
                    getCurrentTime(),
                    process.getArrivalTime(),
                    process.getBurstTime(),
                    process.getPriority()
            );

            /* Wait until the process reaches its arrival time. */
            Thread.sleep(process.getArrivalTime() * 1000L);

            System.out.printf(
                    "[Process %d] Starting execution at t=%.2fs%n",
                    process.getPid(),
                    getCurrentTime()
            );

            /* Simulate the CPU burst by sleeping for burstTime seconds. */
            Thread.sleep(process.getBurstTime() * 1000L);

            System.out.printf(
                    "[Process %d] Finished execution at t=%.2fs%n",
                    process.getPid(),
                    getCurrentTime()
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.printf(
                    "[Process %d] Interrupted at t=%.2fs%n",
                    process.getPid(),
                    getCurrentTime()
            );
        }
    }
}