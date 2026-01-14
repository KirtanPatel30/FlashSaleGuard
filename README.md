[README.md](https://github.com/user-attachments/files/24622274/README.md)
Overview
FlashSaleGuard is a backend system designed to prevent overselling during high-traffic flash sales (e.g., Prime Day, Lightning Deals).
It separates inventory reservation from order confirmation to ensure correctness under extreme concurrency.

The system guarantees:
Zero oversell
Exactly-once order creation
Safe retries and fault tolerance

Problem
During flash sales, thousands of users may attempt to purchase limited inventory simultaneously.
Naive database updates lead to:
Race conditions
Oversold inventory
Duplicate orders

FlashSaleGuard solves this using Redis atomic operations and idempotent APIs.

System Design (How It Works)
1.Reserve First
  Inventory is atomically reserved using Redis counters.
  Each reservation has a short TTL (5 minutes).
2.Confirm Later
  Orders are finalized only after successful confirmation.
  Confirmation APIs are idempotent (safe to retry).
3.Automatic Recovery
  Expired or cancelled reservations automatically release inventory.
  Prevents stock leakage from abandoned checkouts.

Key Technical Decisions
Redis + Lua scripting for atomic inventory updates (no race conditions)
PostgreSQL as the system of record
Idempotency keys to guarantee exactly-once order creation
Background expiration job to reclaim unused inventory
Docker Compose for production-like local setup

API Highlights
POST /reservations – Atomically reserve inventory
POST /orders/confirm – Idempotent order confirmation
POST /admin/products/seed – Seed inventory (DB + Redis)

Proven Guarantees
Oversell: 0
Duplicate orders: 0
Safe under retries and concurrent requests
 
 Diagram / Architecture 

                ┌──────────────┐
                │   Client     │
                │ (Checkout)   │
                └──────┬───────┘
                       │ HTTP
                       ▼
              ┌──────────────────┐
              │  Spring Boot API │
              │  (FlashSaleGuard)│
              └──────┬───────┬───┘
                     │       │
        Atomic Ops   │       │  Persistence
                     ▼       ▼
              ┌──────────┐  ┌──────────────┐
              │  Redis   │  │ PostgreSQL   │
              │ (Stock + │  │ (Source of   │
              │  TTL)    │  │  Truth)      │
              └──────────┘  └──────────────┘
                     ▲
                     │
          Expired reservations
          auto-release stock


Load Testing & Validation

Test Goal
Validate that the system:
Never oversells inventory
Remains consistent under heavy concurrency
Handles retries safely

Test Scenario
Initial inventory: 500 units
Concurrent users: 10,000
Each user attempts to reserve 1 unit
Reservation TTL: 5 minutes
