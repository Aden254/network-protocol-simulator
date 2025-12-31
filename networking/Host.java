// AUTHOR: ADEN

// Network Protocol Simulator - Host Implementation

package networking;

import java.util.Queue;

import java.util.LinkedList;
import java.util.Random;

/**
 * Represents a host (node) in the network simulation.
 * Each host has a queue of frames to transmit and handles
 * collision detection and backoff mechanisms.
 */
public class Host {
    private final int id;
    private final Queue<Frame> frameQueue;
    private int waitTime;
    private int backoffExponent;
    private final Random random;
    private boolean hasCollision;
    private int framesSent;
    
    // Configuration
    private static final int INITIAL_FRAMES = 1000;
    private static final int MAX_BACKOFF_EXPONENT = 10;

    /**
     * Creates a new host with the specified ID.
     * Initializes the frame queue with a set number of frames.
     * 
     * @param id Unique identifier for this host
     */
    public Host(int id) {
        this.id = id;
        this.random = new Random();
        this.frameQueue = new LinkedList<>();
        this.waitTime = 0;
        this.backoffExponent = 0;
        this.hasCollision = false;
        this.framesSent = 0;

        // Initialize frame queue
        for (int i = 0; i < INITIAL_FRAMES; i++) {
            frameQueue.add(new Frame(this.id));
        }
    }

    /**
     * Gets the host's unique identifier.
     * 
     * @return Host ID
     */
    public int getId() {
        return id;
    }

    /**
     * Checks if the host has finished sending all frames.
     * 
     * @return true if no frames remain in queue
     */
    public boolean isDone() {
        return frameQueue.isEmpty();
    }

    /**
     * Checks if the host is ready to transmit in the current time slot.
     * Decrements wait time if host is waiting.
     * 
     * @return true if wait time is 0 (ready to send)
     */
    public boolean isReadyToSend() {
        if (waitTime == 0) {
            return true;
        } else {
            waitTime--;
            return false;
        }
    }

    /**
     * Gets the current frame to be sent (without removing it from queue).
     * 
     * @return The frame at the head of the queue
     */
    public Frame getCurrentFrame() {
        return frameQueue.peek();
    }

    /**
     * Marks the current frame as successfully transmitted.
     * Removes the frame from queue and resets backoff parameters.
     */
    public void finishTransmission() {
        backoffExponent = 0;
        waitTime = 0;
        frameQueue.poll();
        framesSent++;
        hasCollision = false;
    }

    /**
     * Implements exponential backoff algorithm.
     * Wait time is randomly chosen from [0, 2^k - 1] where k is backoff exponent.
     */
    public void applyBackoff() {
        if (backoffExponent < MAX_BACKOFF_EXPONENT) {
            backoffExponent++;
        }
        int maxWait = (int) Math.pow(2, backoffExponent);
        waitTime = random.nextInt(maxWait);
    }

    /**
     * Gets the number of time slots needed for current frame transmission.
     * 
     * @return Frame size (time slots)
     */
    public int getTimeSlotsNeeded() {
        Frame frame = frameQueue.peek();
        return frame != null ? frame.getSize() : 0;
    }

    /**
     * Gets the total number of frames successfully sent.
     * 
     * @return Count of transmitted frames
     */
    public int getFramesSent() {
        return framesSent;
    }

    /**
     * Gets the number of frames remaining in queue.
     * 
     * @return Remaining frame count
     */
    public int getRemainingFrames() {
        return frameQueue.size();
    }

    /**
     * Resets the backoff parameters (used after successful transmission).
     */
    public void resetBackoff() {
        backoffExponent = 0;
        waitTime = 0;
    }

    /**
     * Checks if this host experienced a collision.
     * 
     * @return true if collision occurred
     */
    public boolean hasCollision() {
        return hasCollision;
    }

    /**
     * Sets the collision status and applies backoff if collision occurred.
     * 
     * @param collision true if collision detected
     */
    public void setCollision(boolean collision) {
        this.hasCollision = collision;
        if (collision) {
            applyBackoff();
        } else {
            resetBackoff();
        }
    }

    @Override
    public String toString() {
        return String.format("Host %d [Sent: %d, Remaining: %d, Wait: %d]", 
                           id, framesSent, frameQueue.size(), waitTime);
    }
}
