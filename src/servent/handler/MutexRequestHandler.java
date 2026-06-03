package servent.handler;

import app.AppConfig;
import app.MutexManager;
import servent.message.*;
import servent.message.util.MessageUtil;

public class MutexRequestHandler implements MessageHandler {
    private final Message clientMessage;

    public MutexRequestHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.MUTEX_REQUEST) {
            MutexRequestMessage mrMessage = (MutexRequestMessage) clientMessage;

            // Lamport clock update
            AppConfig.mutexManager.updateClock(mrMessage.getRequestTimeStamp());

            int myPort = AppConfig.myServentInfo.getListenerPort();

            MutexManager.MutexState state = AppConfig.mutexManager.getState();

            boolean iHavePriority = state.wantingCS
                    && state.itemId == mrMessage.getItemId()
                    && (state.timestamp < mrMessage.getRequestTimeStamp()
                    || (state.timestamp == mrMessage.getRequestTimeStamp()
                    && myPort < mrMessage.getOriginalSenderPort()));

            if (iHavePriority) {
                AppConfig.mutexManager.deferReply(mrMessage.getOriginalSenderPort());
            } else {
                MessageUtil.sendMessage(new MutexReplyMessage(myPort, mrMessage.getOriginalSenderPort()));
            }
        }
        else {
            AppConfig.timestampedErrorPrint("Mutex request handler got a message that is not MUTEX_REQUEST");
        }
    }

}