# ADR-0003: Follow deposits and orders by polling

Status: Accepted

## Context

The backend completes deposits and orders in the background and answers `202 Accepted`. A deposit
takes seconds: the bank prepares a payment, the customer approves it, the money settles. An order
waits for the dealing window, which can be hours away. The app has to show the customer what
happened. The backend offers REST endpoints for the current status and nothing else.

## Options considered

1. **Polling** the status endpoints while a screen that cares is visible.
2. **Server-sent events or WebSocket.** The backend pushes status changes over an open
   connection. Immediate and cheap per update, but it needs a new endpoint on the gateway, a
   connection per client held open, and reconnection logic on the device.
3. **Push notifications** (FCM, APNs). The only option that reaches an app that is not running,
   which suits an order that fills hours later. It needs device tokens, a notification service on
   the backend and accounts with both vendors.

## Decision

Option 1, in two forms:

- **While the customer waits**, during a deposit: `pollUntil` asks 1 s apart at first, doubling
  up to 5 s, and gives up after a minute. Giving up is not an error: the screen says the payment
  is still on its way, because the deposit completes on the backend regardless.
- **While something is unfinished**, on the pot screen: the pot is fetched again 2 s apart at
  first, doubling up to 15 s, for as long as the screen is in view. It stops when the screen is
  paused and when nothing is left unfinished.

## Consequences

- No change to the backend, and nothing to keep alive or reconnect. A missed poll costs nothing:
  the next one reads the current state.
- Most polls return nothing new. The back-off keeps an open pot screen to four refreshes a minute
  while an order waits, each of them five small requests.
- A change is shown with a delay of up to the polling interval.
- Nothing reaches a customer who has closed the app. For an order that fills the next day that is
  the real gap, and option 3 is the answer to it; it would add to this decision, not replace it.
- Every status is read through one function with one schedule object, so moving a screen to
  option 2 later changes the source of the flow and not the screen.
