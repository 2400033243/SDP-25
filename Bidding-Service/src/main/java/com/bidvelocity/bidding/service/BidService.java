
package com.bidvelocity.bidding.service;

import com.bidvelocity.bidding.client.AuctionClient;
import com.bidvelocity.bidding.client.AuctionResponse;
import com.bidvelocity.bidding.model.Bid;
import com.bidvelocity.bidding.repository.BidRepository;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BidService {

    private final BidRepository bidRepository;
    private final AuctionClient auctionClient;

    public BidService(
            BidRepository bidRepository,
            AuctionClient auctionClient) {
        this.bidRepository = bidRepository;
        this.auctionClient = auctionClient;
    }

    public Bid placeBid(Bid bid) {

        if (bid.getAuctionId() == null) {
            throw new RuntimeException("Auction ID is required");
        }

        if (bid.getBidAmount() == null || bid.getBidAmount() <= 0) {
            throw new RuntimeException("Bid amount must be greater than zero");
        }

        AuctionResponse auction;

        try {
            auction = auctionClient.getAuction(bid.getAuctionId());
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException(
                    "Auction not found or Auction Service unavailable");
        }

        if (auction == null) {
            throw new RuntimeException("Auction not found");
        }

        if (!"ACTIVE".equalsIgnoreCase(auction.getStatus())) {
            throw new RuntimeException("Auction is not active");
        }

        double minimumBid = auction.getCurrentHighestBid() != null
                ? auction.getCurrentHighestBid()
                : auction.getStartingPrice();

        if (bid.getBidAmount() <= minimumBid) {
            throw new RuntimeException(
                    "Bid must be greater than current highest bid");
        }

        bid.setBidTime(LocalDateTime.now());
        bid.setStatus("ACCEPTED");

        return bidRepository.save(bid);
    }

    public Bid getBid(Long id) {
        return bidRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Bid not found"));
    }

    public List<Bid> getBidsByAuction(Long auctionId) {
        return bidRepository
                .findByAuctionIdOrderByBidAmountDesc(auctionId);
    }
}
