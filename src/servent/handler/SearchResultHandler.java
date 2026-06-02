package servent.handler;

import app.AppConfig;
import app.model.MarketItem;
import servent.message.Message;

public class SearchResultHandler implements MessageHandler {
    private final Message clientMessage;

    public SearchResultHandler(Message clientMessage) {
        this.clientMessage = clientMessage;
    }

    @Override
    public void run() {
        MarketItem item = MarketItem.fromString(clientMessage.getMessageText());
        AppConfig.timestampedStandardPrint("[MARKET-SEARCH-RESULT] id=" + item.getItemId() + " name=" + item.getName() + " qty=" + item.getQuantity() + " owner=" + item.getOwnerId());
    }
}
