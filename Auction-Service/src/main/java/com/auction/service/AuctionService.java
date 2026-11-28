
package com.auction.service;

import com.auction.dto.CreateAuctionRequest;
import com.auction.entity.Auction;
import com.auction.entity.AuctionStatus;
import com.auction.exception.AuctionException;
import com.auction.exception.ResourceNotFoundException;
import com.auction.repository.AuctionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuctionService {

    private final AuctionRepository auctionRepository;

    public AuctionService(AuctionRepository auctionRepository) {
        this.auctionRepository = auctionRepository;
    }

    // POST - Create Auction
    @Transactional
    public Auction createAuction(CreateAuctionRequest request) {

        validateRequest(request);

        Auction auction = new Auction();

        auction.setTitle(request.getTitle());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());
        auction.setCurrentHighestBid(request.getStartingPrice());
        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());
        auction.setStatus(AuctionStatus.CREATED);
        auction.setWinnerUsername(null);

        return auctionRepository.save(auction);
    }

    // GET - View All Auctions
    @Transactional(readOnly = true)
    public List<Auction> getAllAuctions() {
        return auctionRepository.findAll();
    }

    // GET - View Auction By ID
    @Transactional(readOnly = true)
    public Auction getAuctionById(Long id) {

        return auctionRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Auction not found with id: " + id
                        ));
    }

    // PUT - Start Auction
    @Transactional
    public Auction startAuction(Long id) {

        Auction auction = auctionRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Auction not found with id: " + id
                        ));

        if (auction.getStatus() != AuctionStatus.CREATED) {
            throw new AuctionException(
                    "Only CREATED auctions can be started"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(auction.getStartTime())) {
            throw new AuctionException(
                    "Auction start time has not arrived"
            );
        }

        if (!now.isBefore(auction.getEndTime())) {
            throw new AuctionException(
                    "Auction end time has already passed"
            );
        }

        auction.setStatus(AuctionStatus.ACTIVE);

        return auctionRepository.save(auction);
    }

    // PUT - Close Auction
    @Transactional
    public Auction closeAuction(Long id) {

        Auction auction = auctionRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Auction not found with id: " + id
                        ));

        if (auction.getStatus() != AuctionStatus.ACTIVE) {
            throw new AuctionException(
                    "Only ACTIVE auctions can be closed"
            );
        }

        auction.setStatus(AuctionStatus.CLOSED);

        return auctionRepository.save(auction);
    }

    // PUT - Update Auction
    @Transactional
    public Auction updateAuction(
            Long id,
            CreateAuctionRequest request) {

        validateRequest(request);

        Auction auction = auctionRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Auction not found with id: " + id
                        ));

        if (auction.getStatus() != AuctionStatus.CREATED) {
            throw new AuctionException(
                    "Only CREATED auctions can be updated"
            );
        }

        auction.setTitle(request.getTitle());
        auction.setDescription(request.getDescription());
        auction.setStartingPrice(request.getStartingPrice());
        auction.setCurrentHighestBid(request.getStartingPrice());
        auction.setStartTime(request.getStartTime());
        auction.setEndTime(request.getEndTime());

        return auctionRepository.save(auction);
    }

    // DELETE - Delete Auction
    @Transactional
    public void deleteAuction(Long id) {

        Auction auction = auctionRepository.findByIdForUpdate(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Auction not found with id: " + id
                        ));

        if (auction.getStatus() != AuctionStatus.CREATED) {
            throw new AuctionException(
                    "Only CREATED auctions can be deleted"
            );
        }

        auctionRepository.delete(auction);
    }

    // Validate Auction Request
    private void validateRequest(CreateAuctionRequest request) {

        if (request == null) {
            throw new AuctionException(
                    "Auction request cannot be null"
            );
        }

        if (request.getStartTime() == null ||
                request.getEndTime() == null) {

            throw new AuctionException(
                    "Start time and end time are required"
            );
        }

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new AuctionException(
                    "End time must be after start time"
            );
        }

        if (request.getStartingPrice() == null ||
                request.getStartingPrice().doubleValue() < 0) {

            throw new AuctionException(
                    "Starting price must be greater than or equal to 0"
            );
        }
    }
}
