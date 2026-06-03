package servent.message;

public class BuyRequestMessage extends BasicMessage {
    private final int itemId;
    private final int quantity;
    private final int requesterPort;

    public BuyRequestMessage(int senderPort, int receiverPort, int itemId, int quantity, int requesterPort) {
        super(MessageType.BUY_REQUEST, senderPort, receiverPort);
        this.itemId = itemId;
        this.quantity = quantity;
        this.requesterPort = requesterPort;
    }

    public int getItemId() {
        return itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getRequesterPort() {
        return requesterPort;
    }
}
