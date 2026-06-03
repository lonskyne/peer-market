package servent.message;

public class BuyUpdateMessage extends BasicMessage {
    private int itemId;
    private int newQuantity;

    public BuyUpdateMessage(int senderPort, int receiverPort, int itemId, int newQuantity) {
        super(MessageType.BUY_UPDATE, senderPort, receiverPort);
        this.itemId = itemId;
        this.newQuantity = newQuantity;
    }

    public int getItemId() {
        return itemId;
    }

    public int getNewQuantity() {
        return newQuantity;
    }
}
