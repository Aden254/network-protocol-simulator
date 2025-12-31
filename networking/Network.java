// AUTHOR: ADEN
// Network Protocol Simulator - Main Network Class

package networking;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Main network simulation class.
 * Manages hosts and executes protocol simulations.
 */
public class Network {
    private List<Host> hosts;
    private Protocol protocol;

    /**
     * Creates a network with specified number of hosts and protocol.
     * 
     * @param numHosts Number of hosts in the network
     * @param protocol Protocol to simulate
     */
    public Network(int numHosts, Protocol protocol) {
        this.hosts = new ArrayList<>();
        for (int i = 1; i <= numHosts; i++) {
            hosts.add(new Host(i));
        }
        this.protocol = protocol;
    }

    /**
     * Runs the protocol simulation.
     */
    public void simulate() {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║   NETWORK PROTOCOL SIMULATOR               ║");
        System.out.println("║   Author: Aden                             ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.printf("%nSimulating with %d hosts...%n", hosts.size());
        
        long startTime = System.currentTimeMillis();
        protocol.simulateProtocol(hosts);
        long endTime = System.currentTimeMillis();
        
        System.out.printf("Simulation completed in %.2f seconds%n", 
                        (endTime - startTime) / 1000.0);
    }

    /**
     * Gets the statistics from the last simulation.
     * 
     * @return NetworkStatistics object
     */
    public NetworkStatistics getStatistics() {
        return protocol.getStatistics();
    }

    /**
     * Interactive menu for protocol selection.
     * 
     * @param scanner Scanner for user input
     * @return Selected protocol
     */
    private static Protocol selectProtocol(Scanner scanner) {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║        SELECT PROTOCOL                     ║");
        System.out.println("╠════════════════════════════════════════════╣");
        System.out.println("║ 1. Slotted ALOHA                           ║");
        System.out.println("║ 2. CSMA/CD                                 ║");
        System.out.println("║ 3. CSMA/CA                                 ║");
        System.out.println("╚════════════════════════════════════════════╝");
        System.out.print("\nEnter your choice (1-3): ");
        
        int choice = scanner.nextInt();
        
        switch (choice) {
            case 1:
                return new SlottedALOHA();
            case 2:
                return new CSMA_CD();
            case 3:
                return new CSMA_CA();
            default:
                System.out.println("Invalid choice. Defaulting to Slotted ALOHA.");
                return new SlottedALOHA();
        }
    }

    /**
     * Main method - Entry point for the simulation.
     * Supports both interactive and command-line modes.
     * 
     * Usage:
     *   Interactive: java Network
     *   CLI: java Network <protocol> <numHosts>
     *   
     *   Protocols: aloha, csmacd, csmaca
     *   
     * Examples:
     *   java Network aloha 10
     *   java Network csmacd 20
     * 
     * @param args Command line arguments [protocol, numHosts]
     */
    public static void main(String[] args) {
        Protocol protocol;
        int numHosts;

        if (args.length >= 2) {
            // Command-line mode
            String protocolName = args[0].toLowerCase();
            numHosts = Integer.parseInt(args[1]);

            switch (protocolName) {
                case "aloha":
                case "slottedaloha":
                    protocol = new SlottedALOHA();
                    break;
                case "csmacd":
                case "csma-cd":
                    protocol = new CSMA_CD();
                    break;
                case "csmaca":
                case "csma-ca":
                    protocol = new CSMA_CA();
                    break;
                default:
                    System.err.println("Unknown protocol: " + protocolName);
                    System.err.println("Valid options: aloha, csmacd, csmaca");
                    return;
            }
        } else {
            // Interactive mode
            Scanner scanner = new Scanner(System.in);
            protocol = selectProtocol(scanner);
            
            System.out.print("\nEnter number of hosts (1-100): ");
            numHosts = scanner.nextInt();
            
            if (numHosts < 1 || numHosts > 100) {
                System.out.println("Invalid number. Using default: 10");
                numHosts = 10;
            }
            
            scanner.close();
        }

        // Run simulation
        Network network = new Network(numHosts, protocol);
        network.simulate();
    }

    /**
     * Runs comparison of all three protocols with the same number of hosts.
     * 
     * @param numHosts Number of hosts to test
     */
    public static void compareProtocols(int numHosts) {
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║   PROTOCOL COMPARISON                      ║");
        System.out.printf("║   Testing with %d hosts                     ║%n", numHosts);
        System.out.println("╚════════════════════════════════════════════╝\n");

        Protocol[] protocols = {
            new SlottedALOHA(),
            new CSMA_CD(),
            new CSMA_CA()
        };

        String[] names = {"Slotted ALOHA", "CSMA/CD", "CSMA/CA"};

        for (int i = 0; i < protocols.length; i++) {
            System.out.printf("\n=== Testing %s ===%n", names[i]);
            Network network = new Network(numHosts, protocols[i]);
            network.simulate();
            
            // Small delay between simulations
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.println("║   COMPARISON COMPLETE                      ║");
        System.out.println("╚════════════════════════════════════════════╝");
    }
}
