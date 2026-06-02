package servent.message;

public class SuspectMessage extends BasicMessage {
    public SuspectMessage(int senderPort, int receiverPort, String messageText) {
        super(MessageType.SUSPECT, senderPort, receiverPort, messageText);
    }
}
