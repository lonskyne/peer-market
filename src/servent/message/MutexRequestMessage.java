package servent.message;

public class MutexRequestMessage extends BasicMessage {
    private int requestTimeStamp;
    private int itemId;
    private int originalSenderPort;

    public MutexRequestMessage(int senderPort, int receiverPort, int requestTimeStamp, int itemId, int originalSenderPort) {
        super(MessageType.MUTEX_REQUEST, senderPort, receiverPort);

        this.requestTimeStamp = requestTimeStamp;
        this.itemId = itemId;
        this.originalSenderPort = originalSenderPort;
    }

    public int getRequestTimeStamp() {
        return requestTimeStamp;
    }

    public int getItemId() {
        return itemId;
    }

    public int getOriginalSenderPort() {
        return originalSenderPort;
    }
}
