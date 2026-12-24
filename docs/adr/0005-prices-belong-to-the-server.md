# 5. The server sets prices, and orders keep them

Accepted, December 2026.

## Context

The browser shows prices, but anyone can alter what it sends. Prices also change after an order is placed.

## Decision

An order request contains only variant ids and quantities. The server reads the current prices, calculates the amounts, and
stores in each order line a copy of the price and of the product's names.

## Consequences

- A customer cannot choose the price.
- Old orders show what was bought, even after the product is renamed or hidden.
- If a price changes while someone is choosing, the order uses the new one. The page reloads the menu before sending, so
  the customer sees the current total first.
- The names in the orders repeat data on purpose.
