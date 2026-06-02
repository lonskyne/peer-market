package servent.message;

public class AckMessage extends BasicMessage{
    public AckMessage(int senderPort, int receiverPort) {
        super(MessageType.ACK, senderPort, receiverPort);
    }
}
