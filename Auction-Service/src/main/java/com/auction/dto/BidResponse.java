package com.auction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BidResponse {

    private Long id;
    private Long auctionId;
    private String username;
    private BigDecimal amount;
    private LocalDateTime bidTime;

    public BidResponse() {
    }

    public BidResponse(
            Long id,
            Long auctionId,
            String username,
            BigDecimal amount,
            LocalDateTime bidTime) {

        this.id = id;
        this.auctionId = auctionId;
        this.username = username;
        this.amount = amount;
        this.bidTime = bidTime;
    }

    public Long getId() {
        return id;
    }

    public Long getAuctionId() {
        return auctionId;
    }

    public String getUsername() {
        return username;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getBidTime() {
        return bidTime;
    }
}