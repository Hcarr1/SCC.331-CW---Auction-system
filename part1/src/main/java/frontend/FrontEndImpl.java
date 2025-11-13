package frontend;

import io.grpc.stub.StreamObserver;
import server.*;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Arrays;

public class FrontEndImpl extends AuctionServiceGrpc.AuctionServiceImplBase {
    private final Auction auction;

    public FrontEndImpl() throws Exception {
        Registry reg = LocateRegistry.getRegistry();
        this.auction = (Auction) reg.lookup("AuctionServer");
    }

    @Override
    public void register(RegisterRequest req, StreamObserver<RegisterReply> resp) {
        try {
            int id = auction.register(req.getEmail());
            resp.onNext(RegisterReply.newBuilder().setUserId(id).build());
            resp.onCompleted();
        } catch (Exception e) { resp.onError(e); }
    }

    @Override
    public void newAuction(NewAuctionRequest req, StreamObserver<NewAuctionReply> resp) {
        // TODO:
        // Construct an AuctionSaleItem from the gRPC request fields.
        // Forward newAuction(userId, item) to the RMI Auction server.
        // Build and return a NewAuctionReply with the created itemId.

        try {
            AuctionSaleItem item = new AuctionSaleItem(
                    req.getItem().getName(),
                    req.getItem().getDescription(),
                    req.getItem().getReservePrice()
            );

            int itemId = auction.newAuction(req.getUserId(), item);
            resp.onNext(NewAuctionReply.newBuilder().setItemId(itemId).build());
            resp.onCompleted();
        } catch (Exception e) { resp.onError(e); }
    }

    @Override
    public void bid(BidRequest req, StreamObserver<BidReply> resp) {
        // TODO:
        // Forward bid(userId, itemId, price) to the RMI Auction server.
        // Build and return a BidReply with success=true/false.

        try {
            boolean success = auction.bid(req.getUserId(), req.getItemId(), req.getPrice());
            resp.onNext(BidReply.newBuilder().setSuccess(success).build());
            resp.onCompleted();
        } catch (Exception e) { resp.onError(e); }
    }

    @Override
    public void listItems(Empty req, StreamObserver<ListReply> resp) {
        // TODO:
        // Call auction.listItems() on the RMI server.
        // Map each AuctionItem to the gRPC Item message.
        // Build and return a ListReply containing all items.
        try {
            AuctionItem[] auctionItems = auction.listItems();
            ListReply.Builder listReplyBuilder = ListReply.newBuilder();

            for (AuctionItem auctionItem : auctionItems) {
                Item item = Item.newBuilder()
                        .setItemId(auctionItem.getItemId())
                        .setDescription(auctionItem.getDescription())
                        .setReservePrice(auctionItem.getReservePrice())
                        .setHighestBid(auctionItem.getHighestBid())
                        .build();
                listReplyBuilder.addItems(item);
            }

            resp.onNext(listReplyBuilder.build());
            resp.onCompleted();
        } catch (Exception e) { resp.onError(e); }
    }

    @Override
    public void getSpec(GetSpecRequest req, StreamObserver<Item> resp) {
        // TODO:
        // Call auction.getSpec(itemId) on the RMI server.
        // If null, return an empty Item message.
        // Otherwise, map fields to a gRPC Item and return it.
        try {
            AuctionItem auctionItem = auction.getSpec(req.getItemId());
            Item.Builder itemBuilder = Item.newBuilder();

            if (auctionItem != null) {
                itemBuilder.setItemId(auctionItem.getItemId())
                        .setDescription(auctionItem.getDescription())
                        .setReservePrice(auctionItem.getReservePrice())
                        .setHighestBid(auctionItem.getHighestBid());
            }

            resp.onNext(itemBuilder.build());
            resp.onCompleted();
        } catch (Exception e) { resp.onError(e); }
    }

    @Override
    public void closeAuction(CloseRequest req, StreamObserver<AuctionResult> resp) {
        // TODO:
        // Forward closeAuction(userId, itemId) to the RMI Auction server.
        // If the result is null (e.g., wrong owner or already closed), return
        // an AuctionResult with zeroed fields.
        // Otherwise, map the AuctionResult fields and return them.

        try {
            server.AuctionResult result = auction.closeAuction(req.getUserId(), req.getItemId());
            AuctionResult.Builder resultBuilder = AuctionResult.newBuilder();

            if (result != null) {
                resultBuilder.setItemId(result.getItemID())
                        .setWinningUser(result.getWinningUser())
                        .setPrice(result.getPrice());
            } else {
                resultBuilder.setItemId(0).setWinningUser(0).setPrice(0);
            }

            resp.onNext(resultBuilder.build());
            resp.onCompleted();
        } catch (Exception e) { resp.onError(e); }
    }
}
