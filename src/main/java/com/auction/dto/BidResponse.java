package com.auction.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BidResponse {
    private Long auctionId;
    private String bidderName;
    private BigDecimal amount;
    private int totalBids;
    private LocalDateTime timestamp;
    private boolean accepted;
    private String message;

    public BidResponse() {}

    public BidResponse(Long auctionId, String bidderName, BigDecimal amount,
                       int totalBids, LocalDateTime timestamp, boolean accepted, String message) {
        this.auctionId = auctionId;
        this.bidderName = bidderName;
        this.amount = amount;
        this.totalBids = totalBids;
        this.timestamp = timestamp;
        this.accepted = accepted;
        this.message = message;
    }

    public Long getAuctionId() { return auctionId; }
    public void setAuctionId(Long auctionId) { this.auctionId = auctionId; }

    public String getBidderName() { return bidderName; }
    public void setBidderName(String bidderName) { this.bidderName = bidderName; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public int getTotalBids() { return totalBids; }
    public void setTotalBids(int totalBids) { this.totalBids = totalBids; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public boolean isAccepted() { return accepted; }
    public void setAccepted(boolean accepted) { this.accepted = accepted; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
