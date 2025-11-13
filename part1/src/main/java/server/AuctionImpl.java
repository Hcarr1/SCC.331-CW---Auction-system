package server;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class AuctionImpl extends UnicastRemoteObject implements Auction {
    // TODO declare (thread-safe) state variables to keep track of users,items,auction owners, etc.
    private final HashMap<Integer, String> userMap = new HashMap<>();
    private final HashMap<Integer, AuctionItem> itemMap = new HashMap<>();
    private final HashMap<Integer, Integer> itemOwnerMap = new HashMap<>();
    private final Set<Integer> closedItems = new HashSet<>();

    public AuctionImpl() throws RemoteException { 
        super();
        // TODO: initialise state variables
        private final AtomicInteger userIdCounter = new AtomicInteger(1);
        private final AtomicInteger itemIdCounter = new AtomicInteger(1);
    }

    @Override
    public synchronized int register(String email) {
        // TODO:
        // - Allocate a new userID
        // - Record mapping userID -> email
        // - Return the new userID
        int userID = userIdCounter.getAndIncrement();
        userMap.put(userID, email);
        return userID; // TODO: replace with allocated userID
    }

    @Override
    public synchronized int newAuction(int userID, AuctionSaleItem item) {
        // TODO:
        // - If userID not registered, return -1 
        // - Create a new itemID 
        // - Store AuctionItem with initial highestBid = 0
        // - Record itemOwner[itemID] = userID
        // - Return itemID
        if (!userMap.containsKey(userID)) {
            return -1;
        }
        int itemID = itemIdCounter.getAndIncrement();
        AuctionItem auctionItem = new AuctionItem(itemID, item.name, item.description, item.reservePrice);
        itemMap.put(itemID, auctionItem);
        itemOwnerMap.put(itemID, userID);
        return itemID; // TODO: replace with itemID or -1 on failure
    }

    @Override
    public synchronized AuctionItem getSpec(int itemID) {
        // TODO:
        // - Return the AuctionItem for itemID, or null if not found
        if (itemMap.containsKey(itemID)) {
            return itemMap.get(itemID);
        }
        return null;
    }

    @Override
    public synchronized AuctionItem[] listItems() {
        // TODO:
        // - Return all currently active items (do not return items from closed auctions).
        List<AuctionItem> activeItems = new ArrayList<>();
        for (Map.Entry<Integer, AuctionItem> entry : itemMap.entrySet()) {
            if (!closedItems.contains(entry.getKey())) {
                activeItems.add(entry.getValue());
            }
        }
        return activeItems.toArray(new AuctionItem[0]);
    }

    @Override
    public synchronized boolean bid(int userID, int itemID, int price) {
        // TODO:
        // - If item missing OR user unknown OR item already closed -> return false.
        // - If price > current highestBid AND price >= reservePrice:
        //     - Update highestBid and return true.
        // - Otherwise, return false to indicate unsuccessful bid.
        if (!itemMap.containsKey(itemID) || !userMap.containsKey(userID) || closedItems.contains(itemID)) {
            return false;
        }
        AuctionItem auctionItem = itemMap.get(itemID);
        if (price > auctionItem.highestBid && price >= auctionItem.reservePrice) {
            auctionItem.highestBid = price;
            return true;
        }
    }

    @Override
    public synchronized AuctionResult closeAuction(int userID, int itemID) {
        // TODO:
        // - Look up item; if missing, return null.
        // - Check owner: only creator can close; if not owner, return null.
        // - Mark item as closed (add to closedItems) and remove from active items map.
        // - Return AuctionResult(itemID, winningUser=userID, price=highestBid).
        if (!itemMap.containsKey(itemID)) {
            return null;
        }
        if (itemOwnerMap.get(itemID) != userID) {
            return null;
        }
        closedItems.add(itemID);
        itemMap.remove(itemID);
        itemOwnerMap.remove(itemID);
        AuctionItem auctionItem = itemMap.get(itemID);
        return new AuctionResult(itemID, userID, auctionItem.highestBid);
    }
}
