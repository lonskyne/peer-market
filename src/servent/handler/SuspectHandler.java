package servent.handler;

import app.AppConfig;
import servent.message.ConfirmMessage;
import servent.message.Message;
import servent.message.MessageType;
import servent.message.util.MessageUtil;

public class SuspectHandler implements MessageHandler{
    private Message clientMessage;

    public SuspectHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.SUSPECT) {
            try {
                int suspectedPort = Integer.parseInt(clientMessage.getMessageText());
                Long seen = AppConfig.chordState.getLastSeen().get(suspectedPort);
                boolean deadToMe = seen == null || System.currentTimeMillis() - seen >= AppConfig.WEAK_FAILURE_THRESHOLD;
                boolean alreadySuspected = AppConfig.heartbeatWorker.isSuspected(suspectedPort);

                if (deadToMe || alreadySuspected) {
                    Message confirm = new ConfirmMessage(AppConfig.myServentInfo.getListenerPort(), clientMessage.getSenderPort(), String.valueOf(suspectedPort));
                    MessageUtil.sendMessage(confirm);
                }
            } catch (NumberFormatException e) {
                AppConfig.timestampedErrorPrint("Got suspect with bad text: " + clientMessage.getMessageText());
            }
        } else {
            AppConfig.timestampedErrorPrint("Suspect handler got a message that is not SUSPECT");
        }
    }
}
