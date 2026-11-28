package com.auction.controller;

import com.auction.dto.BidResponse;
import com.auction.dto.PlaceBidRequest;
import com.auction.entity.Bid;
import com.auction.service.BidService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auctions")
@CrossOrigin(origins = "*")
public class BidController {

    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    @PostMapping("/{auctionId}/bids")
    public ResponseEntity<BidResponse> placeBid(
            @PathVariable Long auctionId,
            @Valid @RequestBody PlaceBidRequest request) {

        BidResponse response =
                bidService.placeBid(auctionId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{auctionId}/bids")
    public ResponseEntity<List<Bid>> getBids(
            @PathVariable Long auctionId) {

        return ResponseEntity.ok(
                bidService.getBidsForAuction(auctionId)
        );
    }
}