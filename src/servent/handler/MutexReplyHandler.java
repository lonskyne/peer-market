package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;

public class MutexReplyHandler implements MessageHandler {
    private final Message clientMessage;

    public MutexReplyHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.MUTEX_REPLY) {
            synchronized (AppConfig.mutexManager.getLock()) {
                AppConfig.mutexManager.decrementPendingReplies();
                if (AppConfig.mutexManager.getPendingReplies() == 0) {
                    AppConfig.mutexManager.getLock().notifyAll();
                }
            }
        }
        else {
            AppConfig.timestampedErrorPrint("Mutex reply handler got a message that is not MUTEX_REPLY");
        }
    }
}
