package servent.message;

public class ConfirmMessage extends BasicMessage {
    public ConfirmMessage(int senderPort, int receiverPort, String messageText) {
        super(MessageType.CONFIRM, senderPort, receiverPort, messageText);
    }
}
