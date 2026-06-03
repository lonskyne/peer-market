package servent.message;

public class MutexReplyMessage extends BasicMessage {
    public MutexReplyMessage(int senderPort, int receiverPort) {
        super(MessageType.MUTEX_REPLY, senderPort, receiverPort);
    }
}
