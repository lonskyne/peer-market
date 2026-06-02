package servent.handler;

import app.AppConfig;
import app.ServentInfo;
import servent.message.Message;
import servent.message.MessageType;

public class SubscribeHandler implements MessageHandler {
    private Message clientMessage;

    public SubscribeHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.SUBSCRIBE) {
            ServentInfo subscriber = new ServentInfo("localhost", clientMessage.getSenderPort());
            AppConfig.chordState.addSubscriber(subscriber);
        } else {
            AppConfig.timestampedErrorPrint("Subscribe handler got a message that is not SUBSCRIBE");
        }
    }
}
