package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;

public class ConfirmHandler implements MessageHandler {
    private Message clientMessage;

    public ConfirmHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.CONFIRM) {
            try {
                int deadPort = Integer.parseInt(clientMessage.getMessageText());
                AppConfig.heartbeatWorker.recordConfirm(deadPort);
            } catch (NumberFormatException e) {
                AppConfig.timestampedErrorPrint("Got confirm with bad text: " + clientMessage.getMessageText());
            }
        } else {
            AppConfig.timestampedErrorPrint("Confirm handler got a message that is not CONFIRM");
        }
    }
}
