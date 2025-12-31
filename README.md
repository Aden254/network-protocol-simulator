# Network Protocol Simulator

A Java-based discrete event simulator implementing three MAC (Medium Access Control) layer protocols: **Slotted ALOHA**, **CSMA/CD**, and **CSMA/CA**. This project demonstrates fundamental networking concepts including collision detection, exponential backoff, and protocol performance analysis.

[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

## 🎯 Overview

This simulator models how different network protocols handle multiple hosts attempting to transmit data simultaneously over a shared channel. It provides detailed performance metrics including throughput, collision rates, and channel utilization.

### Implemented Protocols

#### 1. **Slotted ALOHA**
- Time-slotted transmission
- Simple collision detection
- Exponential backoff on collision
- **Best for:** Low to medium traffic loads

#### 2. **CSMA/CD (Carrier Sense Multiple Access with Collision Detection)**
- Carrier sensing before transmission
- Real-time collision detection
- Immediate abort on collision
- **Best for:** Wired networks (e.g., early Ethernet)

#### 3. **CSMA/CA (Carrier Sense Multiple Access with Collision Avoidance)**
- RTS/CTS handshake mechanism
- Proactive collision avoidance
- Random backoff even when channel is clear
- **Best for:** Wireless networks (e.g., Wi-Fi)

## 🚀 Features

- ✅ Three complete MAC protocol implementations
- ✅ Discrete event simulation engine
- ✅ Exponential backoff algorithm (IEEE 802.11 standard)
- ✅ Comprehensive statistics tracking:
  - Throughput (successful transmissions/time)
  - Collision rate
  - Channel utilization
  - Average transmission time per frame
- ✅ Interactive and command-line modes
- ✅ Protocol comparison tool
- ✅ Well-documented, object-oriented design

## 📋 Requirements

- Java 17 or higher
- No external dependencies

## 🔧 Installation

1. **Clone the repository:**
```bash
git clone https://github.com/Aden254/network-protocol-simulator.git
cd network-protocol-simulator
```

2. **Compile the code:**
```bash
javac networking/*.java
```

3. **Run the simulator:**
```bash
# Interactive mode
java networking.Network

# Command-line mode
java networking.Network <protocol> <numHosts>
```

## 💻 Usage

### Interactive Mode

Run without arguments for an interactive menu:

```bash
java networking.Network
```

You'll be prompted to:
1. Select a protocol (1-3)
2. Enter number of hosts (1-100)

### Command-Line Mode

```bash
# Slotted ALOHA with 10 hosts
java networking.Network aloha 10

# CSMA/CD with 20 hosts
java networking.Network csmacd 20

# CSMA/CA with 15 hosts
java networking.Network csmaca 15
```

### Protocol Names

| Protocol | Valid Arguments |
|----------|----------------|
| Slotted ALOHA | `aloha`, `slottedaloha` |
| CSMA/CD | `csmacd`, `csma-cd` |
| CSMA/CA | `csmaca`, `csma-ca` |

## 📊 Example Output

```
=== SIMULATING SLOTTED ALOHA ===

Slot 0: Host 3 transmitted successfully
Slot 1: COLLISION (2 hosts attempted)
Slot 2: Host 7 transmitted successfully
...

=== SLOTTED ALOHA COMPLETED ===
Total time slots: 15234

╔══════════════════════════════════════╗
║       SIMULATION STATISTICS          ║
╠══════════════════════════════════════╣
║ Total Time Slots:            15,234 ║
║ Successful Transmissions:    10,000 ║
║ Collisions:                   3,127 ║
║ Idle Slots:                   2,107 ║
╠══════════════════════════════════════╣
║ Throughput:                  65.65% ║
║ Collision Rate:              20.52% ║
║ Channel Utilization:         86.17% ║
╠══════════════════════════════════════╣
║ Hosts:                           10 ║
║ Total Frames:                10,000 ║
║ Avg Time/Frame:                1.52 ║
╚══════════════════════════════════════╝
```

## 🏗️ Project Structure

```
networking/
├── Network.java              # Main class, simulation entry point
├── Protocol.java             # Abstract protocol + 3 implementations
├── Host.java                 # Host (node) with frame queue
├── Frame.java                # Data frame representation
└── NetworkStatistics.java    # Performance metrics tracker
```

### Class Diagram

```
Protocol (abstract)
  ├── SlottedALOHA
  ├── CSMA_CD
  └── CSMA_CA

Network
  ├── List<Host>
  └── Protocol

Host
  ├── Queue<Frame>
  ├── Backoff mechanism
  └── Collision state

NetworkStatistics
  ├── Throughput calculation
  ├── Collision tracking
  └── Efficiency metrics
```

## 🎓 Technical Details

### Exponential Backoff Algorithm

The simulator implements the binary exponential backoff algorithm used in IEEE 802.11:

```
Wait time = Random(0, 2^k - 1)
where k = min(backoff_exponent, MAX_EXPONENT)
```

- Initial k = 0 (wait time: 0)
- After collision: k++ (doubles the window)
- After success: k = 0 (reset)
- Maximum k = 10 (prevents overflow)

### Frame Queue Management

Each host maintains a queue of frames to transmit:
- Default: 1000 frames per host
- Frame size: 1 time slot (configurable)
- FIFO (First In, First Out) transmission

### Performance Metrics

**Throughput:** 
```
(Successful Transmissions / Total Time Slots) × 100%
```

**Collision Rate:**
```
(Collisions / Total Time Slots) × 100%
```

**Channel Utilization:**
```
((Successful + Collisions) / Total Time Slots) × 100%
```

## 📈 Performance Comparison

Typical results with 10 hosts, 1000 frames each:

| Protocol | Throughput | Collision Rate | Time Slots |
|----------|-----------|----------------|------------|
| Slotted ALOHA | ~36% | ~25% | ~28,000 |
| CSMA/CD | ~65% | ~20% | ~15,000 |
| CSMA/CA | ~55% | ~15% | ~18,000 |

*Note: Results vary based on random backoff selection*

### Key Observations

1. **CSMA/CD** typically shows highest throughput due to efficient collision detection
2. **CSMA/CA** has lowest collision rate due to collision avoidance mechanisms
3. **Slotted ALOHA** is simplest but least efficient for high traffic loads

## 🔬 Educational Value

This project demonstrates:

- **Networking Fundamentals:** MAC layer protocols, collision handling
- **Data Structures:** Queues, lists, iterators
- **Algorithms:** Exponential backoff, discrete event simulation
- **OOP Design:** Inheritance, polymorphism, abstraction
- **Performance Analysis:** Throughput, efficiency metrics
- **Statistics:** Data collection and analysis

## 🛠️ Customization

### Modify Frame Count

In `Host.java`, change `INITIAL_FRAMES`:
```java
private static final int INITIAL_FRAMES = 1000; // Change this
```

### Adjust Backoff Parameters

In `Host.java`, modify `MAX_BACKOFF_EXPONENT`:
```java
private static final int MAX_BACKOFF_EXPONENT = 10; // Increase for more aggressive backoff
```

### Change Frame Sizes

In `Frame.java`, adjust size constants:
```java
private static final int DEFAULT_FRAME_SIZE = 1;
private static final int MAX_FRAME_SIZE = 10;
```

## 🐛 Known Limitations

- Simplified collision detection (no partial packet transmission)
- Fixed frame sizes (no variable-length packets)
- Single-channel simulation (no multi-channel support)
- No packet loss simulation
- Assumes perfect carrier sensing

## 🚀 Future Enhancements

- [ ] Variable frame sizes with priority queuing
- [ ] Packet loss and error simulation
- [ ] Multi-channel support
- [ ] Real-time visualization (GUI)
- [ ] Additional protocols (Token Ring, Polling)
- [ ] Network topology support (not just shared medium)
- [ ] Statistical analysis tools (confidence intervals, hypothesis testing)

## 📚 References

- IEEE 802.11 Wireless LAN Standard
- Tanenbaum, A. S. & Wetherall, D. J. (2011). *Computer Networks* (5th ed.)
- Kurose, J. F. & Ross, K. W. (2017). *Computer Networking: A Top-Down Approach* (7th ed.)

## 👨‍💻 Author

**Aden**
- GitHub: [@Aden254](https://github.com/Aden254)
- Portfolio: [your-portfolio.vercel.app](https://your-portfolio.vercel.app)

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Inspired by classic networking textbooks and IEEE standards
- Built for educational purposes to demonstrate protocol behavior
- Thanks to the computer networking community for comprehensive documentation

---

**⭐ If you found this project helpful, please consider giving it a star!**
