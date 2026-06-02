package servent.handler;

import app.AppConfig;
import servent.message.Message;
import servent.message.MessageType;

public class AckHandler implements MessageHandler{
    private Message clientMessage;

    public AckHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.ACK) {
            AppConfig.chordState.recordHeartbeat(clientMessage.getSenderPort());
        } else {
            AppConfig.timestampedErrorPrint("Ack handler got a message that is not ACK");
        }

    }
}
