package com.auction.controller;

import com.auction.dto.BidRequest;
import com.auction.dto.BidResponse;
import com.auction.model.AuctionItem;
import com.auction.service.AuctionService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AuctionController {

    private final AuctionService auctionService;

    public AuctionController(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

    @GetMapping("/api/auctions")
    public List<AuctionItem> getAuctions() {
        return auctionService.getAllActiveAuctions();
    }

    @PostMapping("/api/auctions")
    public AuctionItem createAuction(@RequestBody AuctionItem item) {
        return auctionService.createAuction(item);
    }

    @MessageMapping("/bid")
    @SendTo("/topic/bidResult")
    public BidResponse handleBid(BidRequest bidRequest) {
        return auctionService.placeBid(bidRequest);
    }
}
