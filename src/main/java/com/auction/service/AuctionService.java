package com.auction.service;

import com.auction.dto.BidRequest;
import com.auction.dto.BidResponse;
import com.auction.model.AuctionItem;
import com.auction.model.AuctionItem.AuctionStatus;
import com.auction.repository.AuctionRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuctionService {

    private final AuctionRepository auctionRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public AuctionService(AuctionRepository auctionRepository, SimpMessagingTemplate messagingTemplate) {
        this.auctionRepository = auctionRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public List<AuctionItem> getAllActiveAuctions() {
        return auctionRepository.findByStatus(AuctionStatus.ACTIVE);
    }

    public AuctionItem createAuction(AuctionItem item) {
        item.setCurrentBid(item.getStartingPrice());
        item.setStatus(AuctionStatus.ACTIVE);
        item.setTotalBids(0);
        AuctionItem saved = auctionRepository.save(item);

        messagingTemplate.convertAndSend("/topic/auctions", getAllActiveAuctions());
        return saved;
    }

    @Transactional
    public synchronized BidResponse placeBid(BidRequest bidRequest) {
        AuctionItem auction = auctionRepository.findById(bidRequest.getAuctionId())
                .orElseThrow(() -> new RuntimeException("Auction not found"));

        if (auction.getStatus() == AuctionStatus.ENDED) {
            return new BidResponse(auction.getId(), bidRequest.getBidderName(),
                    bidRequest.getAmount(), auction.getTotalBids(),
                    LocalDateTime.now(), false, "Auction has ended");
        }

        if (bidRequest.getAmount().compareTo(auction.getCurrentBid()) <= 0) {
            return new BidResponse(auction.getId(), bidRequest.getBidderName(),
                    bidRequest.getAmount(), auction.getTotalBids(),
                    LocalDateTime.now(), false,
                    "Bid must be higher than current bid of ₹" + auction.getCurrentBid());
        }

        auction.setCurrentBid(bidRequest.getAmount());
        auction.setCurrentBidder(bidRequest.getBidderName());
        auction.setTotalBids(auction.getTotalBids() + 1);
        auctionRepository.save(auction);

        BidResponse response = new BidResponse(auction.getId(), bidRequest.getBidderName(),
                bidRequest.getAmount(), auction.getTotalBids(),
                LocalDateTime.now(), true, "Bid accepted!");

        messagingTemplate.convertAndSend("/topic/auction/" + auction.getId(), response);
        messagingTemplate.convertAndSend("/topic/auctions", getAllActiveAuctions());

        return response;
    }

    @Scheduled(fixedRate = 5000)
    @Transactional
    public void checkExpiredAuctions() {
        List<AuctionItem> expired = auctionRepository
                .findByStatusAndEndTimeBefore(AuctionStatus.ACTIVE, LocalDateTime.now());

        if (!expired.isEmpty()) {
            expired.forEach(auction -> auction.setStatus(AuctionStatus.ENDED));
            auctionRepository.saveAll(expired);
            messagingTemplate.convertAndSend("/topic/auctions", getAllActiveAuctions());
        }
    }
}
