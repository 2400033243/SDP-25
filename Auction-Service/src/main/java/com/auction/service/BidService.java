package com.auction.service;

import com.auction.dto.BidResponse;
import com.auction.dto.PlaceBidRequest;
import com.auction.entity.Auction;
import com.auction.entity.AuctionStatus;
import com.auction.entity.Bid;
import com.auction.exception.AuctionException;
import com.auction.exception.ResourceNotFoundException;
import com.auction.repository.AuctionRepository;
import com.auction.repository.BidRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BidService {

    private final BidRepository bidRepository;
    private final AuctionRepository auctionRepository;

    public BidService(
            BidRepository bidRepository,
            AuctionRepository auctionRepository) {

        this.bidRepository = bidRepository;
        this.auctionRepository = auctionRepository;
    }

    @Transactional
    public BidResponse placeBid(
            Long auctionId,
            PlaceBidRequest request) {

        Auction auction = auctionRepository
                .findByIdForUpdate(auctionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Auction not found with id: " + auctionId
                        ));

        LocalDateTime now = LocalDateTime.now();

        if (auction.getStatus() != AuctionStatus.ACTIVE) {
            throw new AuctionException(
                    "Auction is not active"
            );
        }

        if (now.isBefore(auction.getStartTime())) {
            throw new AuctionException(
                    "Auction has not started yet"
            );
        }

        if (!now.isBefore(auction.getEndTime())) {
            auction.setStatus(AuctionStatus.CLOSED);
            auctionRepository.save(auction);

            throw new AuctionException(
                    "Auction has already ended"
            );
        }

        if (request.getAmount()
                .compareTo(auction.getCurrentHighestBid()) <= 0) {

            throw new AuctionException(
                    "Bid must be greater than current highest bid of "
                            + auction.getCurrentHighestBid()
            );
        }

        Bid bid = new Bid();

        bid.setAuctionId(auctionId);
        bid.setUsername(request.getUsername());
        bid.setAmount(request.getAmount());
        bid.setBidTime(now);

        Bid savedBid = bidRepository.save(bid);

        auction.setCurrentHighestBid(request.getAmount());

        auctionRepository.save(auction);

        return new BidResponse(
                savedBid.getId(),
                savedBid.getAuctionId(),
                savedBid.getUsername(),
                savedBid.getAmount(),
                savedBid.getBidTime()
        );
    }

    public List<Bid> getBidsForAuction(Long auctionId) {

        if (!auctionRepository.existsById(auctionId)) {
            throw new ResourceNotFoundException(
                    "Auction not found with id: " + auctionId
            );
        }

        return bidRepository
                .findByAuctionIdOrderByAmountDesc(auctionId);
    }
}