
package com.auction.service;

import com.auction.dto.CreateAuctionRequest;
import com.auction.entity.Auction;
import com.auction.entity.AuctionStatus;
import com.auction.exception.AuctionException;
import com.auction.exception.ResourceNotFoundException;
import com.auction.repository.AuctionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuctionServiceTest {

    private AuctionRepository auctionRepository;
    private AuctionService auctionService;

    @BeforeEach
    void setUp() {
        auctionRepository = mock(AuctionRepository.class);
        auctionService = new AuctionService(auctionRepository);
    }

    private CreateAuctionRequest createRequest() {

        CreateAuctionRequest request = new CreateAuctionRequest();

        request.setTitle("Laptop Auction");
        request.setDescription("Dell Laptop");
        request.setStartingPrice(new BigDecimal("50000"));

        request.setStartTime(LocalDateTime.now().minusMinutes(5));
        request.setEndTime(LocalDateTime.now().plusHours(2));

        return request;
    }

    private Auction createAuction(AuctionStatus status) {

        Auction auction = new Auction();

        auction.setId(1L);
        auction.setTitle("Laptop Auction");
        auction.setDescription("Dell Laptop");
        auction.setStartingPrice(new BigDecimal("50000"));
        auction.setCurrentHighestBid(new BigDecimal("50000"));
        auction.setStartTime(LocalDateTime.now().minusMinutes(5));
        auction.setEndTime(LocalDateTime.now().plusHours(2));
        auction.setStatus(status);

        return auction;
    }

    // Test 1: Create auction successfully
    @Test
    void testCreateAuction() {

        CreateAuctionRequest request = createRequest();

        when(auctionRepository.save(any(Auction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Auction result = auctionService.createAuction(request);

        assertEquals("Laptop Auction", result.getTitle());
        assertEquals(AuctionStatus.CREATED, result.getStatus());
        assertEquals(new BigDecimal("50000"), result.getStartingPrice());

        verify(auctionRepository, times(1)).save(any(Auction.class));
    }

    // Test 2: Get all auctions
    @Test
    void testGetAllAuctions() {

        List<Auction> auctions =
                List.of(createAuction(AuctionStatus.CREATED));

        when(auctionRepository.findAll()).thenReturn(auctions);

        List<Auction> result = auctionService.getAllAuctions();

        assertEquals(1, result.size());
        verify(auctionRepository, times(1)).findAll();
    }

    // Test 3: Get auction by ID
    @Test
    void testGetAuctionById() {

        Auction auction = createAuction(AuctionStatus.CREATED);

        when(auctionRepository.findById(1L))
                .thenReturn(Optional.of(auction));

        Auction result = auctionService.getAuctionById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Laptop Auction", result.getTitle());
    }

    // Test 4: Auction not found
    @Test
    void testAuctionNotFound() {

        when(auctionRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> auctionService.getAuctionById(100L)
        );
    }

    // Test 5: Start auction successfully
    @Test
    void testStartAuction() {

        Auction auction = createAuction(AuctionStatus.CREATED);

        when(auctionRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(auction));

        when(auctionRepository.save(auction)).thenReturn(auction);

        Auction result = auctionService.startAuction(1L);

        assertEquals(AuctionStatus.ACTIVE, result.getStatus());

        verify(auctionRepository).save(auction);
    }

    // Test 6: Start auction before start time
    @Test
    void testStartAuctionBeforeStartTime() {

        Auction auction = createAuction(AuctionStatus.CREATED);

        auction.setStartTime(LocalDateTime.now().plusHours(1));

        when(auctionRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                AuctionException.class,
                () -> auctionService.startAuction(1L)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }

    // Test 7: Close active auction successfully
    @Test
    void testCloseAuction() {

        Auction auction = createAuction(AuctionStatus.ACTIVE);

        when(auctionRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(auction));

        when(auctionRepository.save(auction)).thenReturn(auction);

        Auction result = auctionService.closeAuction(1L);

        assertEquals(AuctionStatus.CLOSED, result.getStatus());
    }

    // Test 8: Close non-active auction
    @Test
    void testCloseNonActiveAuction() {

        Auction auction = createAuction(AuctionStatus.CREATED);

        when(auctionRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(auction));

        assertThrows(
                AuctionException.class,
                () -> auctionService.closeAuction(1L)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }

    // Test 9: Invalid auction dates
    @Test
    void testInvalidAuctionDates() {

        CreateAuctionRequest request = createRequest();

        request.setEndTime(request.getStartTime().minusHours(1));

        assertThrows(
                AuctionException.class,
                () -> auctionService.createAuction(request)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }

    // Test 10: Delete created auction
    @Test
    void testDeleteAuction() {

        Auction auction = createAuction(AuctionStatus.CREATED);

        when(auctionRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(auction));

        auctionService.deleteAuction(1L);

        verify(auctionRepository, times(1)).delete(auction);
    }

    // Test 11: Null auction request
    @Test
    void testNullAuctionRequest() {

        assertThrows(
                AuctionException.class,
                () -> auctionService.createAuction(null)
        );

        verify(auctionRepository, never()).save(any(Auction.class));
    }
}

