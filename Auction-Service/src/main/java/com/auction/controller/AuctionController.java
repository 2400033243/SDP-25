package com.auction.controller;

import com.auction.dto.CreateAuctionRequest;
import com.auction.entity.Auction;
import com.auction.service.AuctionService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auctions")
@CrossOrigin(origins = "*")
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    // POST - Create Auction
    @PostMapping
    public ResponseEntity<Auction> createAuction(
            @Valid @RequestBody CreateAuctionRequest request) {

        Auction auction = auctionService.createAuction(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(auction);
    }

    // GET - View All Auctions
    @GetMapping
    public ResponseEntity<List<Auction>> getAllAuctions() {

        return ResponseEntity.ok(auctionService.getAllAuctions());
    }

    // GET - View Auction By ID
    @GetMapping("/{id}")
    public ResponseEntity<Auction> getAuction(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(auctionService.getAuctionById(id));
    }

    // PUT - Start Auction
    @PutMapping("/{id}/start")
    public ResponseEntity<Auction> startAuction(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(auctionService.startAuction(id));
    }

    // PUT - Close Auction
    @PutMapping("/{id}/close")
    public ResponseEntity<Auction> closeAuction(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(auctionService.closeAuction(id));
    }

    // PUT - Update Auction
    @PutMapping("/{id}")
    public ResponseEntity<Auction> updateAuction(
            @PathVariable("id") Long id,
            @Valid @RequestBody CreateAuctionRequest request) {

        Auction updatedAuction =
                auctionService.updateAuction(id, request);

        return ResponseEntity.ok(updatedAuction);
    }

    // DELETE - Delete Auction
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAuction(
            @PathVariable("id") Long id) {

        auctionService.deleteAuction(id);

        return ResponseEntity.noContent().build();
    }
}
