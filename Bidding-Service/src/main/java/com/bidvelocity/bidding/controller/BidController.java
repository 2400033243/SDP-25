package com.bidvelocity.bidding.controller;

import com.bidvelocity.bidding.model.Bid;
import com.bidvelocity.bidding.service.BidService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bids")
public class BidController {

    private final BidService bidService;

    public BidController(BidService bidService) {
        this.bidService = bidService;
    }

    @PostMapping
    public ResponseEntity<?> placeBid(
            @RequestBody Bid bid) {

        try {

            Bid savedBid =
                    bidService.placeBid(bid);

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(savedBid);

        } catch (RuntimeException e) {

            return ResponseEntity
                    .badRequest()
                    .body(e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBid(
            @PathVariable Long id) {

        try {

            return ResponseEntity.ok(
                    bidService.getBid(id)
            );

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(e.getMessage());
        }
    }

    @GetMapping("/auction/{auctionId}")
    public ResponseEntity<List<Bid>> getBidsByAuction(
            @PathVariable Long auctionId) {

        return ResponseEntity.ok(
                bidService.getBidsByAuction(
                        auctionId)
        );
    }
}
