package servent.handler;

import app.AppConfig;
import app.model.MarketItem;
import servent.message.BuyUpdateMessage;
import servent.message.Message;
import servent.message.MessageType;

public class BuyUpdateHandler implements MessageHandler {

    private final Message clientMessage;

    public BuyUpdateHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.BUY_UPDATE) {
            BuyUpdateMessage buMessage = (BuyUpdateMessage) clientMessage;

            AppConfig.timestampedStandardPrint("[BUY-UPDATE] item_id:" + buMessage.getItemId()
                    + " new_qty:" + buMessage.getNewQuantity());

            MarketItem backup = AppConfig.chordState.getBackupItems().get(buMessage.getItemId());
            if (backup != null)
                backup.setQuantity(buMessage.getNewQuantity());
        }
        else {
            AppConfig.timestampedErrorPrint("Buy update handler got a message that is not BUY_UPDATE");
        }
    }
}
