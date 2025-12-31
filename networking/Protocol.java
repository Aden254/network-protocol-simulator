// AUTHOR: ADEN

// Network Protocol Simulator - Protocol Implementations

package networking;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Abstract base class for network protocols.
 * Each protocol must implement the simulation logic.
 */
abstract class Protocol {
    protected NetworkStatistics stats;
    
    public Protocol() {
        this.stats = new NetworkStatistics();
    }
    
    /**
     * Simulates the protocol behavior with given hosts.
     * 
     * @param hosts List of hosts participating in the network
     */
    public abstract void simulateProtocol(List<Host> hosts);
    
    /**
     * Gets the statistics collected during simulation.
     * 
     * @return NetworkStatistics object
     */
    public NetworkStatistics getStatistics() {
        return stats;
    }
}

/**
 * Slotted ALOHA Protocol Implementation
 * 
 * In Slotted ALOHA:
 * - Time is divided into discrete slots
 * - Hosts can only transmit at the beginning of a slot
 * - If multiple hosts transmit simultaneously, collision occurs
 * - Colliding hosts use exponential backoff
 */
class SlottedALOHA extends Protocol {
    private int timeSlot;

    public SlottedALOHA() {
        super();
        this.timeSlot = 0;
    }

    @Override
    public void simulateProtocol(List<Host> hosts) {
        System.out.println("\n=== SIMULATING SLOTTED ALOHA ===\n");
        
        int initialHosts = hosts.size();
        int totalFrames = hosts.stream().mapToInt(Host::getRemainingFrames).sum();
        
        while (!hosts.isEmpty()) {
            int readyCount = 0;
            Host transmittingHost = null;

            // Remove hosts that are done
            hosts.removeIf(Host::isDone);

            if (hosts.isEmpty()) {
                break;
            }

            // Count hosts ready to send in this slot
            for (Host host : hosts) {
                if (host.isReadyToSend()) {
                    readyCount++;
                    transmittingHost = host;
                }
            }

            // Handle transmission or collision
            if (readyCount == 1) {
                // Successful transmission
                transmittingHost.finishTransmission();
                stats.recordSuccessfulTransmission();
                System.out.printf("Slot %d: Host %d transmitted successfully%n", 
                                timeSlot, transmittingHost.getId());
            } else if (readyCount > 1) {
                // Collision occurred
                stats.recordCollision();
                System.out.printf("Slot %d: COLLISION (%d hosts attempted)%n", 
                                timeSlot, readyCount);
                
                // Apply backoff to colliding hosts
                for (Host host : hosts) {
                    if (host.isReadyToSend()) {
                        host.applyBackoff();
                    }
                }
            } else {
                // Idle slot
                stats.recordIdleSlot();
            }
            
            stats.incrementTimeSlots();
            timeSlot++;
            
            // Progress update every 1000 slots
            if (timeSlot % 1000 == 0) {
                System.out.printf("Progress: Slot %d, Hosts remaining: %d%n", 
                                timeSlot, hosts.size());
            }
        }

        System.out.printf("%n=== SLOTTED ALOHA COMPLETED ===%n");
        System.out.printf("Total time slots: %d%n", timeSlot);
        stats.printSummary(initialHosts, totalFrames);
    }
}

/**
 * CSMA/CD (Carrier Sense Multiple Access with Collision Detection)
 * 
 * In CSMA/CD:
 * - Hosts sense the channel before transmitting
 * - If channel is busy, hosts wait
 * - Collisions are detected during transmission
 * - Colliding hosts abort and use exponential backoff
 */
class CSMA_CD extends Protocol {
    private int timeSlot;
    private final List<Host> currentlySending;

    public CSMA_CD() {
        super();
        this.timeSlot = 0;
        this.currentlySending = new ArrayList<>();
    }

    @Override
    public void simulateProtocol(List<Host> hosts) {
        System.out.println("\n=== SIMULATING CSMA/CD ===\n");
        
        int initialHosts = hosts.size();
        int totalFrames = hosts.stream().mapToInt(Host::getRemainingFrames).sum();

        while (!hosts.isEmpty()) {
            currentlySending.clear();

            // Remove completed hosts
            hosts.removeIf(Host::isDone);

            if (hosts.isEmpty()) {
                break;
            }

            // Hosts sense channel and attempt transmission
            for (Host host : hosts) {
                if (!host.hasCollision() && host.isReadyToSend()) {
                    currentlySending.add(host);
                }
            }

            // Process transmissions
            if (currentlySending.size() == 1) {
                // Successful transmission
                Host host = currentlySending.get(0);
                host.finishTransmission();
                stats.recordSuccessfulTransmission();
                System.out.printf("Slot %d: Host %d transmitted successfully%n", 
                                timeSlot, host.getId());
            } else if (currentlySending.size() > 1) {
                // Collision detected
                stats.recordCollision();
                System.out.printf("Slot %d: COLLISION DETECTED (%d hosts)%n", 
                                timeSlot, currentlySending.size());
                
                // Mark colliding hosts and apply backoff
                for (Host host : currentlySending) {
                    host.setCollision(true);
                }
            } else {
                // Channel idle
                stats.recordIdleSlot();
            }

            stats.incrementTimeSlots();
            timeSlot++;
            
            // Progress update
            if (timeSlot % 1000 == 0) {
                System.out.printf("Progress: Slot %d, Hosts remaining: %d%n", 
                                timeSlot, hosts.size());
            }
        }

        System.out.printf("%n=== CSMA/CD COMPLETED ===%n");
        System.out.printf("Total time slots: %d%n", timeSlot);
        stats.printSummary(initialHosts, totalFrames);
    }
}

/**
 * CSMA/CA (Carrier Sense Multiple Access with Collision Avoidance)
 * 
 * In CSMA/CA:
 * - Hosts sense channel and use RTS/CTS mechanism
 * - Attempts to avoid collisions proactively
 * - Uses random backoff even when channel appears clear
 * - More conservative than CSMA/CD
 */
class CSMA_CA extends Protocol {
    private int timeSlot;
    private final Random random;

    public CSMA_CA() {
        super();
        this.timeSlot = 0;
        this.random = new Random();
    }

    @Override
    public void simulateProtocol(List<Host> hosts) {
        System.out.println("\n=== SIMULATING CSMA/CA ===\n");
        
        int initialHosts = hosts.size();
        int totalFrames = hosts.stream().mapToInt(Host::getRemainingFrames).sum();

        // Initial random delay for collision avoidance
        for (Host host : hosts) {
            host.applyBackoff();
        }

        while (!hosts.isEmpty()) {
            int readyCount = 0;
            Host transmittingHost = null;

            // Remove completed hosts
            hosts.removeIf(Host::isDone);

            if (hosts.isEmpty()) {
                break;
            }

            // Check hosts ready to attempt RTS
            for (Host host : hosts) {
                if (!host.hasCollision() && host.isReadyToSend()) {
                    readyCount++;
                    transmittingHost = host;
                }
            }

            if (readyCount == 1) {
                // RTS/CTS handshake
                if (random.nextDouble() < 0.8) { // 80% success rate
                    // Successful RTS/CTS, transmit data
                    transmittingHost.finishTransmission();
                    stats.recordSuccessfulTransmission();
                    System.out.printf("Slot %d: Host %d RTS/CTS successful, data transmitted%n", 
                                    timeSlot, transmittingHost.getId());
                } else {
                    // RTS failed, backoff
                    transmittingHost.applyBackoff();
                    stats.recordIdleSlot();
                    System.out.printf("Slot %d: Host %d RTS failed, backing off%n", 
                                    timeSlot, transmittingHost.getId());
                }
            } else if (readyCount > 1) {
                // Multiple RTS collision
                stats.recordCollision();
                System.out.printf("Slot %d: RTS COLLISION (%d hosts)%n", 
                                timeSlot, readyCount);
                
                for (Host host : hosts) {
                    if (host.isReadyToSend()) {
                        host.applyBackoff();
                    }
                }
            } else {
                stats.recordIdleSlot();
            }

            stats.incrementTimeSlots();
            timeSlot++;
            
            // Progress update
            if (timeSlot % 1000 == 0) {
                System.out.printf("Progress: Slot %d, Hosts remaining: %d%n", 
                                timeSlot, hosts.size());
            }
        }

        System.out.printf("%n=== CSMA/CA COMPLETED ===%n");
        System.out.printf("Total time slots: %d%n", timeSlot);
        stats.printSummary(initialHosts, totalFrames);
    }
}
