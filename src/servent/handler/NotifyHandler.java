package servent.handler;

import app.AppConfig;
import app.ServentInfo;
import servent.message.Message;
import servent.message.MessageType;

public class NotifyHandler implements MessageHandler {
    private Message clientMessage;

    public NotifyHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.NOTIFY) {
            AppConfig.timestampedStandardPrint("[MARKET-NOTIFICATION] node:" + clientMessage.getSenderPort() + " posted item_id:" + clientMessage.getMessageText());
        } else {
            AppConfig.timestampedErrorPrint("Notify handler got a message that is not NOTIFY");
        }
    }
}
