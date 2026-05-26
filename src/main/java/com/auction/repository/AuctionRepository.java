package com.auction.repository;

import com.auction.model.AuctionItem;
import com.auction.model.AuctionItem.AuctionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuctionRepository extends JpaRepository<AuctionItem, Long> {
    List<AuctionItem> findByStatus(AuctionStatus status);
    List<AuctionItem> findByStatusAndEndTimeBefore(AuctionStatus status, LocalDateTime time);
}
