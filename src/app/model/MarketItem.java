package app.model;

import java.io.Serializable;

public class MarketItem implements Serializable {
    private final int itemId;
    private final String name;
    private int quantity;
    private final int ownerId;

    public MarketItem(int itemId, String name, int quantity, int ownerId) {
        this.itemId = itemId;
        this.name = name;
        this.quantity = quantity;
        this.ownerId = ownerId;
    }

    public int getItemId()    { return itemId; }
    public String getName()   { return name; }
    public int getQuantity()  { return quantity; }
    public int getOwnerId()   { return ownerId; }
    public void setQuantity(int q) { this.quantity = q; }

    @Override
    public String toString() {
        return itemId + "," + name + "," + quantity + "," + ownerId;
    }

    public static MarketItem fromString(String s) {
        String[] p = s.split(",", 4);
        return new MarketItem(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2]), Integer.parseInt(p[3]));
    }
}
