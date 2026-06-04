package servent.handler;

import app.AppConfig;
import app.model.MarketItem;
import servent.message.Message;
import servent.message.MessageType;

public class ReplicateHandler implements MessageHandler {
    private final Message clientMessage;

    public ReplicateHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.REPLICATE) {
            MarketItem item = MarketItem.fromString(clientMessage.getMessageText());

            MarketItem existing = AppConfig.chordState.getBackupItems().get(item.getItemId());

            if (existing == null || item.getQuantity() < existing.getQuantity()) {
                AppConfig.chordState.getBackupItems().put(item.getItemId(), item);
            }
        }
        else {
            AppConfig.timestampedErrorPrint("Replicate handler got a message that is not REPLICATE");
        }
    }
}
