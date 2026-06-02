package servent.message;

import app.model.MarketItem;

public class SearchResultMessage extends BasicMessage {
    public SearchResultMessage(int senderPort, int receiverPort, String messageText) {
        super(MessageType.SEARCH_RESULT, senderPort, receiverPort, messageText);
    }
}
