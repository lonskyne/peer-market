package app;

import app.model.MarketItem;
import servent.message.*;
import servent.message.util.MessageUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class MutexManager {
    private int clock = 0;
    private volatile boolean wantingCS = false;
    private int pendingItemId;
    private int pendingQuantity;
    private int requestTimestamp;
    private final Set<Integer> deferredReplies = ConcurrentHashMap.newKeySet();
    private volatile int pendingReplies = 0;
    private final Object lock = new Object();

    private volatile Boolean lastBuySuccess = null;
    private volatile String lastBuyReason = null;
    private volatile int lastBuyNewQuantity = -1;
    private final Object buyResultLock = new Object();

    private volatile Integer pendingOwnerPort = null;
    private final Object ownerPortLock = new Object();

    public synchronized void updateClock(int receivedTimestamp) {
        clock = Math.max(clock, receivedTimestamp) + 1;
    }

    public synchronized int incrementClock() {
        return ++clock;
    }

    public boolean isWantingCS() {
        return wantingCS;
    }

    public int getPendingItemId() {
        return pendingItemId;
    }

    public int getRequestTimestamp() {
        return requestTimestamp;
    }

    public Object getLock() {
        return lock;
    }

    public void deferReply(int port) {
        deferredReplies.add(port);
    }

    public synchronized void decrementPendingReplies() {
        pendingReplies--;
    }

    public int getPendingReplies() {
        return pendingReplies;
    }

    public void requestCS(int itemId, int quantity) {
        synchronized (this) {
            requestTimestamp = incrementClock();
            wantingCS = true;
            pendingItemId = itemId;
            pendingQuantity = quantity;
        }

        // Snapshot all other nodes (list must not change while waiting for replies)
        List<ServentInfo> others = new ArrayList<>(AppConfig.chordState.getAllNodesForBroadcast());
        others.removeIf(si -> si.getListenerPort() == AppConfig.myServentInfo.getListenerPort());

        pendingReplies = others.size();

        AppConfig.timestampedStandardPrint("[MUTEX-REQUEST] item_id:" + itemId);

        // If only node in ring, skip to CS
        if (pendingReplies == 0) {
            executeCS(itemId, quantity);
            return;
        }

        for (ServentInfo node : others) {
            MutexRequestMessage mutexRequestMessage = new MutexRequestMessage(AppConfig.myServentInfo.getListenerPort(), node.getListenerPort(), requestTimestamp, itemId, AppConfig.myServentInfo.getListenerPort());
            MessageUtil.sendMessage(mutexRequestMessage);
        }

        // Wait for all replies
        synchronized (lock) {
            while (pendingReplies > 0) {
                try {
                    lock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }

        executeCS(itemId, quantity);
    }

    private void executeCS(int itemId, int quantity) {
        AppConfig.timestampedStandardPrint("[MUTEX-ACQUIRED]");

        int ownerPort = resolveOwnerPort(itemId);

        if (ownerPort == -1) {
            // DHT lookup failed
            AppConfig.timestampedStandardPrint("[MARKET-BUY-FAIL] item_id:" + itemId + " reason:OWNER_NOT_FOUND");

        } else if (ownerPort == AppConfig.myServentInfo.getListenerPort()) {
            executeBuyLocally(itemId, quantity);
        } else {
            lastBuySuccess = null;

            BuyRequestMessage msg = new BuyRequestMessage(
                    AppConfig.myServentInfo.getListenerPort(),
                    ownerPort,
                    itemId, quantity,
                    AppConfig.myServentInfo.getListenerPort()
            );
            MessageUtil.sendMessage(msg);

            synchronized (buyResultLock) {
                long deadline = System.currentTimeMillis() + 10000;
                while (lastBuySuccess == null) {
                    long remaining = deadline - System.currentTimeMillis();
                    if (remaining <= 0) {
                        AppConfig.timestampedStandardPrint("[MARKET-BUY-FAIL] item_id:" + itemId + " reason:OWNER_UNREACHABLE");
                        lastBuySuccess = false;
                        break;
                    }
                    try {
                        buyResultLock.wait(remaining);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }

            if (lastBuySuccess) {
                AppConfig.timestampedStandardPrint("[MARKET-BUY-SUCCESS] item_id:" + itemId + " qty_bought:" + quantity + " remaining_qty:" + lastBuyNewQuantity);
            } else {
                AppConfig.timestampedStandardPrint("[MARKET-BUY-FAIL] item_id:" + itemId + " reason:" + lastBuyReason
                );
            }
        }

        AppConfig.timestampedStandardPrint("[MUTEX-RELEASED]");
        wantingCS = false;

        for (int port : deferredReplies) {
            MutexReplyMessage reply = new MutexReplyMessage(
                    AppConfig.myServentInfo.getListenerPort(), port
            );
            MessageUtil.sendMessage(reply);
        }
        deferredReplies.clear();
    }

    private int resolveOwnerPort(int itemId) {
        // Check if we own the item first
        if (AppConfig.chordState.getOwnedItems().containsKey(itemId)) {
            return AppConfig.myServentInfo.getListenerPort();
        }

        int dhtKey = ChordState.chordHash(itemId);
        int val = AppConfig.chordState.getValue(dhtKey);

        if (val >= 0) {
            return val;
        }

        // val == -2, answer coming async via TellGetHandler
        synchronized (ownerPortLock) {
            pendingOwnerPort = null;
            while (pendingOwnerPort == null) {
                try {
                    ownerPortLock.wait(5000);
                    if (pendingOwnerPort == null) {
                        if (AppConfig.chordState.getOwnedItems().containsKey(itemId)) {
                            return AppConfig.myServentInfo.getListenerPort();
                        }
                        return -1;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return -1;
                }
            }
        }
        int port = pendingOwnerPort;
        pendingOwnerPort = null;
        return port;
    }

    public void notifyOwnerPortResolved(int port) {
        synchronized (ownerPortLock) {
            pendingOwnerPort = port;
            ownerPortLock.notifyAll();
        }
    }

    public void notifyBuyResult(boolean success, String reason, int newQuantity) {
        synchronized (buyResultLock) {
            lastBuySuccess = success;
            lastBuyReason = reason;
            lastBuyNewQuantity = newQuantity;
            buyResultLock.notifyAll();
        }
    }

    private void executeBuyLocally(int itemId, int quantity) {
        MarketItem item = AppConfig.chordState.getOwnedItems().get(itemId);

        if (item == null) {
            AppConfig.timestampedStandardPrint("[MARKET-BUY-FAIL] item_id:" + itemId + " reason:NOT_FOUND");
        } else if (item.getQuantity() < quantity) {
            AppConfig.timestampedStandardPrint("[MARKET-BUY-FAIL] item_id:" + itemId + " reason:OUT_OF_STOCK");
        } else {
            item.setQuantity(item.getQuantity() - quantity);
            AppConfig.timestampedStandardPrint("[MARKET-BUY-SUCCESS] item_id:" + itemId + " qty_bought:" + quantity + " remaining_qty:" + item.getQuantity());
            sendBuyUpdate(itemId, item.getQuantity());
        }
    }

    private void sendBuyUpdate(int itemId, int newQuantity) {
        ServentInfo successor = AppConfig.chordState.getSuccessorTable()[0];
        if (successor == null)
            return;

        if (successor.getListenerPort() == AppConfig.myServentInfo.getListenerPort())
            return;

        BuyUpdateMessage buyUpdateMessage = new BuyUpdateMessage(AppConfig.myServentInfo.getListenerPort(), successor.getListenerPort(), itemId, newQuantity);
        MessageUtil.sendMessage(buyUpdateMessage);
    }

    public void handleNodeFailure(int deadPort) {
        if (!wantingCS)
            return;

        synchronized (lock) {
            if (pendingReplies <= 0)
                return;

            pendingReplies--;

            if (pendingReplies == 0) {
                // Re-broadcast to all live nodes to get fresh confirmation
                List<ServentInfo> others = new ArrayList<>(AppConfig.chordState.getAllNodesForBroadcast());
                others.removeIf(si -> si.getListenerPort() == AppConfig.myServentInfo.getListenerPort() || si.getListenerPort() == deadPort);

                if (others.isEmpty()) {
                    lock.notifyAll();
                } else {
                    pendingReplies = others.size();
                    for (ServentInfo node : others) {
                        MessageUtil.sendMessage(new MutexRequestMessage(
                                AppConfig.myServentInfo.getListenerPort(),
                                node.getListenerPort(),
                                requestTimestamp,
                                pendingItemId,
                                AppConfig.myServentInfo.getListenerPort()
                        ));
                    }
                }
            }
        }
    }

    public synchronized MutexState getState() {
        return new MutexState(wantingCS, pendingItemId, requestTimestamp);
    }

    public static class MutexState {
        public final boolean wantingCS;
        public final int itemId;
        public final int timestamp;

        public MutexState(boolean wantingCS, int itemId, int timestamp) {
            this.wantingCS = wantingCS;
            this.itemId = itemId;
            this.timestamp = timestamp;
        }
    }
}