# 🔨 Live Auction - Real-Time Bidding Platform

A real-time auction/bidding application built with **Spring Boot** and **WebSocket (STOMP)**.

## Tech Stack

- **Backend:** Spring Boot 3.2, Spring WebSocket, Spring Data JPA
- **Real-Time:** STOMP over WebSocket with SockJS fallback
- **Database:** H2 (in-memory)
- **Frontend:** Vanilla JS, SockJS + STOMP.js

## Architecture

```
┌─────────────────────────────────────────────┐
│  Browser (SockJS + STOMP Client)            │
│  - Subscribe: /topic/auctions               │
│  - Subscribe: /topic/auction/{id}           │
│  - Send: /app/bid                           │
└──────────────────┬──────────────────────────┘
                   │ WebSocket
┌──────────────────▼──────────────────────────┐
│  Spring Boot Server                         │
│  ┌────────────────────────────────────────┐ │
│  │ WebSocket Config (STOMP Broker)        │ │
│  ├────────────────────────────────────────┤ │
│  │ AuctionController (@MessageMapping)    │ │
│  ├────────────────────────────────────────┤ │
│  │ AuctionService (synchronized bidding)  │ │
│  ├────────────────────────────────────────┤ │
│  │ AuctionRepository (JPA / H2)          │ │
│  └────────────────────────────────────────┘ │
└─────────────────────────────────────────────┘
```

## Key Features

- **Real-time bid updates** — all connected clients see bids instantly
- **Concurrency safe** — synchronized bid processing prevents race conditions
- **Auto-expiry** — auctions auto-close when time runs out (scheduled task)
- **Toast notifications** — live feedback on bids from other users
- **Pulse animations** — visual indicator when a new bid lands

## How to Run

```bash
cd live-auction
./mvnw spring-boot:run
```

Or with Maven installed:
```bash
mvn spring-boot:run
```

Then open **http://localhost:8080** in your browser.

Open multiple browser tabs to see real-time sync in action!

## Interview Talking Points

1. **Why WebSocket over polling?** — Lower latency, server pushes updates instead of client constantly asking
2. **Why STOMP?** — Provides topic-based pub/sub on top of raw WebSocket, Spring has first-class support
3. **Concurrency handling** — `synchronized` on the bid method prevents two users from placing bids simultaneously causing stale data
4. **SockJS fallback** — Gracefully falls back to HTTP long-polling if WebSocket isn't available
5. **Separation of concerns** — Controller → Service → Repository layering
6. **Scheduled tasks** — `@Scheduled` checks for expired auctions without client intervention

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| GET | `/api/auctions` | List active auctions |
| POST | `/api/auctions` | Create a new auction |
| WS | `/app/bid` | Place a bid (WebSocket) |
| SUB | `/topic/auctions` | Subscribe to auction list updates |
| SUB | `/topic/auction/{id}` | Subscribe to specific auction bids |
