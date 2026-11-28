package com.bidvelocity.bidding.client;

public class AuctionResponse {

    private Long id;
    private Double startingPrice;
    private Double currentHighestBid;
    private String status;

    public AuctionResponse() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getStartingPrice() {
        return startingPrice;
    }

    public void setStartingPrice(Double startingPrice) {
        this.startingPrice = startingPrice;
    }

    public Double getCurrentHighestBid() {
        return currentHighestBid;
    }

    public void setCurrentHighestBid(
            Double currentHighestBid) {

        this.currentHighestBid = currentHighestBid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}