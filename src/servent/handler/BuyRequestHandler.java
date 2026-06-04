package servent.handler;

import app.AppConfig;
import app.ServentInfo;
import app.model.MarketItem;
import servent.message.*;
import servent.message.util.MessageUtil;

public class BuyRequestHandler implements MessageHandler {
    private final Message clientMessage;

    public BuyRequestHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        if (clientMessage.getMessageType() == MessageType.BUY_REQUEST) {

            BuyRequestMessage msg = (BuyRequestMessage) clientMessage;
            int itemId = msg.getItemId();
            int quantity = msg.getQuantity();

            MarketItem item = AppConfig.chordState.getOwnedItems().get(itemId);

            boolean success;
            String reason = null;
            int newQuantity = -1;

            if (item == null) {
                success = false;
                reason = "NOT_FOUND";
            } else if (item.getQuantity() < quantity) {
                success = false;
                reason = "OUT_OF_STOCK";
            } else {
                item.setQuantity(item.getQuantity() - quantity);
                newQuantity = item.getQuantity();
                success = true;

                // Update backup FIRST, before notifying buyer
                ServentInfo successor = AppConfig.chordState.getSuccessorTable()[0];
                if (successor != null &&
                        successor.getListenerPort() != AppConfig.myServentInfo.getListenerPort()) {
                    MessageUtil.sendMessage(new BuyUpdateMessage(
                            AppConfig.myServentInfo.getListenerPort(),
                            successor.getListenerPort(),
                            itemId, newQuantity
                    ));
                }
            }

            BuyResultMessage result = new BuyResultMessage(AppConfig.myServentInfo.getListenerPort(), msg.getRequesterPort(), itemId, newQuantity, success, reason);
            MessageUtil.sendMessage(result);
        } else {
            AppConfig.timestampedErrorPrint("Buy request handler got a message that is not BUY_REQUEST");
        }
    }
}
