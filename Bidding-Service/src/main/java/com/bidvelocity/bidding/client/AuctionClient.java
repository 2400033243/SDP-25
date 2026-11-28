
package com.bidvelocity.bidding.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "AUCTION-SERVICE")
public interface AuctionClient {

    @GetMapping("/api/auctions/{id}")
    AuctionResponse getAuction(@PathVariable("id") Long id);
}
