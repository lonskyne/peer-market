package servent.message;

public class BuyResultMessage extends BasicMessage {
    private final int itemId;
    private final int newQuantity;
    private final boolean success;
    private final String reason;    // "NOT_FOUND" | "OUT_OF_STOCK" on failure

    public BuyResultMessage(int senderPort, int receiverPort, int itemId, int newQuantity, boolean success, String reason) {
        super(MessageType.BUY_RESULT, senderPort, receiverPort);
        this.itemId = itemId;
        this.newQuantity = newQuantity;
        this.success = success;
        this.reason = reason;
    }

    public int getItemId() {
        return itemId;
    }

    public int getNewQuantity() {
        return newQuantity;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getReason() {
        return reason;
    }
}