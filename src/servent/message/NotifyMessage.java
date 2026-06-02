package servent.message;

public class NotifyMessage extends BasicMessage {
    public NotifyMessage(int senderPort, int receiverPort, String messageText) {
        super(MessageType.NOTIFY, senderPort, receiverPort, messageText);
    }
}
