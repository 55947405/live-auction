package com.auction.config;

import com.auction.model.AuctionItem;
import com.auction.model.AuctionItem.AuctionStatus;
import com.auction.repository.AuctionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final AuctionRepository auctionRepository;

    public DataInitializer(AuctionRepository auctionRepository) {
        this.auctionRepository = auctionRepository;
    }

    @Override
    public void run(String... args) {
        // Only seed if database is empty
        if (auctionRepository.count() > 0) {
            return;
        }

        auctionRepository.save(createItem(
                "Vintage Mechanical Keyboard",
                "Rare IBM Model M from 1989, fully restored with new springs. Buckling spring switches with original keycaps.",
                "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=400",
                new BigDecimal("12500.00"),
                LocalDateTime.now().plusHours(2)
        ));

        auctionRepository.save(createItem(
                "Signed First Edition - Dune",
                "Frank Herbert's Dune, first edition 1965, signed by the author. Pristine dust jacket condition.",
                "https://images.unsplash.com/photo-1544947950-fa07a98d237f?w=400",
                new BigDecimal("42000.00"),
                LocalDateTime.now().plusHours(4)
        ));

        auctionRepository.save(createItem(
                "Custom Gaming PC Build",
                "RTX 4090, i9-14900K, 64GB DDR5, custom water cooling loop with hardline tubing.",
                "https://images.unsplash.com/photo-1587202372775-e229f172b9d7?w=400",
                new BigDecimal("175000.00"),
                LocalDateTime.now().plusHours(6)
        ));

        auctionRepository.save(createItem(
                "Rare Vinyl Record Collection",
                "20 mint-condition LP records from the 1970s including Pink Floyd, Led Zeppelin, and The Beatles.",
                "https://images.unsplash.com/photo-1539375665275-f9de415ef9ac?w=400",
                new BigDecimal("25000.00"),
                LocalDateTime.now().plusHours(3)
        ));

        auctionRepository.save(createItem(
                "Rolex Submariner 1968",
                "Vintage Rolex Submariner ref. 5513, original patina dial, recently serviced with box and papers.",
                "https://images.unsplash.com/photo-1523170335258-f5ed11844a49?w=400",
                new BigDecimal("1050000.00"),
                LocalDateTime.now().plusHours(8)
        ));

        auctionRepository.save(createItem(
                "Tesla Model S Plaid",
                "2024 Tesla Model S Plaid, Midnight Cherry Red, Full Self-Driving, 5000 miles, immaculate.",
                "https://images.unsplash.com/photo-1617788138017-80ad40651399?w=400",
                new BigDecimal("6500000.00"),
                LocalDateTime.now().plusHours(12)
        ));

        auctionRepository.save(createItem(
                "Original Banksy Print",
                "Authenticated 'Girl with Balloon' screen print, edition of 150. Comes with Pest Control COA.",
                "https://images.unsplash.com/photo-1561214115-f2f134cc4912?w=400",
                new BigDecimal("2100000.00"),
                LocalDateTime.now().plusHours(5)
        ));

        auctionRepository.save(createItem(
                "Air Jordan 1 Chicago 1985",
                "Deadstock OG Air Jordan 1 Chicago from 1985. Size 10. Original box included, museum quality.",
                "https://images.unsplash.com/photo-1556906781-9a412961c28c?w=400",
                new BigDecimal("675000.00"),
                LocalDateTime.now().plusHours(3)
        ));

        auctionRepository.save(createItem(
                "Sony A7R V Mirrorless Camera",
                "Brand new Sony A7R V with 61MP sensor, 8K video. Includes 24-70mm f/2.8 GM II lens.",
                "https://images.unsplash.com/photo-1516035069371-29a1b244cc32?w=400",
                new BigDecimal("385000.00"),
                LocalDateTime.now().plusHours(7)
        ));

        auctionRepository.save(createItem(
                "Fender Stratocaster 1962",
                "Pre-CBS Fender Stratocaster in Sunburst finish. All original electronics, neck, and hardware.",
                "https://images.unsplash.com/photo-1564186763535-ebb21ef5277f?w=400",
                new BigDecimal("2950000.00"),
                LocalDateTime.now().plusHours(10)
        ));

        auctionRepository.save(createItem(
                "MacBook Pro M4 Max",
                "Apple MacBook Pro 16-inch, M4 Max chip, 128GB RAM, 8TB SSD. Still sealed in box.",
                "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400",
                new BigDecimal("465000.00"),
                LocalDateTime.now().plusHours(4)
        ));

        auctionRepository.save(createItem(
                "Hermès Birkin Bag 25",
                "Hermès Birkin 25 in Noir Togo leather with gold hardware. Brand new, full set with receipt.",
                "https://images.unsplash.com/photo-1584917865442-de89df76afd3?w=400",
                new BigDecimal("1500000.00"),
                LocalDateTime.now().plusHours(9)
        ));
    }

    private AuctionItem createItem(String title, String description, String imageUrl,
                                   BigDecimal startingPrice, LocalDateTime endTime) {
        AuctionItem item = new AuctionItem();
        item.setTitle(title);
        item.setDescription(description);
        item.setImageUrl(imageUrl);
        item.setStartingPrice(startingPrice);
        item.setCurrentBid(startingPrice);
        item.setTotalBids(0);
        item.setEndTime(endTime);
        item.setStatus(AuctionStatus.ACTIVE);
        return item;
    }
}
