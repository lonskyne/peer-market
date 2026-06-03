package servent.handler;

import app.AppConfig;
import servent.message.BuyResultMessage;
import servent.message.Message;
import servent.message.MessageType;

public class BuyResultHandler implements MessageHandler {
    private final Message clientMessage;

    public BuyResultHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.BUY_RESULT) {
            BuyResultMessage msg = (BuyResultMessage) clientMessage;
            AppConfig.mutexManager.notifyBuyResult(msg.isSuccess(), msg.getReason(), msg.getNewQuantity());
        } else {
            AppConfig.timestampedErrorPrint("Buy result handler got a message that is not BUY_RESULT");
        }
    }
}
