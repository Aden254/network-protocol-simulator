// AUTHOR: ADEN

// Network Protocol Simulator - Statistics Tracking

package networking;

/**
 * Tracks and reports statistics for network protocol simulations.
 * Measures throughput, collision rate, and efficiency.
 */
public class NetworkStatistics {
    private int totalTimeSlots;
    private int successfulTransmissions;
    private int collisions;
    private int idleSlots;

    public NetworkStatistics() {
        this.totalTimeSlots = 0;
        this.successfulTransmissions = 0;
        this.collisions = 0;
        this.idleSlots = 0;
    }

    /**
     * Increments the total time slot counter.
     */
    public void incrementTimeSlots() {
        totalTimeSlots++;
    }

    /**
     * Records a successful frame transmission.
     */
    public void recordSuccessfulTransmission() {
        successfulTransmissions++;
    }

    /**
     * Records a collision event.
     */
    public void recordCollision() {
        collisions++;
    }

    /**
     * Records an idle time slot (no transmission attempts).
     */
    public void recordIdleSlot() {
        idleSlots++;
    }

    /**
     * Calculates throughput as successful transmissions per time slot.
     * 
     * @return Throughput percentage (0-100)
     */
    public double getThroughput() {
        if (totalTimeSlots == 0) return 0;
        return (successfulTransmissions * 100.0) / totalTimeSlots;
    }

    /**
     * Calculates collision rate as collisions per time slot.
     * 
     * @return Collision rate percentage (0-100)
     */
    public double getCollisionRate() {
        if (totalTimeSlots == 0) return 0;
        return (collisions * 100.0) / totalTimeSlots;
    }

    /**
     * Calculates channel utilization efficiency.
     * 
     * @return Efficiency percentage (0-100)
     */
    public double getEfficiency() {
        if (totalTimeSlots == 0) return 0;
        int usedSlots = successfulTransmissions + collisions;
        return (usedSlots * 100.0) / totalTimeSlots;
    }

    /**
     * Prints a comprehensive summary of simulation statistics.
     * 
     * @param initialHosts Number of hosts at start
     * @param totalFrames Total frames to transmit
     */
    public void printSummary(int initialHosts, int totalFrames) {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║       SIMULATION STATISTICS          ║");
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║ Total Time Slots:      %,12d ║%n", totalTimeSlots);
        System.out.printf("║ Successful Transmissions: %,9d ║%n", successfulTransmissions);
        System.out.printf("║ Collisions:            %,12d ║%n", collisions);
        System.out.printf("║ Idle Slots:            %,12d ║%n", idleSlots);
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║ Throughput:               %6.2f%% ║%n", getThroughput());
        System.out.printf("║ Collision Rate:           %6.2f%% ║%n", getCollisionRate());
        System.out.printf("║ Channel Utilization:      %6.2f%% ║%n", getEfficiency());
        System.out.println("╠══════════════════════════════════════╣");
        System.out.printf("║ Hosts:                 %,12d ║%n", initialHosts);
        System.out.printf("║ Total Frames:          %,12d ║%n", totalFrames);
        System.out.printf("║ Avg Time/Frame:        %,12.2f ║%n", 
                        totalFrames > 0 ? (double) totalTimeSlots / totalFrames : 0);
        System.out.println("╚══════════════════════════════════════╝\n");
    }

    // Getters
    public int getTotalTimeSlots() {
        return totalTimeSlots;
    }

    public int getSuccessfulTransmissions() {
        return successfulTransmissions;
    }

    public int getCollisions() {
        return collisions;
    }

    public int getIdleSlots() {
        return idleSlots;
    }
}
