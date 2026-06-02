package servent.message;

public class ReplicateMessage extends BasicMessage {
    public ReplicateMessage(int senderPort, int receiverPort, String messageText) {
        super(MessageType.REPLICATE, senderPort, receiverPort, messageText);
    }
}
