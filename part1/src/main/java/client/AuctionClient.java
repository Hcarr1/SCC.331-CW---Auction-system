package client;

import frontend.*;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;

// A sample client which performs basic checks

public class AuctionClient {
    public static void main(String[] args) {
        ManagedChannel ch = ManagedChannelBuilder.forAddress("localhost", 50055)
                .usePlaintext().build();
        var stub = AuctionServiceGrpc.newBlockingStub(ch);

        // Register three users
        int alice = stub.register(RegisterRequest.newBuilder().setEmail("alice@lancaster.ac.uk").build()).getUserId();
        int bob   = stub.register(RegisterRequest.newBuilder().setEmail("bob@lancaster.ac.uk").build()).getUserId();
        int carol = stub.register(RegisterRequest.newBuilder().setEmail("carol@lancaster.ac.uk").build()).getUserId();
        System.out.printf("Users -> alice=%d bob=%d carol=%d%n", alice, bob, carol);

        // TODO:  make sure to test the functionality before submitting!
 
        // 1. Start a few auctions using one or more of the registered users.
        //    - Construct and send NewAuctionRequest messages.
        //    - Print returned item IDs.
        int item1 = stub.newAuction(NewAuctionRequest.newBuilder()
                .setUserId(alice)
                .setItem(AuctionItemProto.newBuilder()
                        .setName("Laptop")
                        .setDescription("A powerful gaming laptop")
                        .setReservePrice(500)
                        .build())
                .build()).getItemId();
        System.out.printf("Alice created auction for Laptop with itemID=%d%n", item1);
        // 2. Have multiple users place bids on these items.
        //    - Use BidRequest messages.
        //    - Print whether each bid was accepted or rejected.
        boolean bid1 = stub.bid(BidRequest.newBuilder()
                .setUserId(bob)
                .setItemId(item1)
                .setPrice(550)
                .build()).getSuccess();
        System.out.printf("Bob placed bid of 600 on itemID=%d: %s%n", item1, bid1 ? "ACCEPTED" : "REJECTED");
        boolean bid2 = stub.bid(BidRequest.newBuilder()
                .setUserId(carol)
                .setItemId(item1)
                .setPrice(600)
                .build()).getSuccess();
        System.out.printf("Carol placed bid of 600 on itemID=%d: %s%n", item1, bid2 ? "ACCEPTED" : "REJECTED");
        boolean bid3 = stub.bid(BidRequest.newBuilder()
                .setUserId(bob)
                .setItemId(item1)
                .setPrice(700)
                .build()).getSuccess();
        System.out.printf("Bob placed bid of 700 on itemID=%d: %s%n", item1, bid3 ? "ACCEPTED" : "REJECTED");
        // 3. Test listing and inspecting items.
        //    - Call listItems() to verify current highest bids and reserve prices.
        //    - Optionally call getSpec() for a specific item.
        var items = stub.listItems(Empty.newBuilder().build()).getItemsList();
        System.out.println("Current active items:");
        for (var it : items) {
            System.out.printf("ItemID=%d Name=%s Desc=%s Reserve=%d HighestBid=%d%n",
                    it.getItemId(), it.getName(), it.getDescription(), it.getReservePrice(), it.getHighestBid());
        }
        // 4. Close an auction.
        //    - Ensure only the creator can close it.
        //    - Print the returned AuctionResult.
        var result = stub.closeAuction(CloseAuctionRequest.newBuilder()
                .setUserId(alice)
                .setItemId(item1)
                .build());
        System.out.printf("Auction for itemID=%d closed by Alice: WinningUser=%d Price=%d%n",
                item1, result.getWinningUser(), result.getPrice());
        // 5. Try edge cases:
        //    - Bidding on a non-existent item.
        //    - Bidding below reserve price.
        //    - Closing an auction twice.
        //    - Closing an auction by a non-owner.
        boolean invalidBid = stub.bid(BidRequest.newBuilder()
                .setUserId(bob)
                .setItemId(9999) // non-existent item
                .setPrice(100)
                .build()).getSuccess();
        System.out.printf("Bob placed bid on non-existent itemID=9999: %s%n", invalidBid ? "ACCEPTED" : "REJECTED");
        boolean lowBid = stub.bid(BidRequest.newBuilder()
                .setUserId(carol)
                .setItemId(item1)
                .setPrice(400) // below reserve price
                .build()).getSuccess();
        System.out.printf("Carol placed low bid of 400 on itemID=%d: %s%n", item1, lowBid ? "ACCEPTED" : "REJECTED");
        var secondClose = stub.closeAuction(CloseAuctionRequest.newBuilder()
                .setUserId(alice)
                .setItemId(item1)
                .build());
        System.out.printf("Alice attempted to close auction for itemID=%d again: WinningUser=%d Price=%d%n",
                item1, secondClose.getWinningUser(), secondClose.getPrice());
        var unauthorizedClose = stub.closeAuction(CloseAuctionRequest.newBuilder()
                .setUserId(bob) // not the owner
                .setItemId(item1)
                .build());
        System.out.printf("Bob attempted to close auction for itemID=%d: WinningUser=%d Price=%d%n",
                item1, unauthorizedClose.getWinningUser(), unauthorizedClose.getPrice());
        // 6. Print a summary of expected vs. actual outcomes for basic validation.
        System.out.println("Test completed. Please verify the outputs above for correctness.");
        ch.shutdown();
    }
}
