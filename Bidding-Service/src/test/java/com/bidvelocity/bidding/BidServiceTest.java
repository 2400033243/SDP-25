package com.bidvelocity.bidding;

import com.bidvelocity.bidding.client.AuctionClient;
import com.bidvelocity.bidding.client.AuctionResponse;
import com.bidvelocity.bidding.model.Bid;
import com.bidvelocity.bidding.repository.BidRepository;
import com.bidvelocity.bidding.service.BidService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BidServiceTest {

    private BidRepository bidRepository;
    private AuctionClient auctionClient;
    private BidService bidService;
    private AuctionResponse auction;

    @BeforeEach
    void setUp() {
        bidRepository = mock(BidRepository.class);
        auctionClient = mock(AuctionClient.class);
        auction = mock(AuctionResponse.class);

        bidService = new BidService(bidRepository, auctionClient);
    }

    // Test 1: Valid bid should be accepted
    @Test
    void testValidBidAccepted() {

        Bid bid = new Bid();
        bid.setAuctionId(1L);
        bid.setUserId(101L);
        bid.setBidAmount(60000.0);

        when(auctionClient.getAuction(1L)).thenReturn(auction);
        when(auction.getStatus()).thenReturn("OPEN");
        when(auction.getStartingPrice()).thenReturn(50000.0);
        when(auction.getCurrentHighestBid()).thenReturn(55000.0);
        when(bidRepository.save(bid)).thenReturn(bid);

        Bid result = bidService.placeBid(bid);

        assertEquals("ACCEPTED", result.getStatus());
        assertNotNull(result.getBidTime());

        verify(bidRepository, times(1)).save(bid);
    }

    // Test 2: Bid below minimum should be rejected
    @Test
    void testBidBelowMinimumRejected() {

        Bid bid = new Bid();
        bid.setAuctionId(1L);
        bid.setBidAmount(40000.0);

        when(auctionClient.getAuction(1L)).thenReturn(auction);
        when(auction.getStatus()).thenReturn("OPEN");
        when(auction.getStartingPrice()).thenReturn(50000.0);
        when(auction.getCurrentHighestBid()).thenReturn(null);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bidService.placeBid(bid)
        );

        assertEquals(
                "Bid must be greater than current highest bid",
                exception.getMessage()
        );

        verify(bidRepository, never()).save(any(Bid.class));
    }

    // Test 3: Bid below highest bid should be rejected
    @Test
    void testBidBelowHighestBidRejected() {

        Bid bid = new Bid();
        bid.setAuctionId(1L);
        bid.setBidAmount(52000.0);

        when(auctionClient.getAuction(1L)).thenReturn(auction);
        when(auction.getStatus()).thenReturn("OPEN");
        when(auction.getStartingPrice()).thenReturn(50000.0);
        when(auction.getCurrentHighestBid()).thenReturn(55000.0);

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bidService.placeBid(bid)
        );

        assertEquals(
                "Bid must be greater than current highest bid",
                exception.getMessage()
        );

        verify(bidRepository, never()).save(any(Bid.class));
    }

    // Test 4: Bid on closed auction should be rejected
    @Test
    void testClosedAuctionBidRejected() {

        Bid bid = new Bid();
        bid.setAuctionId(1L);
        bid.setBidAmount(60000.0);

        when(auctionClient.getAuction(1L)).thenReturn(auction);
        when(auction.getStatus()).thenReturn("CLOSED");

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> bidService.placeBid(bid)
        );

        assertEquals(
                "Auction is not open",
                exception.getMessage()
        );

        verify(bidRepository, never()).save(any(Bid.class));
    }
}