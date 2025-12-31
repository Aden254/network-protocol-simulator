// AUTHOR: ADEN..
// Network Protocol Simulator - Frame Implementation

package networking;

/**
 * Represents a data frame to be transmitted across the network.
 * Each frame has a sender ID and size (in time slots required for transmission).
 */
public class Frame {
    private final int senderId;
    private final int size;
    
    // Frame size constants
    private static final int DEFAULT_FRAME_SIZE = 1;
    private static final int MIN_FRAME_SIZE = 1;
    private static final int MAX_FRAME_SIZE = 10;

    /**
     * Creates a new frame with default size.
     * 
     * @param senderId ID of the host sending this frame
     */
    public Frame(int senderId) {
        this(senderId, DEFAULT_FRAME_SIZE);
    }

    /**
     * Creates a new frame with specified size.
     * 
     * @param senderId ID of the host sending this frame
     * @param size Size of frame (time slots needed for transmission)
     */
    public Frame(int senderId, int size) {
        this.senderId = senderId;
        this.size = Math.max(MIN_FRAME_SIZE, Math.min(size, MAX_FRAME_SIZE));
    }

    /**
     * Creates a frame with random size between min and max.
     * 
     * @param senderId ID of the host sending this frame
     * @param minSize Minimum frame size
     * @param maxSize Maximum frame size
     * @return Frame with random size
     */
    public static Frame createRandomSizeFrame(int senderId, int minSize, int maxSize) {
        int randomSize = minSize + (int)(Math.random() * (maxSize - minSize + 1));
        return new Frame(senderId, randomSize);
    }

    /**
     * Gets the sender's ID.
     * 
     * @return Sender ID
     */
    public int getSenderId() {
        return senderId;
    }

    /**
     * Gets the frame size (time slots needed).
     * 
     * @return Frame size
     */
    public int getSize() {
        return size;
    }

    @Override
    public String toString() {
        return String.format("Frame[sender=%d, size=%d]", senderId, size);
    }
}
